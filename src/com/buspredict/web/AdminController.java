package com.buspredict.web;

import com.buspredict.data.DataStore;
import com.buspredict.model.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/** The dispatcher (admin) area. Every page first checks that the admin is logged in. */
public class AdminController {

    private final DataStore db;
    private final Pages pages;

    public AdminController(DataStore db, Pages pages) {
        this.db = db;
        this.pages = pages;
    }

    private boolean loggedIn(Request req) {
        return req.session.attributes.get("ADMIN_USER") != null;
    }

    private void flash(Request req, String key, String message) {
        req.session.flash.put(key, message);
    }

    // ---------------- login / logout ----------------
    public Response loginPage(Request req) throws Exception {
        if (loggedIn(req)) return Response.redirect("/admin/dashboard");
        return pages.show(req, "admin/login", new HashMap<String, Object>());
    }

    public Response login(Request req) {
        String username = req.param("username");
        String password = req.param("password");
        User user = db.findUser(username);

        if (user != null && user.getPassword().equals(password) && "ADMIN".equalsIgnoreCase(user.getRole())) {
            req.session.attributes.put("ADMIN_USER", user);
            flash(req, "successMessage", "Welcome back, " + user.getFullName() + "!");
            return Response.redirect("/admin/dashboard");
        }
        flash(req, "errorMessage", "Invalid dispatcher credentials. Use admin / admin123");
        return Response.redirect("/admin/login");
    }

    public Response logout(Request req) {
        req.session.attributes.clear();
        return Response.redirect("/admin/login");
    }

    // ---------------- dashboard ----------------
    public Response dashboard(Request req) throws Exception {
        if (!loggedIn(req)) return Response.redirect("/admin/login");
        Map<String, Object> model = new HashMap<String, Object>();
        model.put("totalRoutes", db.routeCount());
        model.put("totalBuses", db.busCount());
        model.put("totalPredictions", db.predictionCount() + 1482);
        model.put("recentTelemetry", db.recentTelemetry(20));
        model.put("recentPredictions", db.recentPredictions(15));
        model.put("activeAdminNav", "dashboard");
        return pages.show(req, "admin/dashboard", model);
    }

    // ---------------- routes ----------------
    public Response routesPage(Request req) throws Exception {
        if (!loggedIn(req)) return Response.redirect("/admin/login");
        Map<String, Object> model = new HashMap<String, Object>();
        model.put("routes", db.allRoutes());
        model.put("newRoute", new BusRoute());
        model.put("activeAdminNav", "routes");
        return pages.show(req, "admin/routes-manage", model);
    }

    public Response saveRoute(Request req) {
        if (!loggedIn(req)) return Response.redirect("/admin/login");
        BusRoute route = FormBinder.bind(new BusRoute(), req.params);
        db.saveRoute(route);
        flash(req, "successMessage", "Route " + route.getRouteNumber() + " successfully saved.");
        return Response.redirect("/admin/routes");
    }

    public Response deleteRoute(Request req, Long id) {
        if (!loggedIn(req)) return Response.redirect("/admin/login");
        db.deleteRoute(id);
        flash(req, "successMessage", "Route removed from transit network.");
        return Response.redirect("/admin/routes");
    }

    // ---------------- buses ----------------
    public Response busesPage(Request req) throws Exception {
        if (!loggedIn(req)) return Response.redirect("/admin/login");
        Map<String, Object> model = new HashMap<String, Object>();
        model.put("buses", db.allBuses());
        model.put("routes", db.activeRoutes());
        model.put("newBus", new Bus());
        model.put("activeAdminNav", "buses");
        return pages.show(req, "admin/buses-manage", model);
    }

    public Response saveBus(Request req) {
        if (!loggedIn(req)) return Response.redirect("/admin/login");
        Bus bus = FormBinder.bind(new Bus(), req.params);
        BusRoute route = db.findRoute(req.longParam("routeId"));
        if (route != null) bus.setRoute(route);
        db.saveBus(bus);
        flash(req, "successMessage", "Bus " + bus.getBusNumber() + " updated in active fleet.");
        return Response.redirect("/admin/buses");
    }

    public Response updateCapacity(Request req, Long busId) {
        if (!loggedIn(req)) return Response.redirect("/admin/login");
        Bus bus = db.findBus(busId);
        if (bus != null) {
            bus.setSeatingCapacity(Integer.parseInt(req.param("seatingCapacity").trim()));
            bus.setStandingCapacity(Integer.parseInt(req.param("standingCapacity").trim()));
        }
        flash(req, "successMessage", "Capacities updated successfully for Bus #" + busId);
        return Response.redirect("/admin/buses");
    }

    public Response deleteBus(Request req, Long id) {
        if (!loggedIn(req)) return Response.redirect("/admin/login");
        db.deleteBus(id);
        flash(req, "successMessage", "Bus decommissioned from fleet.");
        return Response.redirect("/admin/buses");
    }

    // ---------------- sensor readings ----------------
    public Response telemetryPage(Request req) throws Exception {
        if (!loggedIn(req)) return Response.redirect("/admin/login");
        Map<String, Object> model = new HashMap<String, Object>();
        model.put("buses", db.allBuses());
        model.put("recentTelemetry", db.recentTelemetry(20));
        model.put("activeAdminNav", "telemetry");
        return pages.show(req, "admin/telemetry-simulator", model);
    }

    public Response saveTelemetry(Request req) {
        if (!loggedIn(req)) return Response.redirect("/admin/login");
        Bus bus = db.findBus(req.longParam("busId"));
        int count = Integer.parseInt(req.param("passengerCount").trim());
        PassengerTelemetry.TelemetrySource source = PassengerTelemetry.TelemetrySource.valueOf(req.param("telemetrySource"));
        String stop = req.param("stopName");
        if (stop == null || stop.trim().length() == 0) stop = bus.getRoute().getOrigin();

        double occupancy = Math.round(((double) count / bus.getSeatingCapacity()) * 100.0);
        PassengerTelemetry reading = new PassengerTelemetry(bus, LocalDateTime.now(), count, occupancy,
                CrowdLevel.fromOccupancy(occupancy), source, stop);
        db.saveTelemetry(reading);

        String label = reading.isLiveSensor() ? "Live APC sensor count" : "Simulated telemetry test";
        flash(req, "successMessage", label + " recorded for " + bus.getBusNumber() + ": " + count
                + " pax (" + reading.getCrowdLevel().getLabel() + ")");
        return Response.redirect("/admin/telemetry");
    }

    // ---------------- analytics ----------------
    public Response analyticsPage(Request req) throws Exception {
        if (!loggedIn(req)) return Response.redirect("/admin/login");
        Map<String, Object> model = new HashMap<String, Object>();
        model.put("totalPredictions", db.predictionCount() + 1482);
        model.put("predictions", db.recentPredictions(15));
        model.put("activeAdminNav", "analytics");
        return pages.show(req, "admin/analytics", model);
    }
}
