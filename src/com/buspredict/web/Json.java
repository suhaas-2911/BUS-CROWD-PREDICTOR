package com.buspredict.web;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.time.temporal.TemporalAccessor;
import java.util.*;

/** Turns Java objects into JSON text (used by the /api pages and by the charts). */
public class Json {

    public static String toJson(Object value) {
        StringBuilder sb = new StringBuilder();
        write(value, sb, new ArrayList<Object>());
        return sb.toString();
    }

    private static void write(Object v, StringBuilder sb, List<Object> parents) {
        if (v == null) {
            sb.append("null");
        } else if (v instanceof Number || v instanceof Boolean) {
            sb.append(v.toString());
        } else if (v instanceof Enum) {
            quote(((Enum<?>) v).name(), sb);
        } else if (v instanceof CharSequence || v instanceof Character) {
            quote(v.toString(), sb);
        } else if (v instanceof java.time.LocalTime) {
            quote(((java.time.LocalTime) v).truncatedTo(java.time.temporal.ChronoUnit.SECONDS).toString(), sb);
        } else if (v instanceof TemporalAccessor) {
            quote(v.toString(), sb);
        } else if (v instanceof Map) {
            sb.append('{');
            boolean first = true;
            for (Map.Entry<?, ?> e : ((Map<?, ?>) v).entrySet()) {
                if (!first) sb.append(',');
                first = false;
                quote(String.valueOf(e.getKey()), sb);
                sb.append(':');
                write(e.getValue(), sb, parents);
            }
            sb.append('}');
        } else if (v instanceof Iterable) {
            sb.append('[');
            boolean first = true;
            for (Object item : (Iterable<?>) v) {
                if (!first) sb.append(',');
                first = false;
                write(item, sb, parents);
            }
            sb.append(']');
        } else {
            writeObject(v, sb, parents);
        }
    }

    /** Writes an object by calling all of its getX() / isX() methods. */
    private static void writeObject(Object obj, StringBuilder sb, List<Object> parents) {
        parents.add(obj);
        sb.append('{');
        boolean first = true;
        List<Method> methods = new ArrayList<Method>(Arrays.asList(obj.getClass().getMethods()));
        Collections.sort(methods, new Comparator<Method>() {
            public int compare(Method a, Method b) {
                return a.getName().compareTo(b.getName());
            }
        });
        for (Method m : methods) {
            String name = m.getName();
            if (m.getParameterTypes().length != 0 || Modifier.isStatic(m.getModifiers())) continue;
            String prop;
            if (name.startsWith("get") && name.length() > 3 && !name.equals("getClass")) {
                prop = name.substring(3);
            } else if (name.startsWith("is") && name.length() > 2 && m.getReturnType() == boolean.class) {
                prop = name.substring(2);
            } else {
                continue;
            }
            Object result;
            try {
                result = m.invoke(obj);
            } catch (Exception e) {
                continue;
            }
            if (isOneOfParents(result, parents)) continue; // avoid endless loops (route -> stop -> route ...)
            if (!first) sb.append(',');
            first = false;
            quote(Character.toLowerCase(prop.charAt(0)) + prop.substring(1), sb);
            sb.append(':');
            write(result, sb, parents);
        }
        sb.append('}');
        parents.remove(parents.size() - 1);
    }

    private static boolean isOneOfParents(Object o, List<Object> parents) {
        for (Object p : parents) {
            if (p == o) return true;
        }
        return false;
    }

    private static void quote(String s, StringBuilder sb) {
        sb.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"':  sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                case '<':  sb.append("\\u003c"); break;   // keeps "</script>" harmless inside a page
                default:
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
            }
        }
        sb.append('"');
    }

    /** Reads a flat JSON object like {"routeId":1,"holiday":false} into a map of strings. */
    public static Map<String, String> parseFlatObject(String json) {
        Map<String, String> map = new HashMap<String, String>();
        if (json == null) return map;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(
                "\"([^\"]+)\"\\s*:\\s*(\"([^\"]*)\"|[^,}\\s]+)").matcher(json);
        while (m.find()) {
            String value = m.group(3) != null ? m.group(3) : m.group(2);
            if (!value.equals("null")) map.put(m.group(1), value);
        }
        return map;
    }
}
