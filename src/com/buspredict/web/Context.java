package com.buspredict.web;

import java.util.HashMap;
import java.util.Map;

/** The variables that a template can use (the "model"), plus a few helpers for forms. */
public class Context {

    public final Map<String, Object> vars;
    public Object selection;             // the object chosen by th:object
    public String selectValue;           // value of the surrounding <select>, to mark the right <option>
    public final Map<String, Integer> counters; // numbering for radio buttons

    public Context(Map<String, Object> vars) {
        this.vars = vars;
        this.counters = new HashMap<String, Integer>();
    }

    private Context(Map<String, Object> vars, Object selection, String selectValue, Map<String, Integer> counters) {
        this.vars = vars;
        this.selection = selection;
        this.selectValue = selectValue;
        this.counters = counters;
    }

    /** A copy where one more variable is defined (used inside th:each). */
    public Context withVariable(String name, Object value) {
        Map<String, Object> copy = new HashMap<String, Object>(vars);
        copy.put(name, value);
        return new Context(copy, selection, selectValue, counters);
    }

    public Context withSelection(Object obj) {
        return new Context(vars, obj, selectValue, counters);
    }

    public Context withSelectValue(String value) {
        return new Context(vars, selection, value, counters);
    }
}
