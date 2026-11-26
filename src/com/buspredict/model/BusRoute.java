package com.buspredict.model;

import java.util.ArrayList;
import java.util.List;

// A bus route (for example Route 42) with its stops and how popular it is.
public class BusRoute {

    private Long id;

    private String routeNumber;

    private String routeName;

    private String origin;

    private String destination;

    private double distanceKm;

    private int averageDurationMinutes;

    private double popularityMultiplier = 1.0;

    private boolean active = true;

    private String description;

    private List<BusStop> stops = new ArrayList<>();

    private List<Bus> buses = new ArrayList<>();

    public BusRoute() {}

    public BusRoute(String routeNumber, String routeName, String origin, String destination,
                    double distanceKm, int averageDurationMinutes, double popularityMultiplier, String description) {
        this.routeNumber = routeNumber;
        this.routeName = routeName;
        this.origin = origin;
        this.destination = destination;
        this.distanceKm = distanceKm;
        this.averageDurationMinutes = averageDurationMinutes;
        this.popularityMultiplier = popularityMultiplier;
        this.description = description;
        this.active = true;
    }

    public void addStop(BusStop stop) {
        stops.add(stop);
        stop.setRoute(this);
    }

    public void removeStop(BusStop stop) {
        stops.remove(stop);
        stop.setRoute(null);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRouteNumber() {
        return routeNumber;
    }

    public void setRouteNumber(String routeNumber) {
        this.routeNumber = routeNumber;
    }

    public String getRouteName() {
        return routeName;
    }

    public void setRouteName(String routeName) {
        this.routeName = routeName;
    }

    public String getOrigin() {
        return origin;
    }

    public void setOrigin(String origin) {
        this.origin = origin;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public int getAverageDurationMinutes() {
        return averageDurationMinutes;
    }

    public void setAverageDurationMinutes(int averageDurationMinutes) {
        this.averageDurationMinutes = averageDurationMinutes;
    }

    public double getPopularityMultiplier() {
        return popularityMultiplier;
    }

    public void setPopularityMultiplier(double popularityMultiplier) {
        this.popularityMultiplier = popularityMultiplier;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<BusStop> getStops() {
        return stops;
    }

    public void setStops(List<BusStop> stops) {
        this.stops = stops;
    }

    public List<Bus> getBuses() {
        return buses;
    }

    public void setBuses(List<Bus> buses) {
        this.buses = buses;
    }
}
