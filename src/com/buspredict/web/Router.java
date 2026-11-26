package com.buspredict.web;

/** Decides which controller method answers which address (URL). */
public class Router {

    private final PublicController site;
    private final AdminController admin;
    private final ApiController api;

    public Router(PublicController site, AdminController admin, ApiController api) {
        this.site = site;
        this.admin = admin;
        this.api = api;
    }

    public Response route(Request req) throws Exception {
        String path = req.path;
        boolean get = req.isGet();
        boolean post = req.isPost();

        // ----- passenger pages -----
        if (get && path.equals("/")) return site.home(req);
        if (get && path.equals("/routes")) return site.routes(req);
        if (get && path.equals("/about")) return site.about(req);
        if (get && path.equals("/predict")) return site.predictPage(req);
        if (post && path.equals("/predict")) return site.predictSubmit(req);
        if (get && path.equals("/compare")) return site.comparePage(req);
        if (post && path.equals("/compare")) return site.compareSubmit(req);

        // ----- JSON api -----
        if (get && path.startsWith("/api/routes/") && path.endsWith("/stops")) return api.stops(idIn(path));
        if (get && path.startsWith("/api/routes/") && path.endsWith("/buses")) return api.buses(idIn(path));
        if (post && path.equals("/api/predict")) return api.predict(req);
        if (get && path.equals("/api/telemetry/recent")) return api.recentTelemetry();

        // ----- admin pages -----
        if (get && (path.equals("/admin") || path.equals("/admin/") || path.equals("/admin/dashboard"))) return admin.dashboard(req);
        if (get && path.equals("/admin/login")) return admin.loginPage(req);
        if (post && path.equals("/admin/login")) return admin.login(req);
        if (get && path.equals("/admin/logout")) return admin.logout(req);
        if (get && path.equals("/admin/routes")) return admin.routesPage(req);
        if (post && path.equals("/admin/routes/save")) return admin.saveRoute(req);
        if (get && path.startsWith("/admin/routes/delete/")) return admin.deleteRoute(req, lastNumber(path));
        if (get && path.equals("/admin/buses")) return admin.busesPage(req);
        if (post && path.equals("/admin/buses/save")) return admin.saveBus(req);
        if (post && path.startsWith("/admin/buses/capacity/")) return admin.updateCapacity(req, lastNumber(path));
        if (get && path.startsWith("/admin/buses/delete/")) return admin.deleteBus(req, lastNumber(path));
        if (get && path.equals("/admin/telemetry")) return admin.telemetryPage(req);
        if (post && path.equals("/admin/telemetry/update")) return admin.saveTelemetry(req);
        if (get && path.equals("/admin/analytics")) return admin.analyticsPage(req);

        return Response.error(404, "Page not found: " + path);
    }

    /** "/api/routes/3/stops"  ->  3 */
    private Long idIn(String path) {
        String[] parts = path.split("/");
        return Long.valueOf(parts[3]);
    }

    /** "/admin/routes/delete/7"  ->  7 */
    private Long lastNumber(String path) {
        return Long.valueOf(path.substring(path.lastIndexOf('/') + 1));
    }
}
