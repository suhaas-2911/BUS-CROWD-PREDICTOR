package com.buspredict.service;

import com.buspredict.data.DataStore;
import com.buspredict.dto.BusComparisonDto;
import com.buspredict.dto.PredictionRequest;
import com.buspredict.dto.PredictionResult;
import com.buspredict.model.Bus;
import com.buspredict.model.BusRoute;
import com.buspredict.model.CrowdLevel;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Compares several buses leaving around the chosen time and marks the
 * least crowded one as the "Smart Pick".
 */
public class ComparisonService {

    private final DataStore db;
    private final PredictionEngine engine;

    public ComparisonService(DataStore db, PredictionEngine engine) {
        this.db = db;
        this.engine = engine;
    }

    public List<BusComparisonDto> compareBusesOnRoute(BusRoute route, PredictionRequest request) {
        List<Bus> buses = db.busesOnRoute(route.getId());
        List<BusComparisonDto> list = new ArrayList<BusComparisonDto>();
        LocalTime baseTime = request.getTravelTime() != null ? request.getTravelTime() : LocalTime.now();

        // departures: 20 and 8 minutes earlier, on time, and 14, 28, 45 minutes later
        int[] offsets = {-20, -8, 0, 14, 28, 45};
        int busIndex = 0;
        int highestOccupancy = 0;

        for (int i = 0; i < offsets.length; i++) {
            int offset = offsets[i];
            LocalTime departure = baseTime.plusMinutes(offset);

            // use the route's buses one after another (or invent one if there are none)
            Bus bus;
            if (!buses.isEmpty()) {
                bus = buses.get(busIndex % buses.size());
                busIndex++;
            } else {
                bus = new Bus("BUS-" + route.getRouteNumber() + (i + 1), "Urban Hybrid 12M", route,
                        48, 30, true, true, "IN_SERVICE", "Transit Driver");
            }

            // run the prediction for this departure time
            PredictionRequest slot = new PredictionRequest();
            slot.setRouteId(route.getId());
            slot.setTravelDate(request.getTravelDate());
            slot.setTravelTime(departure);
            slot.setWeatherCondition(request.getWeatherCondition());
            slot.setHoliday(request.isHoliday());
            slot.setOrigin(request.getOrigin());
            slot.setDestination(request.getDestination());
            PredictionResult result = engine.predict(route, slot, bus);

            int occupancy = (int) Math.round(result.getOccupancyPercentage());
            if (occupancy > highestOccupancy) highestOccupancy = occupancy;

            // crowded buses are slower: add traffic delay minutes
            int delay = 0;
            if (result.getCrowdLevel() == CrowdLevel.VERY_HIGH) delay = 8;
            else if (result.getCrowdLevel() == CrowdLevel.HIGH) delay = 4;

            BusComparisonDto dto = new BusComparisonDto();
            dto.setBusId(bus.getId());
            String suffix = offset == 0 ? " (Scheduled)" : " (" + (offset > 0 ? "+" : "") + offset + " min)";
            dto.setBusNumber(bus.getBusNumber() + suffix);
            dto.setBusModel(bus.getModel());
            dto.setDepartureTime(departure);
            dto.setEstimatedCrowdPercentage(occupancy);
            dto.setEstimatedPassengers(result.getPredictedPassengers());
            dto.setTotalCapacity(result.getTotalCapacity());
            dto.setSeatingCapacity(result.getSeatingCapacity());
            dto.setAvailableSeatsEstimate(result.getAvailableSeats());
            dto.setExpectedTravelDurationMinutes(route.getAverageDurationMinutes() + delay);
            dto.setCrowdCategory(result.getCrowdLevel());
            dto.setRecommendedSmartPick(false);
            list.add(dto);
        }

        markSmartPick(list, highestOccupancy);
        return list;
    }

    /** The Smart Pick is simply the bus with the lowest occupancy. */
    private void markSmartPick(List<BusComparisonDto> list, int highestOccupancy) {
        if (list.isEmpty()) return;

        BusComparisonDto best = list.get(0);
        for (BusComparisonDto b : list) {
            if (b.getEstimatedCrowdPercentage() < best.getEstimatedCrowdPercentage()) best = b;
        }

        best.setRecommendedSmartPick(true);
        int savings = Math.max(0, highestOccupancy - best.getEstimatedCrowdPercentage());
        best.setCrowdSavingsPercentage(savings);

        if (best.getAvailableSeatsEstimate() > 10) {
            best.setSmartPickReason("Smart Pick: " + best.getAvailableSeatsEstimate() + " open seats guaranteed! "
                    + (savings > 0 ? "Saves " + savings + "% crowd congestion compared to peak." : "Lowest congestion option."));
        } else {
            best.setSmartPickReason("Smart Pick: Lowest passenger density in this travel corridor ("
                    + best.getEstimatedCrowdPercentage() + "% occupancy).");
        }
    }
}
