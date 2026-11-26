package com.buspredict.web;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;

/**
 * Copies values from a submitted form into a Java object by calling its setters.
 * Example: the form field "routeNumber" is stored with setRouteNumber(...).
 */
public class FormBinder {

    public static <T> T bind(T target, Map<String, String> params) {
        for (Method m : target.getClass().getMethods()) {
            if (!m.getName().startsWith("set") || m.getParameterTypes().length != 1) continue;

            String property = Character.toLowerCase(m.getName().charAt(3)) + m.getName().substring(4);
            Class<?> type = m.getParameterTypes()[0];
            String text = params.get(property);

            try {
                if (text == null) {
                    // an unticked checkbox is not sent by the browser, so it means "false"
                    if (type == boolean.class) m.invoke(target, false);
                } else if (text.trim().length() > 0) {
                    Object value = convert(text.trim(), type);
                    if (value != null) m.invoke(target, value);
                }
            } catch (Exception e) {
                // a bad value (for example letters in a number field) is simply ignored
            }
        }
        return target;
    }

    private static Object convert(String text, Class<?> type) {
        if (type == String.class) return text;
        if (type == int.class || type == Integer.class) return Integer.valueOf((int) Double.parseDouble(text));
        if (type == long.class || type == Long.class) return Long.valueOf(text);
        if (type == double.class || type == Double.class) return Double.valueOf(text);
        if (type == boolean.class || type == Boolean.class) {
            return text.equalsIgnoreCase("true") || text.equalsIgnoreCase("on") || text.equals("1");
        }
        if (type == LocalDate.class) return LocalDate.parse(text);
        if (type == LocalTime.class) return LocalTime.parse(text);
        return null; // other types are not supported
    }
}
