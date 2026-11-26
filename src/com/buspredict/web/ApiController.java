package com.buspredict.web;

import com.buspredict.data.DataStore;
import com.buspredict.dto.PredictionRequest;
import com.buspredict.model.*;
import com.buspredict.service.PredictionEngine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** JSON data for the JavaScript on the pages (for example the list of stops of a route). */
public class ApiController {

    private final DataStore db;
    private final PredictionEngine engine;

    public ApiController(DataStore db, PredictionEngine engine) {
        this.db = db;
        this.engine = engine;
    }

    public Response stops(Long routeId) {
        BusRoute route = db.findRoute(routeId);
        List<BusStop> stops = route == null ? new ArrayList<BusStop>() : new ArrayList<BusStop>(route.getStops());
        Collections.sort(stops, new Comparator<BusStop>() {
            public int compare(BusStop a, BusStop b) {
                return a.getStopSequence() - b.getStopSequence();
            }
        });
        return Response.json(Json.toJson(stops));
    }

    public Response buses(Long routeId) {
        return Response.json(Json.toJson(db.busesOnRoute(routeId)));
    }

    public Response predict(Request req) {
        PredictionRequest request = FormBinder.bind(new PredictionRequest(), Json.parseFlatObject(req.body));
        if (request.getRouteId() == null) return Response.error(400, "Route ID is required");
        BusRoute route = db.findRoute(request.getRouteId());
        if (route == null) return Response.error(404, "Route not found");
        List<Bus> buses = db.busesOnRoute(route.getId());
        return Response.json(Json.toJson(engine.predict(route, request, buses.isEmpty() ? null : buses.get(0))));
    }

    public Response recentTelemetry() {
        return Response.json(Json.toJson(db.recentTelemetry(20)));
    }
}
