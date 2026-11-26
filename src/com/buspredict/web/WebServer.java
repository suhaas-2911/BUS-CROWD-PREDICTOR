package com.buspredict.web;

import com.buspredict.data.DataStore;
import com.buspredict.service.ComparisonService;
import com.buspredict.service.PredictionEngine;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;

/**
 * The web server. It uses the HttpServer that is already inside the JDK,
 * so nothing has to be downloaded or installed.
 *
 * For every request it:  1) finds the visitor's session,  2) reads the form values,
 * 3) asks the Router which controller method to call,  4) sends the answer back.
 */
public class WebServer implements HttpHandler {

    private final File staticDir;
    private final Router router;
    private final Map<String, Request.Session> sessions = new ConcurrentHashMap<String, Request.Session>();
    private HttpServer server;

    public WebServer(File webDir, DataStore db) {
        this.staticDir = new File(webDir, "static");

        PredictionEngine engine = new PredictionEngine(db);
        ComparisonService comparison = new ComparisonService(db, engine);
        Pages pages = new Pages(new TemplateEngine(new File(webDir, "templates")));

        this.router = new Router(
                new PublicController(db, engine, comparison, pages),
                new AdminController(db, pages),
                new ApiController(db, engine));
    }

    /** Starts listening on the first free port from the given one (8080, then 8081, ...). */
    public int start(int firstPort) throws Exception {
        for (int port = firstPort; port < firstPort + 20; port++) {
            try {
                server = HttpServer.create(new InetSocketAddress(port), 0);
                server.createContext("/", this);
                server.setExecutor(Executors.newFixedThreadPool(8));
                server.start();
                return port;
            } catch (java.net.BindException busy) {
                // this port is used by another program, try the next one
            }
        }
        throw new IllegalStateException("No free port found between " + firstPort + " and " + (firstPort + 19));
    }

    @Override
    public void handle(HttpExchange exchange) {
        try {
            String path = exchange.getRequestURI().getPath();

            // css, javascript and images are plain files
            if (path.startsWith("/css/") || path.startsWith("/js/") || path.startsWith("/images/")) {
                sendFile(exchange, path);
                return;
            }

            // find (or create) the session of this visitor using a cookie
            String sessionId = readSessionCookie(exchange);
            boolean newSession = false;
            if (sessionId == null || !sessions.containsKey(sessionId)) {
                sessionId = UUID.randomUUID().toString();
                sessions.put(sessionId, new Request.Session());
                newSession = true;
            }

            // read values from the address (?a=1) and from the submitted form
            String body = readBody(exchange.getRequestBody());
            Map<String, String> params = new HashMap<String, String>();
            parseParams(exchange.getRequestURI().getRawQuery(), params);
            String contentType = exchange.getRequestHeaders().getFirst("Content-Type");
            if (contentType == null || !contentType.contains("json")) parseParams(body, params);

            Request request = new Request(exchange.getRequestMethod(), path, params, body, sessions.get(sessionId));
            Response response;
            try {
                response = router.route(request);
            } catch (Exception e) {
                e.printStackTrace();
                response = Response.error(500, "Something went wrong: " + e);
            }
            send(exchange, response, newSession ? sessionId : null);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            exchange.close();
        }
    }

    private void send(HttpExchange exchange, Response response, String newSessionId) throws Exception {
        Headers headers = exchange.getResponseHeaders();
        headers.set("Content-Type", response.contentType);
        if (newSessionId != null) headers.add("Set-Cookie", "BUSSESSION=" + newSessionId + "; Path=/; HttpOnly");
        if (response.redirectTo != null) headers.set("Location", response.redirectTo);
        exchange.sendResponseHeaders(response.status, response.body.length == 0 ? -1 : response.body.length);
        if (response.body.length > 0) {
            OutputStream out = exchange.getResponseBody();
            out.write(response.body);
            out.close();
        }
    }

    private void sendFile(HttpExchange exchange, String path) throws Exception {
        File file = new File(staticDir, path).getCanonicalFile();
        // never leave the static folder (protects against ../ in the address)
        if (!file.getPath().startsWith(staticDir.getCanonicalPath()) || !file.isFile()) {
            send(exchange, Response.error(404, "File not found: " + path), null);
            return;
        }
        Response r = new Response();
        r.contentType = contentTypeFor(file.getName());
        r.body = Files.readAllBytes(file.toPath());
        send(exchange, r, null);
    }

    private String contentTypeFor(String name) {
        String n = name.toLowerCase();
        if (n.endsWith(".css")) return "text/css; charset=UTF-8";
        if (n.endsWith(".js")) return "application/javascript; charset=UTF-8";
        if (n.endsWith(".svg")) return "image/svg+xml";
        if (n.endsWith(".png")) return "image/png";
        if (n.endsWith(".jpg") || n.endsWith(".jpeg")) return "image/jpeg";
        if (n.endsWith(".gif")) return "image/gif";
        if (n.endsWith(".ico")) return "image/x-icon";
        if (n.endsWith(".woff2")) return "font/woff2";
        return "application/octet-stream";
    }

    private String readSessionCookie(HttpExchange exchange) {
        String header = exchange.getRequestHeaders().getFirst("Cookie");
        if (header == null) return null;
        for (String part : header.split(";")) {
            String p = part.trim();
            if (p.startsWith("BUSSESSION=")) return p.substring("BUSSESSION=".length());
        }
        return null;
    }

    private String readBody(InputStream in) throws Exception {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[4096];
        int n;
        while ((n = in.read(chunk)) > 0) buffer.write(chunk, 0, n);
        return new String(buffer.toByteArray(), StandardCharsets.UTF_8);
    }

    /** "a=1&b=hello%20world"  ->  {a=1, b=hello world} */
    private void parseParams(String text, Map<String, String> into) throws Exception {
        if (text == null || text.length() == 0) return;
        for (String pair : text.split("&")) {
            int eq = pair.indexOf('=');
            String key = URLDecoder.decode(eq < 0 ? pair : pair.substring(0, eq), "UTF-8");
            String value = eq < 0 ? "" : URLDecoder.decode(pair.substring(eq + 1), "UTF-8");
            if (!into.containsKey(key)) into.put(key, value);
        }
    }
}
