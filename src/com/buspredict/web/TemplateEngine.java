package com.buspredict.web;

import com.buspredict.web.HtmlParser.Attr;
import com.buspredict.web.HtmlParser.ElementNode;
import com.buspredict.web.HtmlParser.Node;
import com.buspredict.web.HtmlParser.TextNode;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Builds a web page from an HTML template file and some data.
 *
 * The HTML files in web/templates were designed with special "th:" attributes, for example
 *      <span th:text="${route.routeName}">Sample name</span>
 * This class reads such a file, replaces every th: attribute by the real value taken from
 * the model (a Map of names to Java objects) and returns the finished HTML text.
 *
 * Supported attributes: th:text, th:if, th:unless, th:each, th:object, th:field, th:href,
 * th:src, th:action, th:value, th:style, th:title, th:attr, th:classappend, th:selected,
 * th:replace (page parts like the menu bar) and th:inline="javascript" (data for the charts).
 */
public class TemplateEngine {

    private final File templateDir;

    public TemplateEngine(File templateDir) {
        this.templateDir = templateDir;
    }

    /** Renders templates/<name>.html with the given model. */
    public String render(String name, Map<String, Object> model) throws Exception {
        ElementNode root = load(name);
        StringBuilder out = new StringBuilder();
        Context ctx = new Context(new HashMap<String, Object>(model));
        for (Node child : root.children) {
            renderNode(child, ctx, out);
        }
        return out.toString();
    }

    private ElementNode load(String name) throws Exception {
        File file = new File(templateDir, name + ".html");
        String html = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
        return HtmlParser.parse(html);
    }

    // ------------------------------------------------------------------
    // walking through the tree
    // ------------------------------------------------------------------

    private void renderNode(Node node, Context ctx, StringBuilder out) throws Exception {
        if (node instanceof TextNode) {
            out.append(((TextNode) node).text);
            return;
        }
        ElementNode e = (ElementNode) node;

        // 1) th:replace  -> the whole element is swapped for a part of another file
        String replace = e.attrValue("th:replace");
        if (replace != null) {
            ElementNode fragment = findFragment(replace);
            if (fragment != null) renderWithoutLoop(fragment, ctx, out);
            return;
        }

        // 2) th:each  -> repeat the element once for every item of a list
        String each = e.attrValue("th:each");
        if (each != null) {
            int colon = each.indexOf(" : ");
            String variable = each.substring(0, colon).split(",")[0].trim();
            Object list = ExpressionEvaluator.evaluate(each.substring(colon + 3), ctx);
            if (list instanceof Iterable) {
                for (Object item : (Iterable<?>) list) {
                    renderWithoutLoop(e, ctx.withVariable(variable, item), out);
                }
            }
            return;
        }
        renderWithoutLoop(e, ctx, out);
    }

    private void renderWithoutLoop(ElementNode e, Context ctx, StringBuilder out) throws Exception {
        // 3) th:if / th:unless
        String ifExpr = e.attrValue("th:if");
        if (ifExpr != null && !ExpressionEvaluator.isTrue(ExpressionEvaluator.evaluate(ifExpr, ctx))) return;
        String unlessExpr = e.attrValue("th:unless");
        if (unlessExpr != null && ExpressionEvaluator.isTrue(ExpressionEvaluator.evaluate(unlessExpr, ctx))) return;

        // 4) th:object  -> the object that *{...} expressions refer to
        String objectExpr = e.attrValue("th:object");
        if (objectExpr != null) ctx = ctx.withSelection(ExpressionEvaluator.evaluate(objectExpr, ctx));

        // 5) work out the final attributes
        List<Attr> attrs = new ArrayList<Attr>();
        for (Attr a : e.attrs) {
            if (!a.name.startsWith("th:") && !a.name.startsWith("xmlns:th")) {
                attrs.add(new Attr(a.name, a.value, a.quote));
            }
        }
        String tag = e.name.toLowerCase();
        Object fieldValue = null;
        boolean isSelectWithField = false;

        for (Attr a : e.attrs) {
            if (!a.name.startsWith("th:")) continue;
            String kind = a.name.substring(3);
            if (kind.equals("href") || kind.equals("src") || kind.equals("action") || kind.equals("value")
                    || kind.equals("style") || kind.equals("title")) {
                setAttr(attrs, kind, ExpressionEvaluator.asText(ExpressionEvaluator.evaluate(a.value, ctx)));
            } else if (kind.equals("attr")) {
                for (String pair : ExpressionEvaluator.splitTopLevel(a.value, ',')) {
                    int eq = pair.indexOf('=');
                    setAttr(attrs, pair.substring(0, eq).trim(),
                            ExpressionEvaluator.asText(ExpressionEvaluator.evaluate(pair.substring(eq + 1), ctx)));
                }
            } else if (kind.equals("classappend")) {
                String extra = ExpressionEvaluator.asText(ExpressionEvaluator.evaluate(a.value, ctx)).trim();
                if (extra.length() > 0) {
                    Attr existing = findAttr(attrs, "class");
                    if (existing == null) setAttr(attrs, "class", extra);
                    else existing.value = existing.value + " " + extra;
                }
            } else if (kind.equals("selected")) {
                setBooleanAttr(attrs, "selected", ExpressionEvaluator.isTrue(ExpressionEvaluator.evaluate(a.value, ctx)));
            } else if (kind.equals("field")) {
                String property = a.value.trim().replaceAll("^\\*\\{|\\}$", "");
                fieldValue = ExpressionEvaluator.getProperty(ctx.selection, property);
                applyField(tag, property, fieldValue, attrs, ctx);
                isSelectWithField = tag.equals("select");
            }
        }

        // an <option> inside <select th:field> is selected when its value matches the field value
        if (tag.equals("option") && ctx.selectValue != null && e.getAttr("th:selected") == null) {
            Attr value = findAttr(attrs, "value");
            setBooleanAttr(attrs, "selected", value != null && ctx.selectValue.equals(value.value));
        }
        if (isSelectWithField) ctx = ctx.withSelectValue(ExpressionEvaluator.asText(fieldValue));

        // 6) print the start tag
        out.append('<').append(e.name);
        for (Attr a : attrs) {
            out.append(' ').append(a.name);
            if (a.value != null) out.append('=').append(a.quote).append(a.value).append(a.quote);
        }
        if (e.selfClosed) {
            out.append("/>");
            return;
        }
        out.append('>');
        if (HtmlParser.isVoid(tag)) return;

        // 7) print the content
        String text = e.attrValue("th:text");
        if (text != null) {
            out.append(escape(ExpressionEvaluator.asText(ExpressionEvaluator.evaluate(text, ctx))));
        } else if (tag.equals("textarea") && e.getAttr("th:field") != null) {
            out.append(escape(ExpressionEvaluator.asText(fieldValue)));
        } else if (tag.equals("script") && "javascript".equals(e.attrValue("th:inline"))) {
            for (Node child : e.children) {
                if (child instanceof TextNode) out.append(inlineJavaScript(((TextNode) child).text, ctx));
            }
        } else {
            for (Node child : e.children) {
                renderNode(child, ctx, out);
            }
        }
        out.append("</").append(e.name).append('>');
    }

    // ------------------------------------------------------------------
    // th:field  (form inputs connected to a property of the th:object)
    // ------------------------------------------------------------------

    private void applyField(String tag, String property, Object value, List<Attr> attrs, Context ctx) {
        Attr typeAttr = findAttr(attrs, "type");
        String type = typeAttr == null ? "text" : typeAttr.value.toLowerCase();
        String text = value instanceof java.time.LocalTime
                ? ((java.time.LocalTime) value).format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
                : ExpressionEvaluator.asText(value);

        setAttr(attrs, "name", property);

        if (tag.equals("input") && type.equals("radio")) {
            Integer n = ctx.counters.get(property);
            n = (n == null) ? 1 : n + 1;
            ctx.counters.put(property, n);
            setAttr(attrs, "id", property + n);
            Attr own = findAttr(attrs, "value");
            setBooleanAttr(attrs, "checked", own != null && text.equals(own.value));
        } else if (tag.equals("input") && type.equals("checkbox")) {
            if (findAttr(attrs, "id") == null) setAttr(attrs, "id", property);
            setAttr(attrs, "value", "true");
            setBooleanAttr(attrs, "checked", Boolean.TRUE.equals(value));
        } else {
            if (findAttr(attrs, "id") == null) setAttr(attrs, "id", property);
            if (tag.equals("input")) setAttr(attrs, "value", text);
        }
    }

    // ------------------------------------------------------------------
    // th:inline="javascript":  /*[[${trend}]]*/ []   ->   the real data as JSON
    // ------------------------------------------------------------------

    private static final Pattern INLINE = Pattern.compile(
            "/\\*\\[\\[(.+?)\\]\\]\\*/\\s*(\\[\\]|\\{\\}|null|true|false|-?\\d+(\\.\\d+)?|\"[^\"]*\"|'[^']*')?");

    private String inlineJavaScript(String script, Context ctx) {
        Matcher m = INLINE.matcher(script);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            Object value = ExpressionEvaluator.evaluate(m.group(1), ctx);
            m.appendReplacement(sb, Matcher.quoteReplacement(Json.toJson(value)));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    // ------------------------------------------------------------------
    // fragments:  ~{layout/navbar :: navbar}
    // ------------------------------------------------------------------

    private ElementNode findFragment(String reference) throws Exception {
        String ref = reference.trim().replaceAll("^~\\{|\\}$", "");
        if (!ref.contains("::")) return null;
        String file = ref.substring(0, ref.indexOf("::")).trim();
        String fragmentName = ref.substring(ref.indexOf("::") + 2).trim();
        return searchFragment(load(file), fragmentName);
    }

    private ElementNode searchFragment(ElementNode node, String name) {
        String declared = node.attrValue("th:fragment");
        if (declared != null && declared.trim().split("\\(")[0].equals(name)) {
            // the fragment is printed without its own th:fragment attribute
            return node;
        }
        for (Node child : node.children) {
            if (child instanceof ElementNode) {
                ElementNode found = searchFragment((ElementNode) child, name);
                if (found != null) return found;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------
    // small helpers
    // ------------------------------------------------------------------

    private static Attr findAttr(List<Attr> attrs, String name) {
        for (Attr a : attrs) {
            if (a.name.equals(name)) return a;
        }
        return null;
    }

    private static void setAttr(List<Attr> attrs, String name, String value) {
        Attr existing = findAttr(attrs, name);
        String safe = value.replace("&", "&amp;").replace("\"", "&quot;").replace("<", "&lt;").replace(">", "&gt;");
        if (existing != null) {
            existing.value = safe;
            existing.quote = '"';
        } else {
            attrs.add(new Attr(name, safe, '"'));
        }
    }

    private static void setBooleanAttr(List<Attr> attrs, String name, boolean on) {
        Attr existing = findAttr(attrs, name);
        if (on && existing == null) attrs.add(new Attr(name, name, '"'));
        if (!on && existing != null) attrs.remove(existing);
    }

    public static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
