package Database;

import java.sql.*;
import java.util.*;

import DataStructures.Coordinate;
import DataStructures.DijkstraEdge;
import DataStructures.Stop;
import Helper.Calculator.WalkingCalculator;

public class DijkstraLoader {
    public Map<Integer, List<DijkstraEdge>> DKSloader(Coordinate firstCoord, int startTime, int timeLimit) {
        // Map to hold the edges. key= source stop id
        Map<Integer, List<DijkstraEdge>> scheduleMap = new HashMap<>();
        WalkingCalculator calculator = new WalkingCalculator();
        String queryCoordinates = "SELECT stop_id, stop_lat, stop_lon FROM stops";
        int firstStopId = 0;
        try (Connection connection = GtfsLoader.getConnection();
                Statement stmt = connection.createStatement();) {
            ResultSet rs = stmt.executeQuery(queryCoordinates);

            int i = 1;
            scheduleMap.put(firstStopId, new ArrayList<>());

            while (rs.next()) {
                int stopId = rs.getInt("stop_id");
                double lat = rs.getDouble("stop_lat");
                double lon = rs.getDouble("stop_lon");
                Coordinate coordinate = new Coordinate(lat, lon);
                int travelTime = (int) Math.round((calculator.calculateTime(firstCoord, coordinate)));
                if (stopId == 1040117){
                    System.out.println("lat = " + lat + " lon = " + lon);
                    System.out.println(calculator.calculateTime(firstCoord, coordinate));
                }
                int arrivalTime = startTime + travelTime;

                DijkstraEdge edge = new DijkstraEdge(firstStopId, stopId, travelTime, 0, 1);
                scheduleMap.get(firstStopId).add(edge);
                i++;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        String queryTransitStops = "SELECT s1.stop_id AS stop1, s1.stop_lat AS lat1, s1.stop_lon AS lon1, " +
                "s2.stop_id AS stop2, s2.stop_lat AS lat2, s2.stop_lon AS lon2 " +
                "FROM stops s1 JOIN stops s2 ON s1.stop_id < s2.stop_id " +
                "WHERE (6371 * ACOS(COS(RADIANS(s1.stop_lat)) * COS(RADIANS(s2.stop_lat)) * COS(RADIANS(s2.stop_lon) - RADIANS(s1.stop_lon)) + SIN(RADIANS(s1.stop_lat)) * SIN(RADIANS(s2.stop_lat)))) < 1;";
        try (Connection connection = GtfsLoader.getConnection();
                Statement stmt = connection.createStatement();) {
            ResultSet rs = stmt.executeQuery(queryTransitStops);

            while (rs.next()) {
                int stopId1 = rs.getInt("stop1");
                int stopId2 = rs.getInt("stop2");
                double lat1 = rs.getDouble("lat1");
                double lon1 = rs.getDouble("lon1");
                double lat2 = rs.getDouble("lat2");
                double lon2 = rs.getDouble("lon2");

                Coordinate coordinate1 = new Coordinate(lat1, lon1);
                Coordinate coordinate2 = new Coordinate(lat2, lon2);
                int travelTime = calculator.calculateTime(coordinate1, coordinate2);
                if (travelTime < timeLimit) {
                    if(travelTime == 0){
                        travelTime=1;
                    }
                    DijkstraEdge edge1 = new DijkstraEdge(stopId1, stopId2, travelTime, 0, 1);
                    if (!scheduleMap.containsKey(stopId1)) {
                        scheduleMap.put((stopId1), new ArrayList<>());
                    }
                    scheduleMap.get(stopId1).add(edge1);

                    DijkstraEdge edge2 = new DijkstraEdge(stopId2, stopId1, travelTime, 0, 1);
                    if (!scheduleMap.containsKey(stopId2)) {
                        scheduleMap.put((stopId2), new ArrayList<>());
                    }
                    scheduleMap.get(stopId2).add(edge2);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        String sql = "SELECT trip_id, arrival_time, departure_time, stop_id, stop_sequence " +
                "FROM stop_times " +
                "ORDER BY trip_id";
        try (Connection connection = GtfsLoader.getConnection();
                Statement stmt = connection.createStatement();) {
            ResultSet rs = stmt.executeQuery(sql);
            String currentTrip = null;
            List<Stop> tripStops = new ArrayList<>();

            while (rs.next()) {
                String tripId = rs.getString("trip_id");
                String arrivalTime = rs.getString("arrival_time");
                String departureTime = rs.getString("departure_time");
                int stopId = rs.getInt("stop_id");
                int stop_sequence = rs.getInt("stop_sequence");
                // when we finish each trip:
                if (currentTrip != null && !tripId.equals(currentTrip)) {
                    createConnections(scheduleMap, tripStops, currentTrip);
                    tripStops.clear();
                }

                currentTrip = tripId;
                tripStops.add(new Stop(stopId, arrivalTime, departureTime, stop_sequence));
            }

            if (!tripStops.isEmpty() && currentTrip != null) {
                createConnections(scheduleMap, tripStops, currentTrip);
            }

            rs.close();
            stmt.close();
            connection.close();

            // TODO: ignore, just debugging scheduleMap
            // for (Map.Entry<Integer, List<DijkstraEdge>> entry : scheduleMap.entrySet()) {
            // System.out.println("Source Stop: " + entry.getKey());
            // for (DijkstraEdge sc : entry.getValue()) {
            // System.out.println(" " + sc);
            // }
            // }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return scheduleMap;
    }

    private void createConnections(Map<Integer, List<DijkstraEdge>> scheduleMap, List<Stop> tripStops, String tripId) {
        for (int i = 0; i < tripStops.size() - 1; i++) {
            Stop sourceStop = tripStops.get(i);
            Stop targetStop = tripStops.get(i + 1);

            // Only creates a connection if the stop_sequence is consecutive(=> one stop is
            // after another)
            if (targetStop.getStop_sequence() == sourceStop.getStop_sequence() + 1) {
                String temptimeDeparture = sourceStop.getDepartureTime();
                String temptimeArrival = targetStop.getArrivalTime();

                int arrivalTime = timeToMinutes(temptimeArrival);
                int departureTime = timeToMinutes(temptimeDeparture);
                DijkstraEdge edge = new DijkstraEdge(
                        sourceStop.getStopId(),
                        targetStop.getStopId(),
                        departureTime,
                        arrivalTime,
                        tripId,
                        sourceStop.getStop_sequence(),
                        targetStop.getStop_sequence());
                if (!scheduleMap.containsKey(sourceStop.getStopId())) {
                    scheduleMap.put((sourceStop.getStopId()), new ArrayList<>());
                }
                scheduleMap.get(sourceStop.getStopId()).add(edge);

            }
        }
    }

    public int timeToMinutes(String time) {
        String[] parts = time.split(":");
        int hours = Integer.parseInt(parts[0]);
        int minutes = Integer.parseInt(parts[1]);
        return hours * 60 + minutes;
    }
}
