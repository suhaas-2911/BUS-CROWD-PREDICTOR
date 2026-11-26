package com.buspredict.data;

import com.buspredict.model.*;

import java.time.DayOfWeek;
import java.time.LocalDateTime;

/**
 * Loads Andhra Pradesh demo routes, stops, buses, history and sensor readings.
 */
public class SeedData {

    public static void load(DataStore db) {
        db.saveUser(new User("admin", "admin123", "Chief Transit Dispatcher", "admin@buscrowd.local", "ADMIN"));
        db.saveUser(new User("commuter", "user123", "Local Commuter", "commuter@buscrowd.local", "COMMUTER"));

        // ----- Route 42: Vijayawada PNBS to Gannavaram Airport -----
        BusRoute r42 = addRoute(db, "42", "Vijayawada Airport Link",
                "Pandit Nehru Bus Station (PNBS)", "Vijayawada International Airport, Gannavaram",
                22.0, 50, 1.35,
                "Connects Vijayawada city bus terminal with Gannavaram Airport via Benz Circle and Ramavarappadu.");
        addStop(r42, "Pandit Nehru Bus Station (PNBS)", 1, 1.25, 0, "PNBS main bus terminal, Vijayawada");
        addStop(r42, "Benz Circle", 2, 1.45, 12, "Benz Circle junction, Vijayawada");
        addStop(r42, "Ramavarappadu Ring", 3, 1.20, 25, "Ramavarappadu Ring Road junction");
        addStop(r42, "Enikepadu", 4, 1.05, 37, "Enikepadu main road bus stop");
        addStop(r42, "Vijayawada International Airport", 5, 0.90, 50, "Airport passenger terminal, Gannavaram");
        addBus(db, "AP-16-4201", "APSRTC Metro Express", r42, 48, 32, "Ravi Kumar");
        addBus(db, "AP-16-4202", "APSRTC Super Luxury", r42, 52, 28, "Suresh Babu");
        addBus(db, "AP-16-4203", "APSRTC Express", r42, 45, 30, "Prasad Rao");

        // ----- Route 108: Guntur to AIIMS Mangalagiri -----
        BusRoute r108 = addRoute(db, "108", "Guntur - Mangalagiri Medical Route",
                "Guntur RTC Bus Station", "AIIMS Mangalagiri",
                25.0, 55, 1.25,
                "Connects Guntur with the Mangalagiri medical and education corridor through Namburu and Kaza.");
        addStop(r108, "Guntur RTC Bus Station", 1, 1.15, 0, "Guntur APSRTC bus station");
        addStop(r108, "Namburu", 2, 1.20, 14, "Namburu village main road");
        addStop(r108, "Kaza Toll Plaza", 3, 1.30, 27, "Kaza highway junction");
        addStop(r108, "Mangalagiri", 4, 1.40, 42, "Mangalagiri town bus stop");
        addStop(r108, "AIIMS Mangalagiri", 5, 0.95, 55, "AIIMS main entrance");
        addBus(db, "AP-07-1081", "APSRTC Metro Express", r108, 44, 28, "Venkatesh");
        addBus(db, "AP-07-1082", "APSRTC Express", r108, 48, 32, "Nagaraju");

        // ----- Route 14: Tenali to Mangalagiri -----
        BusRoute r14 = addRoute(db, "14", "Tenali - Mangalagiri Connector",
                "Tenali RTC Bus Station", "Mangalagiri Bus Stand",
                27.0, 60, 1.10,
                "Links Tenali and Mangalagiri through Angalakuduru and Vaddeswaram.");
        addStop(r14, "Tenali RTC Bus Station", 1, 0.95, 0, "Tenali APSRTC bus station");
        addStop(r14, "Tenali Railway Station", 2, 1.05, 12, "Tenali railway station entrance");
        addStop(r14, "Angalakuduru", 3, 1.10, 25, "Angalakuduru main road");
        addStop(r14, "Vaddeswaram", 4, 1.20, 43, "Vaddeswaram junction");
        addStop(r14, "Mangalagiri Bus Stand", 5, 1.25, 60, "Mangalagiri APSRTC bus stand");
        addBus(db, "AP-07-1401", "APSRTC Pallevelugu", r14, 50, 35, "Ramesh");
        addBus(db, "AP-07-1402", "APSRTC Express", r14, 48, 32, "Mohan Rao");

        // ----- Route 88: Vijayawada Railway Station to Poranki -----
        BusRoute r88 = addRoute(db, "88", "Vijayawada - Poranki City Route",
                "Vijayawada Railway Station", "Poranki",
                13.0, 40, 1.30,
                "Connects Vijayawada railway station with Governorpet, Benz Circle, Tadigadapa and Poranki.");
        addStop(r88, "Vijayawada Railway Station", 1, 1.35, 0, "Vijayawada railway station main entrance");
        addStop(r88, "Governorpet", 2, 1.25, 10, "Governorpet main road");
        addStop(r88, "Benz Circle", 3, 1.30, 20, "Benz Circle junction");
        addStop(r88, "Tadigadapa", 4, 1.10, 30, "Tadigadapa main road");
        addStop(r88, "Poranki", 5, 1.20, 40, "Poranki bus stop");
        addBus(db, "AP-16-8801", "APSRTC Metro Express", r88, 58, 42, "Kiran");
        addBus(db, "AP-16-8802", "APSRTC City Express", r88, 46, 30, "Anil Kumar");

        // ----- Route 22: Guntur RTC to Gorantla -----
        BusRoute r22 = addRoute(db, "22", "Guntur City Connector",
                "Guntur RTC Bus Station", "Gorantla",
                10.0, 30, 0.95,
                "Connects Guntur RTC with Brodipet, Arundelpet, Guntur Medical College and Gorantla.");
        addStop(r22, "Guntur RTC Bus Station", 1, 0.80, 0, "Guntur APSRTC bus station");
        addStop(r22, "Brodipet", 2, 1.25, 8, "Brodipet main road");
        addStop(r22, "Arundelpet", 3, 1.10, 16, "Arundelpet commercial area");
        addStop(r22, "Guntur Medical College", 4, 1.20, 23, "Guntur Medical College entrance");
        addStop(r22, "Gorantla", 5, 0.90, 30, "Gorantla main bus stop");
        addBus(db, "AP-07-2201", "APSRTC City Express", r22, 45, 30, "Chaitanya");

        for (BusRoute r : db.allRoutes()) {
            addHistory(db, r);
        }
        addStartingSensorReadings(db);

        System.out.println(">>> Andhra Pradesh demo data loaded. Routes: " + db.routeCount()
                + ", Buses: " + db.busCount());
    }

    private static BusRoute addRoute(DataStore db, String number, String name, String from, String to,
                                     double km, int minutes, double popularity, String description) {
        return db.saveRoute(new BusRoute(number, name, from, to, km, minutes, popularity, description));
    }

    private static void addStop(BusRoute route, String name, int sequence, double weight, int minutes, String landmark) {
        route.addStop(new BusStop(name, sequence, weight, minutes, landmark));
    }

    private static void addBus(DataStore db, String number, String model, BusRoute route,
                               int seats, int standing, String driver) {
        db.saveBus(new Bus(number, model, route, seats, standing, true, true, "IN_SERVICE", driver));
    }

    /** Average occupancy for every hour of every weekday, scaled by route popularity. */
    private static void addHistory(DataStore db, BusRoute route) {
        for (DayOfWeek day : DayOfWeek.values()) {
            boolean weekend = (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY);
            for (int h = 0; h < 24; h++) {
                int base;
                if (weekend) {
                    if (h < 7) base = 12;
                    else if (h <= 11) base = 32;
                    else if (h <= 17) base = 58;
                    else if (h <= 21) base = 65;
                    else base = 25;
                } else {
                    if (h < 6) base = 15;
                    else if (h >= 7 && h <= 9) base = 88;
                    else if (h >= 11 && h <= 14) base = 52;
                    else if (h >= 17 && h <= 19) base = 92;
                    else if (h >= 20 && h <= 22) base = 40;
                    else base = 18;
                }
                double occupancy = Math.min(100.0, Math.max(5.0, base * route.getPopularityMultiplier()));
                int avgPassengers = (int) Math.round((occupancy / 100.0) * 48);
                CrowdLevel level = CrowdLevel.fromOccupancy(occupancy);
                db.saveHistory(new HistoricalCrowdData(route, day, h, false, "CLEAR",
                        avgPassengers, occupancy, level, 45));
            }
        }
    }

    /** One sensor reading per bus. Odd bus ids are live sensors; even ids are simulated. */
    private static void addStartingSensorReadings(DataStore db) {
        for (Bus bus : db.allBuses()) {
            boolean live = bus.getId() % 2 == 1;
            PassengerTelemetry.TelemetrySource source = live
                    ? PassengerTelemetry.TelemetrySource.LIVE_IOT_SENSOR
                    : PassengerTelemetry.TelemetrySource.SIMULATED_DEMO_FEED;

            int hour = LocalDateTime.now().getHour();
            boolean rushHour = (hour >= 7 && hour <= 9) || (hour >= 17 && hour <= 19);
            int load = (int) (bus.getSeatingCapacity() * (rushHour ? 0.82 : 0.45));
            double occupancy = Math.round(((double) load / bus.getSeatingCapacity()) * 100.0);

            db.saveTelemetry(new PassengerTelemetry(bus,
                    LocalDateTime.now().minusMinutes((long) (Math.random() * 20)),
                    load, occupancy, CrowdLevel.fromOccupancy(occupancy), source,
                    bus.getRoute().getOrigin()));
        }
    }
}
