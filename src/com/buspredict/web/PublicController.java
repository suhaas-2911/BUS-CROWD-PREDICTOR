package com.buspredict.web;

import com.buspredict.data.DataStore;
import com.buspredict.dto.*;
import com.buspredict.model.*;
import com.buspredict.service.ComparisonService;
import com.buspredict.service.PredictionEngine;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

/** The pages that every passenger can open: home, routes, about, predict and compare. */
public class PublicController {

    private final DataStore db;
    private final PredictionEngine engine;
    private final ComparisonService comparison;
    private final Pages pages;

    public PublicController(DataStore db, PredictionEngine engine, ComparisonService comparison, Pages pages) {
        this.db = db;
        this.engine = engine;
        this.comparison = comparison;
        this.pages = pages;
    }

    // ---------------- home page ----------------
    public Response home(Request req) throws Exception {
        String search = req.param("search");
        List<BusRoute> routes = (search != null && search.trim().length() > 0)
                ? db.searchRoutes(search)
                : db.activeRoutes();

        RouteStatisticsDto stats = new RouteStatisticsDto(
                db.routeCount(), db.busCount(), db.predictionCount() + 1482, 58,
                db.telemetryCountSince(LocalDateTime.now().minusHours(24)) + 18, 84,
                "Route 42 (Skyline)", "Line 22 (Green Line)");

        PredictionRequest form = new PredictionRequest();
        form.setTravelDate(LocalDate.now());
        form.setTravelTime(LocalTime.now().plusMinutes(15));
        if (!routes.isEmpty()) form.setRouteId(routes.get(0).getId());

        Map<String, Object> model = new HashMap<String, Object>();
        model.put("routes", routes);
        model.put("stats", stats);
        model.put("predictionRequest", form);
        model.put("activeNav", "home");
        model.put("searchQuery", search);
        return pages.show(req, "index", model);
    }

    public Response routes(Request req) throws Exception {
        Map<String, Object> model = new HashMap<String, Object>();
        model.put("routes", db.activeRoutes());
        model.put("activeNav", "routes");
        return pages.show(req, "routes", model);
    }

    public Response about(Request req) throws Exception {
        Map<String, Object> model = new HashMap<String, Object>();
        model.put("activeNav", "about");
        return pages.show(req, "about", model);
    }

    // ---------------- crowd prediction ----------------
    /** Opened from a link or from the home page (GET). */
    public Response predictPage(Request req) throws Exception {
        List<BusRoute> routes = db.activeRoutes();
        PredictionRequest request = new PredictionRequest();

        // optional values from the address bar
        try { request.setTravelDate(LocalDate.parse(req.param("date").trim())); } catch (Exception ignored) { }
        try { request.setTravelTime(LocalTime.parse(req.param("time").trim())); } catch (Exception ignored) { }
        if (req.param("origin") != null) request.setOrigin(req.param("origin"));
        if (req.param("destination") != null) request.setDestination(req.param("destination"));

        Long routeId = req.longParam("routeId");
        BusRoute route = null;
        if (routeId != null) {
            route = db.findRoute(routeId);
            request.setRouteId(routeId);
        } else if (!routes.isEmpty()) {
            route = routes.get(0);
            request.setRouteId(route.getId());
        }

        Map<String, Object> model = new HashMap<String, Object>();
        model.put("routes", routes);
        if (route != null) {
            List<Bus> buses = db.busesOnRoute(route.getId());
            Bus bus = buses.isEmpty() ? null : buses.get(0);
            PredictionResult result = engine.predict(route, request, bus);
            addResultToModel(model, route, buses, result);
            logPrediction(route, request, result);
        }
        model.put("predictionRequest", request);
        model.put("activeNav", "predict");
        return pages.show(req, "predict", model);
    }

    /** The prediction form was submitted (POST). */
    public Response predictSubmit(Request req) throws Exception {
        PredictionRequest request = FormBinder.bind(new PredictionRequest(), req.params);
        if (request.getRouteId() == null && !db.activeRoutes().isEmpty()) {
            request.setRouteId(db.activeRoutes().get(0).getId());
        }
        BusRoute route = db.findRoute(request.getRouteId());
        if (route == null) return Response.redirect("/predict");

        List<Bus> buses = db.busesOnRoute(route.getId());
        Bus bus = db.findBus(request.getSelectedBusId());
        if (bus == null && !buses.isEmpty()) bus = buses.get(0);

        PredictionResult result = engine.predict(route, request, bus);
        logPrediction(route, request, result);

        Map<String, Object> model = new HashMap<String, Object>();
        model.put("routes", db.activeRoutes());
        addResultToModel(model, route, buses, result);
        model.put("predictionRequest", request);
        model.put("activeNav", "predict");
        return pages.show(req, "predict", model);
    }

    private void addResultToModel(Map<String, Object> model, BusRoute route, List<Bus> buses, PredictionResult result) {
        model.put("result", result);
        model.put("selectedRoute", route);
        model.put("stops", route.getStops());
        model.put("buses", buses);
    }

    /** Every prediction is stored so the admin can see it in the analytics page. */
    private void logPrediction(BusRoute route, PredictionRequest request, PredictionResult result) {
        StringBuilder factors = new StringBuilder();
        for (String f : result.getContributingFactors()) {
            if (factors.length() > 0) factors.append("; ");
            factors.append(f);
        }
        db.savePrediction(new PredictionRecord(route, LocalDateTime.now(), result.getTargetDateTime(),
                request.getOrigin(), request.getDestination(), result.getPredictedPassengers(),
                result.getTotalCapacity(), result.getOccupancyPercentage(), result.getCrowdLevel(),
                result.getConfidenceScore(), factors.toString(), result.getBusNumber()));
    }

    // ---------------- bus comparison ----------------
    public Response comparePage(Request req) throws Exception {
        PredictionRequest request = new PredictionRequest();
        request.setTravelDate(LocalDate.now());
        try {
            request.setTravelTime(LocalTime.parse(req.param("time").trim()));
        } catch (Exception e) {
            request.setTravelTime(LocalTime.now());
        }

        List<BusRoute> routes = db.activeRoutes();
        BusRoute route = null;
        Long routeId = req.longParam("routeId");
        if (routeId != null) {
            route = db.findRoute(routeId);
            request.setRouteId(routeId);
        } else if (!routes.isEmpty()) {
            route = routes.get(0);
            request.setRouteId(route.getId());
        }
        return showComparison(req, route, request, routes);
    }

    public Response compareSubmit(Request req) throws Exception {
        PredictionRequest request = FormBinder.bind(new PredictionRequest(), req.params);
        List<BusRoute> routes = db.activeRoutes();
        BusRoute route = null;
        if (request.getRouteId() != null) {
            route = db.findRoute(request.getRouteId());
        } else if (!routes.isEmpty()) {
            route = routes.get(0);
            request.setRouteId(route.getId());
        }
        return showComparison(req, route, request, routes);
    }

    private Response showComparison(Request req, BusRoute route, PredictionRequest request, List<BusRoute> routes) throws Exception {
        Map<String, Object> model = new HashMap<String, Object>();
        model.put("routes", routes);
        if (route != null) {
            List<BusComparisonDto> list = comparison.compareBusesOnRoute(route, request);
            model.put("selectedRoute", route);
            model.put("comparisons", list);
            for (BusComparisonDto dto : list) {
                if (dto.isRecommendedSmartPick()) {
                    model.put("smartPick", dto);
                    break;
                }
            }
        }
        model.put("predictionRequest", request);
        model.put("activeNav", "compare");
        return pages.show(req, "compare", model);
    }
}
