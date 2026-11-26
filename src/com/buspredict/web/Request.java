package com.buspredict.web;

import java.util.HashMap;
import java.util.Map;

/** Everything we need to know about one browser request. */
public class Request {

    public final String method;                 // GET or POST
    public final String path;                   // for example /predict
    public final Map<String, String> params;    // values from the address (?a=1) and from submitted forms
    public final String body;                   // raw body text (used by the JSON api)
    public final Session session;

    public Request(String method, String path, Map<String, String> params, String body, Session session) {
        this.method = method;
        this.path = path;
        this.params = params;
        this.body = body;
        this.session = session;
    }

    public String param(String name) {
        return params.get(name);
    }

    /** Reads a number parameter, or returns null when it is missing / not a number. */
    public Long longParam(String name) {
        try {
            return Long.valueOf(params.get(name).trim());
        } catch (Exception e) {
            return null;
        }
    }

    public boolean isGet() {
        return method.equals("GET");
    }

    public boolean isPost() {
        return method.equals("POST");
    }

    /** Remembers things for one visitor (for example "is the admin logged in?"). */
    public static class Session {
        public final Map<String, Object> attributes = new HashMap<String, Object>();
        public final Map<String, Object> flash = new HashMap<String, Object>(); // one-time messages
    }
}
