package com.buspredict.web;

import java.nio.charset.StandardCharsets;

/** What we send back to the browser. */
public class Response {

    public int status = 200;
    public String contentType = "text/html; charset=UTF-8";
    public byte[] body = new byte[0];
    public String redirectTo;

    public static Response html(String html) {
        Response r = new Response();
        r.body = html.getBytes(StandardCharsets.UTF_8);
        return r;
    }

    public static Response json(String json) {
        Response r = new Response();
        r.contentType = "application/json; charset=UTF-8";
        r.body = json.getBytes(StandardCharsets.UTF_8);
        return r;
    }

    public static Response redirect(String url) {
        Response r = new Response();
        r.status = 302;
        r.redirectTo = url;
        return r;
    }

    public static Response error(int status, String message) {
        Response r = html("<!DOCTYPE html><html><body style=\"font-family:sans-serif;padding:40px\"><h1>"
                + status + "</h1><p>" + TemplateEngine.escape(message) + "</p><p><a href=\"/\">Back to home</a></p></body></html>");
        r.status = status;
        return r;
    }
}
