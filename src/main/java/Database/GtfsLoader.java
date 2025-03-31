package Database;
import Data.*;

import com.univocity.parsers.csv.CsvParser;
import com.univocity.parsers.csv.CsvParserSettings;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The GtfsLoader class is responsible for loading GTFS (General Transit Feed Specification) data from a specified folder.
 * It reads various GTFS files, extracts relevant data, and populates a Database object with the loaded data.
 */
public class GtfsLoader {
    String path;
    Database db;

    public GtfsLoader(String path) {
        this.path = path;
    }

    /**
     * Loads the GTFS data from the specified folder into a Database object.
     *
     * @return A Database object containing the loaded GTFS data.
     */
    public Database loadGtfsFolder() {
        db = new Database();
        List<String> agencyFeatures = List.of("agency_id", "agency_name");
        List<String> routeFeatures = List.of("route_id", "agency_id", "route_short_name", "route_long_name", "route_type");
        List<String> tripFeatures = List.of("route_id", "service_id", "trip_id", "trip_headsign", "trip_short_name", "direction_id");
        List<String> stopFeatures = List.of("stop_id", "stop_code", "stop_name", "stop_lat", "stop_lon", "zone_id");
        List<String> stopTimeFeatures = List.of("trip_id", "arrival_time", "departure_time", "stop_id", "stop_sequence");
        List<String> calendarFeatures = List.of("service_id", "monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday", "start_date", "end_date");
        List<String> calendarDateFeatures = List.of("service_id", "date", "exception_type");

        try {
            List<Map<String, String>> agencies = readFile("agency.txt", agencyFeatures);
            List<Agency> agencyList = loadAgencies(agencies);
            db.setAgencies(agencyList);
            System.out.println("Agencies loaded: " + agencyList.size());

            List<Map<String, String>> routes = readFile("routes.txt", routeFeatures);
            List<Route> routeList = loadRoutes(routes);
            db.setRoutes(routeList);
            System.out.println("Routes loaded: " + routeList.size());

            List<Map<String, String>> trips = readFile("trips.txt", tripFeatures);
            List<Trip> tripList = loadTrips(trips);
            db.setTrips(tripList);
            System.out.println("Trips loaded: " + tripList.size());

            List<Map<String, String>> calendars = readFile("calendar.txt", calendarFeatures);
            List<Calendar> calendarList = loadCalendars(calendars);
            db.setCalendars(calendarList);
            System.out.println("Calendars loaded: " + calendarList.size());

            List<Map<String, String>> calendarDates = readFile("calendar_dates.txt", calendarDateFeatures);
            List<CalendarDate> calendarDateList = loadCalendarDates(calendarDates);
            db.setCalendarDates(calendarDateList);
            System.out.println("Calendar dates loaded: " + calendarDateList.size());

            List<Map<String, String>> stopTimes = readFile("stop_times.txt", stopTimeFeatures);
            List<StopTime> stopTimeList = loadStopTimes(stopTimes);
            db.setStopTimes(stopTimeList);
            System.out.println("Stop times loaded: " + stopTimeList.size());

            List<Map<String, String>> stops = readFile("stops.txt", stopFeatures);
            List<Stop> stopList = loadStops(stops);
            db.setStops(stopList);
            System.out.println("Stops loaded: " + stopList.size());
            
            return db;  
        } catch (Exception e) {
            System.err.println("Error loading GTFS data: " + e.getMessage());
            return null;
        }
    }

    /**
     * Loads the route data from the CSV file into a list of Route objects.
     *
     * @param data The list of maps containing the route data.
     * @return A list of Route objects.
     */
    private List<Route> loadRoutes(List<Map<String, String>> data) {
        List<Route> routes = new ArrayList<>();
        for (Map<String, String> row : data) {
            Route route = new Route();
            route.setRouteId(row.get("route_id"));
            route.setAgencyId(row.get("agency_id"));
            route.setRouteShortName(row.get("route_short_name"));
            route.setRouteLongName(row.get("route_long_name"));
            route.setRouteType(Integer.parseInt(row.get("route_type")));
            routes.add(route);
        }
        return routes;
    }

    /**
     * Loads the trip data from the CSV file into a list of Trip objects.
     *
     * @param data The list of maps containing the trip data.
     * @return A list of Trip objects.
     */
    private List<Trip> loadTrips(List<Map<String, String>> data) {
        List<Trip> trips = new ArrayList<>();
        for (Map<String, String> row : data) {
            Trip trip = new Trip();
            trip.setRouteId(row.get("route_id"));
            trip.setServiceId(row.get("service_id"));
            trip.setTripId(row.get("trip_id"));
            trip.setTripHeadsign(row.get("trip_headsign"));
            trip.setTripShortName(row.get("trip_short_name"));
            trip.setDirectionId(Integer.parseInt(row.get("direction_id")));
            trips.add(trip);
        }
        return trips;
    }

    /**
     * Loads the stop time data from the CSV file into a list of StopTime objects.
     *
     * @param data The list of maps containing the stop time data.
     * @return A list of StopTime objects.
     */
    private List<StopTime> loadStopTimes(List<Map<String, String>> data) {
        List<StopTime> stopTimes = new ArrayList<>();
        for (Map<String, String> row : data) {
            StopTime stopTime = new StopTime();
            stopTime.setTripId(row.get("trip_id"));
            stopTime.setArrivalTime(row.get("arrival_time"));
            stopTime.setDepartureTime(row.get("departure_time"));
            stopTime.setStopId(row.get("stop_id"));
            stopTime.setStopSequence(Integer.parseInt(row.get("stop_sequence")));
            stopTimes.add(stopTime);
        }
        return stopTimes;
    }
    /**
     * Loads the calendar data from the CSV file into a list of Calendar objects.
     *
     * @param data The list of maps containing the calendar data.
     * @return A list of Calendar objects.
     */
    private List<Calendar> loadCalendars(List<Map<String, String>> data) {
        List<Calendar> calendars = new ArrayList<>();
        for (Map<String, String> row : data) {
            Calendar calendar = new Calendar();
            calendar.setServiceId(row.get("service_id"));
            calendar.setMonday(Integer.parseInt(row.get("monday")));
            calendar.setTuesday(Integer.parseInt(row.get("tuesday")));
            calendar.setWednesday(Integer.parseInt(row.get("wednesday")));
            calendar.setThursday(Integer.parseInt(row.get("thursday")));
            calendar.setFriday(Integer.parseInt(row.get("friday")));
            calendar.setSaturday(Integer.parseInt(row.get("saturday")));
            calendar.setSunday(Integer.parseInt(row.get("sunday")));
            calendar.setStartDate(row.get("start_date"));
            calendar.setEndDate(row.get("end_date"));
            calendars.add(calendar);
        }
        return calendars;
    }

    /**
     * Loads the calendar date data from the CSV file into a list of CalendarDate objects.
     *
     * @param data The list of maps containing the calendar date data.
     * @return A list of CalendarDate objects.
     */
    private List<CalendarDate> loadCalendarDates(List<Map<String, String>> data) {
        List<CalendarDate> calendarDates = new ArrayList<>();
        for (Map<String, String> row : data) {
            CalendarDate calendarDate = new CalendarDate();
            calendarDate.setServiceId(row.get("service_id"));
            calendarDate.setDate(row.get("date"));
            calendarDate.setExceptionType(Integer.parseInt(row.get("exception_type")));
            calendarDates.add(calendarDate);
        }
        return calendarDates;
    }


    /**
     * Loads the agency data from the CSV file into a list of Agency objects.
     *
     * @param data The list of maps containing the agency data.
     * @return A list of Agency objects.
     */
    private List<Agency> loadAgencies(List<Map<String, String>> data) {
        List<Agency> agencies = new ArrayList<>();
        for (Map<String, String> row : data) {
            Agency agency = new Agency();
            agency.setAgencyId(row.get("agency_id"));
            agency.setAgencyName(row.get("agency_name"));
            agencies.add(agency);
        }
        return agencies;
    }

    /**
     * Loads the stop data from the CSV file into a list of Stop objects.
     *
     * @param data The list of maps containing the stop data.
     * @return A list of Stop objects.
     */
    private List<Stop> loadStops(List<Map<String, String>> data) {
        List<Stop> stops = new ArrayList<>();
        for (Map<String, String> row : data) {
            Stop stop = new Stop();
            stop.setStopId((row.get("stop_id")));
            stop.setStopCode(row.get("stop_code"));
            stop.setStopName(row.get("stop_name"));
            stop.setStopDesc(row.get("stop_desc"));
            stop.setStopLat(Double.parseDouble(row.get("stop_lat")));
            stop.setStopLon(Double.parseDouble(row.get("stop_lon")));
            stop.setZoneId(row.get("zone_id"));
            stops.add(stop);
        }
        return stops;
    }

    /**
     * Reads a CSV file and filters the data based on the specified features.
     *
     * @param fileName The name of the CSV file to read.
     * @param features The list of features to extract from the CSV file.
     * @return A list of maps, where each map represents a row with only the requested features.
     */
    private List<Map<String, String>> readFile(String fileName, List<String> features) throws FileNotFoundException {
        List<Map<String, String>> filteredData = new ArrayList<>();

        CsvParserSettings settings = new CsvParserSettings();
        settings.setHeaderExtractionEnabled(true);
        CsvParser parser = new CsvParser(settings);

        File file = new File(path + "/" + fileName);

        List<String[]> rows = parser.parseAll(file);

        String[] headers = parser.getContext().headers();
        Map<String, Integer> featureIndexMap = new HashMap<>();
        for (int i = 0; i < headers.length; i++) {
            if (features.contains(headers[i])) {
                featureIndexMap.put(headers[i], i);
            }
        }

        for (String[] row : rows) {
            Map<String, String> rowData = new HashMap<>();
            for (String feature : features) {
                if (featureIndexMap.containsKey(feature)) {
                    int index = featureIndexMap.get(feature);
                    rowData.put(feature, row[index]);
                }
            }
            filteredData.add(rowData);
        }
        return filteredData;
    }
        
}
