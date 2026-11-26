package com.buspredict.web;

import java.util.Map;

/** Small helper: renders a template and also adds the one-time (flash) messages. */
public class Pages {

    private final TemplateEngine engine;

    public Pages(TemplateEngine engine) {
        this.engine = engine;
    }

    public Response show(Request req, String template, Map<String, Object> model) throws Exception {
        // messages saved before a redirect, like "Route saved", are shown once
        model.putAll(req.session.flash);
        req.session.flash.clear();
        return Response.html(engine.render(template, model));
    }
}
