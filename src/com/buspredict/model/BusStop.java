package com.buspredict.model;

// One stop on a route, in order, with a "crowd weight" (busy stops have a higher weight).
public class BusStop {

    private Long id;

    private BusRoute route;

    private String stopName;

    private int stopSequence;

    private double crowdWeight = 1.0;

    private int minutesFromOrigin;

    private String landmark;

    public BusStop() {}

    public BusStop(String stopName, int stopSequence, double crowdWeight, int minutesFromOrigin, String landmark) {
        this.stopName = stopName;
        this.stopSequence = stopSequence;
        this.crowdWeight = crowdWeight;
        this.minutesFromOrigin = minutesFromOrigin;
        this.landmark = landmark;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BusRoute getRoute() {
        return route;
    }

    public void setRoute(BusRoute route) {
        this.route = route;
    }

    public String getStopName() {
        return stopName;
    }

    public void setStopName(String stopName) {
        this.stopName = stopName;
    }

    public int getStopSequence() {
        return stopSequence;
    }

    public void setStopSequence(int stopSequence) {
        this.stopSequence = stopSequence;
    }

    public double getCrowdWeight() {
        return crowdWeight;
    }

    public void setCrowdWeight(double crowdWeight) {
        this.crowdWeight = crowdWeight;
    }

    public int getMinutesFromOrigin() {
        return minutesFromOrigin;
    }

    public void setMinutesFromOrigin(int minutesFromOrigin) {
        this.minutesFromOrigin = minutesFromOrigin;
    }

    public String getLandmark() {
        return landmark;
    }

    public void setLandmark(String landmark) {
        this.landmark = landmark;
    }
}
