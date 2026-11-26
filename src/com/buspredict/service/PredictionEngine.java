package com.buspredict.service;

import com.buspredict.data.DataStore;
import com.buspredict.dto.PredictionRequest;
import com.buspredict.dto.PredictionResult;
import com.buspredict.model.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The heart of the project: estimates how many passengers will be on a bus.
 *
 * Idea: start from the historical average for that route / weekday / hour,
 * then multiply it by a few factors:
 *   1. time of day      (rush hours are busier)       - computeTimeFactor()
 *   2. day of week      (Friday busy, Sunday quiet)   - computeDayFactor()
 *   3. route popularity (stored on every route)
 *   4. weather          (rain pushes people into buses) - computeWeatherFactor()
 *   5. boarding stop    (some stops are busier)
 * If a recent sensor reading exists, it is blended in (35% sensor, 65% model).
 */
public class PredictionEngine {

    private final DataStore db;

    public PredictionEngine(DataStore db) {
        this.db = db;
    }

    public PredictionResult predict(BusRoute route, PredictionRequest request, Bus bus) {
        LocalDate date = request.getTravelDate() != null ? request.getTravelDate() : LocalDate.now();
        LocalTime time = request.getTravelTime() != null ? request.getTravelTime() : LocalTime.now();
        DayOfWeek day = date.getDayOfWeek();
        int hour = time.getHour();
        double hourWithMinutes = hour + (time.getMinute() / 60.0);

        List<String> reasons = new ArrayList<String>();
        Map<String, Object> breakdown = new LinkedHashMap<String, Object>();

        // Step 1: bus capacity
        int seats = bus != null ? bus.getSeatingCapacity() : 48;
        int standing = bus != null ? bus.getStandingCapacity() : 30;
        int totalCapacity = seats + standing;

        // Step 2: time of day factor
        double timeFactor = computeTimeFactor(hourWithMinutes, day, request.isHoliday());
        breakdown.put("temporalFactor", Math.round(timeFactor * 100.0) / 100.0);
        if (timeFactor > 1.3) {
            reasons.add("Peak Commute Hours: Heavy commuter surge detected (+ " + Math.round((timeFactor - 1.0) * 100) + "%)");
        } else if (timeFactor < 0.6) {
            reasons.add("Off-Peak Window: Low passenger travel density (- " + Math.round((1.0 - timeFactor) * 100) + "%)");
        } else {
            reasons.add("Moderate Flow: Standard daytime transit cadence");
        }

        // Step 3: day of week factor
        double dayFactor = computeDayFactor(day, request.isHoliday());
        breakdown.put("dayFactor", Math.round(dayFactor * 100.0) / 100.0);
        if (request.isHoliday()) {
            reasons.add("Public Holiday Schedule: Commuter traffic replaced by leisure flow (-28%)");
        } else if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
            reasons.add("Weekend Pattern: Reduced morning rush, steady afternoon traffic");
        } else if (day == DayOfWeek.FRIDAY && hourWithMinutes >= 16.0) {
            reasons.add("Friday Evening Rush: Earlier and prolonged suburban departures (+12%)");
        }

        // Step 4: route popularity
        double popularity = route.getPopularityMultiplier() > 0 ? route.getPopularityMultiplier() : 1.0;
        breakdown.put("routePopularityIndex", popularity);
        if (popularity > 1.15) {
            reasons.add("High-Density Transit Corridor: Route " + route.getRouteNumber()
                    + " serves major hubs (" + popularity + "x baseline)");
        }

        // Step 5: weather
        double weatherFactor = computeWeatherFactor(request.getWeatherCondition());
        breakdown.put("weatherMultiplier", weatherFactor);
        if (weatherFactor > 1.0) {
            reasons.add("Inclement Weather (" + request.getWeatherCondition()
                    + "): Shift from cycling/walking to bus transit (+ " + Math.round((weatherFactor - 1.0) * 100) + "%)");
        }

        // Step 6: historical average for this route, weekday and hour
        HistoricalCrowdData past = db.findHistory(route, day, hour);
        double historicalOccupancy = 0.50; // default 50% when we have no history
        if (past != null) {
            historicalOccupancy = past.getAverageOccupancyPercentage() / 100.0;
            breakdown.put("historicalAverageOccupancy", Math.round(historicalOccupancy * 100.0) + "%");
            reasons.add("Historical Baseline: " + Math.round(historicalOccupancy * 100)
                    + "% average occupancy across " + past.getSampleCount() + " logged trips");
        } else {
            breakdown.put("historicalAverageOccupancy", "Synthetic Calibration");
        }

        // Step 7: combine everything into one passenger estimate
        double estimate = seats * historicalOccupancy * timeFactor * dayFactor
                * (popularity / 1.1) * weatherFactor;

        // Step 8: blend in the latest sensor reading (if it is less than 75 minutes old)
        PassengerTelemetry sensor = null;
        if (bus != null) {
            sensor = db.latestTelemetryForBus(bus);
        }
        if (sensor == null) {
            List<PassengerTelemetry> onRoute = db.recentTelemetryForRoute(route.getId());
            if (!onRoute.isEmpty()) sensor = onRoute.get(0);
        }
        boolean liveSensorUsed = false;
        if (sensor != null && sensor.getTimestamp().isAfter(LocalDateTime.now().minusMinutes(75))) {
            liveSensorUsed = sensor.isLiveSensor();
            double alpha = 0.35; // weight given to the sensor
            estimate = alpha * sensor.getPassengerCount() + (1.0 - alpha) * estimate;
            String label = sensor.isLiveSensor() ? "LIVE APC SENSOR TELEMETRY" : "SIMULATED TELEMETRY FEED";
            breakdown.put("recentSensorObservation", sensor.getPassengerCount() + " pax (" + label + ")");
            reasons.add("Sensor Feedback (" + label + "): On-board count (" + sensor.getPassengerCount()
                    + " pax) blended via exponential smoothing");
        }

        // Step 9: boarding stop weight (only if the user picked a stop)
        String origin = request.getOrigin();
        if (origin != null && origin.trim().length() > 0 && route.getStops() != null) {
            double stopFactor = 1.0;
            for (BusStop stop : route.getStops()) {
                if (stop.getStopName().equalsIgnoreCase(origin)) {
                    stopFactor = stop.getCrowdWeight();
                    break;
                }
            }
            estimate = estimate * stopFactor;
            if (stopFactor != 1.0) {
                reasons.add("Boarding Stop Weight: " + origin + " local demand factor (" + stopFactor + "x)");
            }
        }

        // Step 10: keep the answer between 3 passengers and the bus capacity
        int passengers = (int) Math.round(Math.min(totalCapacity, Math.max(3, estimate)));
        double occupancy = Math.round(((double) passengers / seats) * 100.0);
        int freeSeats = Math.max(0, seats - passengers);
        int freeStanding = Math.max(0, totalCapacity - passengers);
        CrowdLevel level = CrowdLevel.fromOccupancy(occupancy);

        // how sure are we? more data = more confidence
        double confidence = 0.88;
        if (past != null) confidence += 0.05;
        if (sensor != null && sensor.isLiveSensor()) confidence += 0.05;
        confidence = Math.min(0.98, confidence);

        // Step 11: build the result object that the web page shows
        PredictionResult result = new PredictionResult();
        result.setRouteId(route.getId());
        result.setRouteNumber(route.getRouteNumber());
        result.setRouteName(route.getRouteName());
        result.setOrigin(route.getOrigin());
        result.setDestination(route.getDestination());
        result.setBusNumber(bus != null ? bus.getBusNumber() : "Fleet #" + route.getRouteNumber() + "-01");
        result.setBusModel(bus != null ? bus.getModel() : "Urban Standard 12M");
        result.setTargetDateTime(LocalDateTime.of(date, time));
        result.setPredictedPassengers(passengers);
        result.setSeatingCapacity(seats);
        result.setStandingCapacity(standing);
        result.setTotalCapacity(totalCapacity);
        result.setOccupancyPercentage(occupancy);
        result.setAvailableSeats(freeSeats);
        result.setAvailableStanding(freeStanding);
        result.setCrowdLevel(level);
        result.setConfidenceScore(confidence);
        result.setLiveTelemetryAvailable(liveSensorUsed);
        result.setLatestLiveTelemetry(sensor);
        result.setHourlyTrend(buildHourlyTrend(route, day, seats));
        result.setStopProgression(buildStopProgression(route, passengers, seats));
        result.setContributingFactors(reasons);
        result.setAlgorithmBreakdown(breakdown);
        return result;
    }

    /**
     * How busy is this hour compared to normal? Uses bell curves (Gaussians):
     * one peak around 8:15 am, one around 5:45 pm and a small one at lunch.
     */
    private double computeTimeFactor(double hour, DayOfWeek day, boolean holiday) {
        if (holiday || day == DayOfWeek.SUNDAY) {
            return 0.45 + 0.45 * Math.exp(-Math.pow(hour - 14.0, 2) / 18.0);
        }
        if (day == DayOfWeek.SATURDAY) {
            return 0.40 + 0.55 * Math.exp(-Math.pow(hour - 14.5, 2) / 14.0)
                    + 0.45 * Math.exp(-Math.pow(hour - 19.5, 2) / 10.0);
        }
        double morningRush = 0.95 * Math.exp(-Math.pow(hour - 8.25, 2) / (2.0 * 1.15 * 1.15));
        double eveningRush = 1.05 * Math.exp(-Math.pow(hour - 17.75, 2) / (2.0 * 1.30 * 1.30));
        double midday = 0.40 * Math.exp(-Math.pow(hour - 12.5, 2) / (2.0 * 1.8 * 1.8));
        double baseline = (hour >= 23.0 || hour < 5.5) ? 0.20 : 0.45;
        return baseline + morningRush + eveningRush + midday;
    }

    private double computeDayFactor(DayOfWeek day, boolean holiday) {
        if (holiday) return 0.72;
        switch (day) {
            case MONDAY:    return 0.98;
            case TUESDAY:
            case WEDNESDAY: return 1.02;
            case THURSDAY:  return 1.05;
            case FRIDAY:    return 1.10;
            case SATURDAY:  return 0.82;
            default:        return 0.68; // Sunday
        }
    }

    private double computeWeatherFactor(String weather) {
        if (weather == null) return 1.0;
        String w = weather.toUpperCase();
        if (w.equals("RAIN"))  return 1.18;
        if (w.equals("STORM")) return 1.25;
        if (w.equals("SNOW"))  return 1.22;
        return 1.0;
    }

    /** Expected occupancy for every hour from 05:00 to 23:00 (the line chart). */
    private List<PredictionResult.HourlyPoint> buildHourlyTrend(BusRoute route, DayOfWeek day, int seats) {
        List<PredictionResult.HourlyPoint> points = new ArrayList<PredictionResult.HourlyPoint>();
        for (int h = 5; h <= 23; h++) {
            double factor = computeTimeFactor(h + 0.5, day, false);
            double passengers = (seats * 0.48) * factor * route.getPopularityMultiplier();
            int occupancy = (int) Math.min(100, Math.round((passengers / seats) * 100.0));
            String label = String.format("%02d:00", h);
            points.add(new PredictionResult.HourlyPoint(h, label, occupancy,
                    CrowdLevel.fromOccupancy(occupancy).getLabel()));
        }
        return points;
    }

    /** Passengers on board at every stop: low at the ends, highest in the middle. */
    private List<PredictionResult.StopCrowdPoint> buildStopProgression(BusRoute route, int passengers, int seats) {
        List<PredictionResult.StopCrowdPoint> list = new ArrayList<PredictionResult.StopCrowdPoint>();
        List<BusStop> stops = route.getStops();
        if (stops == null || stops.isEmpty()) return list;

        for (int i = 0; i < stops.size(); i++) {
            BusStop stop = stops.get(i);
            double position = (double) (i + 1) / stops.size();
            double curve = Math.sin(position * Math.PI); // goes 0 -> 1 -> 0
            double load = passengers * (0.60 + 0.65 * curve) * stop.getCrowdWeight();
            int pax = (int) Math.min(seats + 25, Math.max(5, Math.round(load)));
            int occupancy = (int) Math.min(100, Math.round(((double) pax / seats) * 100.0));
            list.add(new PredictionResult.StopCrowdPoint(stop.getStopName(), stop.getStopSequence(),
                    pax, occupancy, CrowdLevel.fromOccupancy(occupancy).getLabel()));
        }
        return list;
    }
}
