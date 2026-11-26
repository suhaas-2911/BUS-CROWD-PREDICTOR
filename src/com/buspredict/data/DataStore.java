package com.buspredict.data;

import com.buspredict.model.*;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.*;

/**
 * The "database" of the project.
 * Everything is kept in simple ArrayLists in memory, so no MySQL or any
 * other software has to be installed. Data is loaded once by SeedData.
 */
public class DataStore {

    private final List<User> users = new ArrayList<User>();
    private final List<BusRoute> routes = new ArrayList<BusRoute>();
    private final List<Bus> buses = new ArrayList<Bus>();
    private final List<PassengerTelemetry> telemetry = new ArrayList<PassengerTelemetry>();
    private final List<HistoricalCrowdData> history = new ArrayList<HistoricalCrowdData>();
    private final List<PredictionRecord> predictions = new ArrayList<PredictionRecord>();

    // one id counter per kind of object
    private long nextUserId = 1, nextRouteId = 1, nextBusId = 1;
    private long nextTelemetryId = 1, nextHistoryId = 1, nextPredictionId = 1;

    // ---------------- users ----------------
    public synchronized User saveUser(User u) {
        if (u.getId() == null) u.setId(nextUserId++);
        users.add(u);
        return u;
    }

    public synchronized User findUser(String username) {
        for (User u : users) {
            if (u.getUsername().equals(username)) return u;
        }
        return null;
    }

    // ---------------- routes ----------------
    public synchronized BusRoute saveRoute(BusRoute r) {
        if (r.getId() == null) {
            r.setId(nextRouteId++);
            routes.add(r);
        }
        return r;
    }

    public synchronized void deleteRoute(Long id) {
        BusRoute r = findRoute(id);
        if (r == null) return;
        routes.remove(r);
        // a bus cannot run on a route that no longer exists
        for (Bus b : new ArrayList<Bus>(buses)) {
            if (b.getRoute() == r) buses.remove(b);
        }
    }

    public synchronized BusRoute findRoute(Long id) {
        if (id == null) return null;
        for (BusRoute r : routes) {
            if (r.getId().equals(id)) return r;
        }
        return null;
    }

    public synchronized List<BusRoute> allRoutes() {
        return new ArrayList<BusRoute>(routes);
    }

    public synchronized List<BusRoute> activeRoutes() {
        List<BusRoute> result = new ArrayList<BusRoute>();
        for (BusRoute r : routes) {
            if (r.isActive()) result.add(r);
        }
        return result;
    }

    /** Routes whose number, name, origin or destination contains the search text. */
    public synchronized List<BusRoute> searchRoutes(String text) {
        String q = text.toLowerCase().trim();
        List<BusRoute> result = new ArrayList<BusRoute>();
        for (BusRoute r : routes) {
            if (contains(r.getRouteName(), q) || contains(r.getRouteNumber(), q)
                    || contains(r.getOrigin(), q) || contains(r.getDestination(), q)
                    || contains(r.getDescription(), q)) {
                result.add(r);
            }
        }
        return result;
    }

    private boolean contains(String value, String q) {
        return value != null && value.toLowerCase().contains(q);
    }

    public synchronized long routeCount() {
        return routes.size();
    }

    // ---------------- buses ----------------
    public synchronized Bus saveBus(Bus b) {
        if (b.getId() == null) {
            b.setId(nextBusId++);
            buses.add(b);
        }
        return b;
    }

    public synchronized void deleteBus(Long id) {
        Bus b = findBus(id);
        if (b != null) buses.remove(b);
    }

    public synchronized Bus findBus(Long id) {
        if (id == null) return null;
        for (Bus b : buses) {
            if (b.getId().equals(id)) return b;
        }
        return null;
    }

    public synchronized List<Bus> allBuses() {
        return new ArrayList<Bus>(buses);
    }

    public synchronized List<Bus> busesOnRoute(Long routeId) {
        List<Bus> result = new ArrayList<Bus>();
        for (Bus b : buses) {
            if (b.getRoute() != null && b.getRoute().getId().equals(routeId)) result.add(b);
        }
        return result;
    }

    public synchronized long busCount() {
        return buses.size();
    }

    // ---------------- telemetry (sensor readings) ----------------
    public synchronized PassengerTelemetry saveTelemetry(PassengerTelemetry t) {
        t.setId(nextTelemetryId++);
        telemetry.add(t);
        return t;
    }

    /** All readings, newest first. */
    private List<PassengerTelemetry> newestFirst() {
        List<PassengerTelemetry> sorted = new ArrayList<PassengerTelemetry>(telemetry);
        Collections.sort(sorted, new Comparator<PassengerTelemetry>() {
            public int compare(PassengerTelemetry a, PassengerTelemetry b) {
                return b.getTimestamp().compareTo(a.getTimestamp());
            }
        });
        return sorted;
    }

    public synchronized PassengerTelemetry latestTelemetryForBus(Bus bus) {
        for (PassengerTelemetry t : newestFirst()) {
            if (t.getBus() == bus) return t;
        }
        return null;
    }

    public synchronized List<PassengerTelemetry> recentTelemetryForRoute(Long routeId) {
        List<PassengerTelemetry> result = new ArrayList<PassengerTelemetry>();
        for (PassengerTelemetry t : newestFirst()) {
            Bus b = t.getBus();
            if (b != null && b.getRoute() != null && b.getRoute().getId().equals(routeId)) result.add(t);
            if (result.size() == 10) break;
        }
        return result;
    }

    public synchronized List<PassengerTelemetry> recentTelemetry(int limit) {
        List<PassengerTelemetry> all = newestFirst();
        return new ArrayList<PassengerTelemetry>(all.subList(0, Math.min(limit, all.size())));
    }

    public synchronized long telemetryCountSince(LocalDateTime since) {
        long count = 0;
        for (PassengerTelemetry t : telemetry) {
            if (!t.getTimestamp().isBefore(since)) count++;
        }
        return count;
    }

    // ---------------- historical data ----------------
    public synchronized void saveHistory(HistoricalCrowdData h) {
        h.setId(nextHistoryId++);
        history.add(h);
    }

    public synchronized HistoricalCrowdData findHistory(BusRoute route, DayOfWeek day, int hour) {
        for (HistoricalCrowdData h : history) {
            if (h.getRoute() == route && h.getDayOfWeek() == day && h.getHourOfDay() == hour) return h;
        }
        return null;
    }

    // ---------------- prediction log ----------------
    public synchronized void savePrediction(PredictionRecord p) {
        p.setId(nextPredictionId++);
        predictions.add(p);
    }

    public synchronized long predictionCount() {
        return predictions.size();
    }

    public synchronized List<PredictionRecord> recentPredictions(int limit) {
        List<PredictionRecord> sorted = new ArrayList<PredictionRecord>(predictions);
        Collections.sort(sorted, new Comparator<PredictionRecord>() {
            public int compare(PredictionRecord a, PredictionRecord b) {
                return b.getQueriedAt().compareTo(a.getQueriedAt());
            }
        });
        return new ArrayList<PredictionRecord>(sorted.subList(0, Math.min(limit, sorted.size())));
    }
}
