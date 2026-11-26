package com.buspredict.web;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAccessor;
import java.util.*;

/**
 * Calculates the small expressions that appear inside the HTML templates, for example
 *    ${route.routeNumber}      ${occupancy > 80 ? 'red' : 'green'}      @{/predict(routeId=${r.id})}
 * It reads the text from left to right (a "recursive descent" parser) and returns the value.
 */
public class ExpressionEvaluator {

    private final String s;
    private int pos = 0;
    private final Context ctx;
    private final boolean selectionMode;   // true inside *{...}

    private ExpressionEvaluator(String text, Context ctx, boolean selectionMode) {
        this.s = text.trim();
        this.ctx = ctx;
        this.selectionMode = selectionMode;
    }

    /** Evaluates a complete expression such as  ${a} + ' km'  */
    public static Object evaluate(String text, Context ctx) {
        ExpressionEvaluator e = new ExpressionEvaluator(text, ctx, false);
        return e.ternary();
    }

    public static boolean isTrue(Object v) {
        if (v == null) return false;
        if (v instanceof Boolean) return (Boolean) v;
        if (v instanceof Number) return ((Number) v).doubleValue() != 0;
        if (v instanceof String) {
            String t = ((String) v).toLowerCase();
            return !(t.equals("false") || t.equals("off") || t.equals("no"));
        }
        return true;
    }

    // ------------------------------------------------------------------
    // Grammar, from the weakest operator to the strongest:
    //   ternary  ->  or  ->  and  ->  equality  ->  relational  ->  add  ->  multiply  ->  unary  ->  postfix  ->  primary
    // ------------------------------------------------------------------

    private Object ternary() {
        Object condition = or();
        skipSpaces();
        if (peek('?')) {
            pos++;
            Object yes = ternary();
            skipSpaces();
            if (peek(':')) pos++;
            Object no = ternary();
            return isTrue(condition) ? yes : no;
        }
        return condition;
    }

    private Object or() {
        Object left = and();
        while (keyword("or")) {
            Object right = and();
            left = isTrue(left) || isTrue(right);
        }
        return left;
    }

    private Object and() {
        Object left = equality();
        while (keyword("and")) {
            Object right = equality();
            left = isTrue(left) && isTrue(right);
        }
        return left;
    }

    private Object equality() {
        Object left = relational();
        while (true) {
            skipSpaces();
            if (s.startsWith("==", pos)) {
                pos += 2;
                left = valuesEqual(left, relational());
            } else if (s.startsWith("!=", pos)) {
                pos += 2;
                left = !valuesEqual(left, relational());
            } else {
                return left;
            }
        }
    }

    private Object relational() {
        Object left = additive();
        while (true) {
            skipSpaces();
            String op = null;
            if (s.startsWith("<=", pos) || s.startsWith(">=", pos)) op = s.substring(pos, pos + 2);
            else if (peek('<') || peek('>')) op = s.substring(pos, pos + 1);
            if (op == null) return left;
            pos += op.length();
            Object right = additive();
            if (left == null || right == null) {
                left = false;
                continue;
            }
            double a = toNumber(left), b = toNumber(right);
            if (op.equals("<")) left = a < b;
            else if (op.equals(">")) left = a > b;
            else if (op.equals("<=")) left = a <= b;
            else left = a >= b;
        }
    }

    private Object additive() {
        Object left = multiplicative();
        while (true) {
            skipSpaces();
            if (peek('+')) {
                pos++;
                left = add(left, multiplicative());
            } else if (peek('-')) {
                pos++;
                left = calculate('-', left, multiplicative());
            } else {
                return left;
            }
        }
    }

    private Object multiplicative() {
        Object left = unary();
        while (true) {
            skipSpaces();
            if (peek('*') || peek('/') || peek('%')) {
                char op = s.charAt(pos++);
                left = calculate(op, left, unary());
            } else {
                return left;
            }
        }
    }

    private Object unary() {
        skipSpaces();
        if (keyword("not")) return !isTrue(unary());
        if (peek('!') && !s.startsWith("!=", pos)) {
            pos++;
            return !isTrue(unary());
        }
        if (peek('-')) {
            pos++;
            return calculate('-', 0L, unary());
        }
        return postfix();
    }

    /** primary followed by any number of  .name   .method(args)   [index]  */
    private Object postfix() {
        Object value = primary();
        while (true) {
            skipSpaces();
            if (peek('.') && pos + 1 < s.length() && Character.isJavaIdentifierStart(s.charAt(pos + 1))) {
                pos++;
                String name = identifier();
                if (peek('(')) {
                    List<Object> args = arguments();
                    value = callMethod(value, name, args);
                } else {
                    value = getProperty(value, name);
                }
            } else if (peek('[')) {
                pos++;
                Object index = ternary();
                skipSpaces();
                pos++; // ]
                value = getProperty(value, String.valueOf(index));
            } else {
                return value;
            }
        }
    }

    private Object primary() {
        skipSpaces();
        if (pos >= s.length()) return null;
        char c = s.charAt(pos);

        if (c == '(') {
            pos++;
            Object v = ternary();
            skipSpaces();
            pos++; // )
            return v;
        }
        if (c == '\'') return stringLiteral();
        if (Character.isDigit(c)) return number();
        if (s.startsWith("${", pos)) {
            String inner = braces(pos + 2);
            return evaluate(inner, ctx);
        }
        if (s.startsWith("*{", pos)) {
            String inner = braces(pos + 2);
            return new ExpressionEvaluator(inner, ctx, true).ternary();
        }
        if (s.startsWith("@{", pos)) {
            String inner = braces(pos + 2);
            return link(inner);
        }
        if (c == '#') {
            pos++;
            return new Utility(identifier());      // #numbers, #temporals, #lists
        }
        if (s.startsWith("T(", pos)) {
            pos += 2;
            int end = s.indexOf(')', pos);
            String className = s.substring(pos, end).trim();
            pos = end + 1;
            return new ClassReference(className);
        }
        if (Character.isJavaIdentifierStart(c)) {
            String name = identifier();
            if (name.equals("true")) return Boolean.TRUE;
            if (name.equals("false")) return Boolean.FALSE;
            if (name.equals("null")) return null;
            if (selectionMode) return getProperty(ctx.selection, name);
            return ctx.vars.get(name);
        }
        pos++; // unknown character, skip it
        return null;
    }

    // ------------------------------------------------------------------
    // helpers for reading the text
    // ------------------------------------------------------------------

    private void skipSpaces() {
        while (pos < s.length() && Character.isWhitespace(s.charAt(pos))) pos++;
    }

    private boolean peek(char c) {
        return pos < s.length() && s.charAt(pos) == c;
    }

    /** Is the next word the given keyword (like "and")?  If yes, skip it. */
    private boolean keyword(String word) {
        skipSpaces();
        if (s.startsWith(word, pos)) {
            int after = pos + word.length();
            if (after >= s.length() || !Character.isJavaIdentifierPart(s.charAt(after))) {
                pos = after;
                return true;
            }
        }
        return false;
    }

    private String identifier() {
        int start = pos;
        while (pos < s.length() && Character.isJavaIdentifierPart(s.charAt(pos))) pos++;
        return s.substring(start, pos);
    }

    private Object stringLiteral() {
        StringBuilder sb = new StringBuilder();
        pos++; // opening quote
        while (pos < s.length() && s.charAt(pos) != '\'') {
            if (s.charAt(pos) == '\\' && pos + 1 < s.length()) pos++;
            sb.append(s.charAt(pos++));
        }
        pos++; // closing quote
        return sb.toString();
    }

    private Object number() {
        int start = pos;
        while (pos < s.length() && (Character.isDigit(s.charAt(pos)) || s.charAt(pos) == '.')) pos++;
        String text = s.substring(start, pos);
        if (text.contains(".")) return Double.valueOf(text);
        return Long.valueOf(text);
    }

    /** Returns the text between { and the matching }, and moves past it. */
    private String braces(int start) {
        int depth = 1;
        int i = start;
        while (i < s.length() && depth > 0) {
            char c = s.charAt(i);
            if (c == '\'') {
                i++;
                while (i < s.length() && s.charAt(i) != '\'') i++;
            } else if (c == '{') {
                depth++;
            } else if (c == '}') {
                depth--;
            }
            i++;
        }
        String inner = s.substring(start, i - 1);
        pos = i;
        return inner;
    }

    private List<Object> arguments() {
        List<Object> args = new ArrayList<Object>();
        pos++; // (
        skipSpaces();
        if (peek(')')) {
            pos++;
            return args;
        }
        while (true) {
            args.add(ternary());
            skipSpaces();
            if (peek(',')) {
                pos++;
            } else {
                pos++; // )
                return args;
            }
        }
    }

    // ------------------------------------------------------------------
    // links:  @{/admin/routes/delete/{id}(id=${r.id})}   ->   /admin/routes/delete/5
    // ------------------------------------------------------------------

    private String link(String body) {
        String path = body;
        String paramText = "";
        int open = indexOfTopLevel(body, '(');
        if (open >= 0) {
            path = body.substring(0, open);
            paramText = body.substring(open + 1, body.lastIndexOf(')'));
        }
        Map<String, String> params = new LinkedHashMap<String, String>();
        if (paramText.trim().length() > 0) {
            for (String part : splitTopLevel(paramText, ',')) {
                int eq = part.indexOf('=');
                String name = part.substring(0, eq).trim();
                Object value = evaluate(part.substring(eq + 1), ctx);
                params.put(name, value == null ? "" : value.toString());
            }
        }
        StringBuilder query = new StringBuilder();
        for (Map.Entry<String, String> p : params.entrySet()) {
            String placeholder = "{" + p.getKey() + "}";
            if (path.contains(placeholder)) {
                path = path.replace(placeholder, encode(p.getValue()));
            } else {
                query.append(query.length() == 0 ? "?" : "&").append(p.getKey()).append("=").append(encode(p.getValue()));
            }
        }
        return path + query;
    }

    private static String encode(String v) {
        try {
            return URLEncoder.encode(v, "UTF-8");
        } catch (Exception e) {
            return v;
        }
    }

    private static int indexOfTopLevel(String text, char target) {
        int depth = 0;
        boolean inQuote = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\'') inQuote = !inQuote;
            if (inQuote) continue;
            if (c == '{') depth++;
            else if (c == '}') depth--;
            else if (c == target && depth == 0) return i;
        }
        return -1;
    }

    /** Splits text at a separator, ignoring separators inside quotes, {} or (). */
    public static List<String> splitTopLevel(String text, char separator) {
        List<String> parts = new ArrayList<String>();
        int depth = 0, start = 0;
        boolean inQuote = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\'') inQuote = !inQuote;
            if (inQuote) continue;
            if (c == '{' || c == '(') depth++;
            else if (c == '}' || c == ')') depth--;
            else if (c == separator && depth == 0) {
                parts.add(text.substring(start, i));
                start = i + 1;
            }
        }
        parts.add(text.substring(start));
        return parts;
    }

    // ------------------------------------------------------------------
    // arithmetic and comparison
    // ------------------------------------------------------------------

    private static double toNumber(Object o) {
        if (o instanceof Number) return ((Number) o).doubleValue();
        return Double.parseDouble(String.valueOf(o));
    }

    private static boolean isWhole(Object o) {
        return o instanceof Integer || o instanceof Long || o instanceof Short || o instanceof Byte;
    }

    private static Object add(Object a, Object b) {
        if (a instanceof Number && b instanceof Number) return calculate('+', a, b);
        return String.valueOf(a) + String.valueOf(b);   // otherwise glue the texts together
    }

    private static Object calculate(char op, Object a, Object b) {
        if (a == null || b == null) return null;
        if (isWhole(a) && isWhole(b)) {
            long x = ((Number) a).longValue(), y = ((Number) b).longValue();
            switch (op) {
                case '+': return x + y;
                case '-': return x - y;
                case '*': return x * y;
                case '/': return y == 0 ? 0L : x / y;
                default:  return y == 0 ? 0L : x % y;
            }
        }
        double x = toNumber(a), y = toNumber(b);
        switch (op) {
            case '+': return x + y;
            case '-': return x - y;
            case '*': return x * y;
            case '/': return x / y;
            default:  return x % y;
        }
    }

    private static boolean valuesEqual(Object a, Object b) {
        if (a == null || b == null) return a == b;
        if (a instanceof Number && b instanceof Number) return toNumber(a) == toNumber(b);
        if (a.equals(b)) return true;
        if (a instanceof Enum || b instanceof Enum) return a.toString().equals(b.toString());
        return false;
    }

    // ------------------------------------------------------------------
    // reading properties and calling methods with reflection
    // ------------------------------------------------------------------

    /** route.routeName  ->  calls route.getRouteName() (or isXxx() for booleans). */
    public static Object getProperty(Object obj, String name) {
        if (obj == null) return null;
        if (obj instanceof ClassReference) return ((ClassReference) obj).constant(name);
        if (obj instanceof Map) return ((Map<?, ?>) obj).get(name);
        if (obj instanceof List && name.matches("\\d+")) {
            List<?> list = (List<?>) obj;
            int i = Integer.parseInt(name);
            return i < list.size() ? list.get(i) : null;
        }
        String capital = Character.toUpperCase(name.charAt(0)) + name.substring(1);
        for (String methodName : new String[]{"get" + capital, "is" + capital}) {
            try {
                Method m = obj.getClass().getMethod(methodName);
                return m.invoke(obj);
            } catch (NoSuchMethodException e) {
                // try the next name
            } catch (Exception e) {
                return null;
            }
        }
        try {
            Field f = obj.getClass().getField(name);
            return f.get(obj);
        } catch (Exception e) {
            return null;
        }
    }

    private Object callMethod(Object target, String name, List<Object> args) {
        if (target instanceof Utility) return ((Utility) target).call(name, args);
        if (target == null) return null;
        // the most common methods on lists and texts
        if (name.equals("isEmpty") && args.isEmpty()) {
            if (target instanceof Collection) return ((Collection<?>) target).isEmpty();
            if (target instanceof Map) return ((Map<?, ?>) target).isEmpty();
            if (target instanceof CharSequence) return ((CharSequence) target).length() == 0;
        }
        if (name.equals("size") && args.isEmpty()) {
            if (target instanceof Collection) return ((Collection<?>) target).size();
            if (target instanceof Map) return ((Map<?, ?>) target).size();
        }
        if (name.equals("length") && target instanceof CharSequence) return ((CharSequence) target).length();
        if (name.equals("toString")) return target.toString();
        for (Method m : target.getClass().getMethods()) {
            if (m.getName().equals(name) && m.getParameterTypes().length == args.size()) {
                try {
                    return m.invoke(target, args.toArray());
                } catch (Exception e) {
                    // try another method with the same name
                }
            }
        }
        return null;
    }

    // ------------------------------------------------------------------
    // T(com.buspredict.model.CrowdLevel).LOW   - reading a constant of a class
    // ------------------------------------------------------------------

    private static class ClassReference {
        private final String className;

        ClassReference(String className) {
            this.className = className;
        }

        Object constant(String name) {
            try {
                Class<?> c = Class.forName(className);
                if (c.isEnum()) {
                    for (Object o : c.getEnumConstants()) {
                        if (((Enum<?>) o).name().equals(name)) return o;
                    }
                }
                return c.getField(name).get(null);
            } catch (Exception e) {
                return null;
            }
        }
    }

    // ------------------------------------------------------------------
    // #numbers.formatDecimal(...), #temporals.format(...), #lists.isEmpty(...) ...
    // ------------------------------------------------------------------

    private static class Utility {
        private final String name;

        Utility(String name) {
            this.name = name;
        }

        Object call(String method, List<Object> a) {
            if (name.equals("numbers") && method.equals("formatDecimal")) {
                int minDigits = ((Number) a.get(1)).intValue();
                int decimals = ((Number) a.get(2)).intValue();
                String text = String.format(Locale.US, "%." + decimals + "f", toNumber(a.get(0)));
                String whole = text.contains(".") ? text.substring(0, text.indexOf('.')) : text;
                StringBuilder zeros = new StringBuilder();
                for (int i = whole.length(); i < minDigits; i++) zeros.append('0');
                return zeros + text;
            }
            if (name.equals("numbers") && method.equals("formatPercent")) {
                int decimals = ((Number) a.get(2)).intValue();
                return String.format(Locale.US, "%." + decimals + "f", toNumber(a.get(0)) * 100) + "%";
            }
            if (name.equals("numbers") && method.equals("sequence")) {
                List<Integer> list = new ArrayList<Integer>();
                for (int i = ((Number) a.get(0)).intValue(); i <= ((Number) a.get(1)).intValue(); i++) list.add(i);
                return list;
            }
            if (name.equals("temporals") && method.equals("format")) {
                if (a.get(0) == null) return "";
                return DateTimeFormatter.ofPattern(String.valueOf(a.get(1))).format((TemporalAccessor) a.get(0));
            }
            if (name.equals("lists") && method.equals("isEmpty")) {
                return a.get(0) == null || ((Collection<?>) a.get(0)).isEmpty();
            }
            if (name.equals("lists") && method.equals("size")) {
                return a.get(0) == null ? 0 : ((Collection<?>) a.get(0)).size();
            }
            return null;
        }
    }

    /** How a value is printed inside HTML text. */
    public static String asText(Object v) {
        if (v == null) return "";
        if (v instanceof LocalTime) return ((LocalTime) v).format(DateTimeFormatter.ofPattern("HH:mm"));
        if (v instanceof LocalDate || v instanceof LocalDateTime) return v.toString();
        return v.toString();
    }
}
