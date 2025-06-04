package Benchmarks.RoutingEngineCorrectness;

import Backend.RoutingEngine;
import DataStructures.Coordinate;
import DataStructures.Route;
import Helper.Calculator.WalkingCalculator;
import Helper.Polygon.HelsinkiPolygonMap;
import Helper.Polygon.RandomPolygonGenerator;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.*;
import org.json.JSONArray;
import org.json.JSONObject;

import com.opencsv.exceptions.CsvValidationException;

/**
 * This class connects to a Open Trip Planner server (if you want to run one locally, follow the readme instructions) and makes a lot of routing requests. It also runs our engine and saves both results to a csv file
 */
public class RoutingComparator {
    private RoutingEngine routingEngine = new RoutingEngine();
    private RandomPolygonGenerator randomPolygonGenerator = new RandomPolygonGenerator();
    private WalkingCalculator walkingCalculator = new WalkingCalculator();
    private final String OTP_API_URL = "http://localhost:8080/otp/routers/default/plan";
    private final int MAX_TRIPS = 5000;

    static class TripResult {
        double startLat, startLon, endLat, endLon;
        int myDuration;
        int otpDuration;
        double distance;
        String startTime;

        public TripResult(double startLat, double startLon, double endLat, double endLon, int myDuration, int otpDuration, double distance, String startTime) {
            this.startLat = startLat;
            this.startLon = startLon;
            this.endLat = endLat;
            this.endLon = endLon;
            this.myDuration = myDuration;
            this.otpDuration = otpDuration;
            this.distance = distance;
            this.startTime = startTime;
        }

        public String toCSV() {
            return String.format(Locale.US, "%.6f,%.6f,%.6f,%.6f,%d,%d,%.1f,%s", startLat, startLon, endLat, endLon, myDuration, otpDuration, distance, startTime);
        }
    }

    public static void main(String[] args) {
        RoutingComparator comparator = new RoutingComparator();
        comparator.run();
        System.err.println("Routing comparison completed.");
    }

    public void run() {
        List<TripResult> results = new ArrayList<>();
        try {
            routingEngine.loadDatabase("src/main/resources/hsl.zip");
        } catch (CsvValidationException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        Random random = new Random();
        int successfulTrips = 0;

        for (int i = 0; i < MAX_TRIPS; i++) {
            try {
                Coordinate startCoord = randomPolygonGenerator.generateRandomPointInPolygon(HelsinkiPolygonMap.getPolygon(), random);
                Coordinate endCoord = randomPolygonGenerator.generateRandomPointInPolygon(HelsinkiPolygonMap.getPolygon(), random);
                double distance = walkingCalculator.calculateDistance(startCoord, endCoord);

                int startTimeMin = random.nextInt(900) + 420; // random time between 7 am and 10 pm
                String startTime = intTimeToString(startTimeMin);

                Route route = routingEngine.calculateTripDijkstra(startCoord, endCoord, startTime);
                int optTime = getOTPTripTime(startCoord.getLatitude(), startCoord.getLongitude(), endCoord.getLatitude(), endCoord.getLongitude(), startTimeMin);
                
                if (optTime > 0 && route.getTripTime() > 0) {
                    results.add(new TripResult(startCoord.getLatitude(), startCoord.getLongitude(), endCoord.getLatitude(), endCoord.getLongitude(), route.getTripTime(), optTime, distance, intTimeToString(startTimeMin)));
                    successfulTrips++;
                    System.err.println("Processed trip " + successfulTrips + "/" + MAX_TRIPS);
                }
            } catch (Exception e) {
                System.err.println("Error processing trip: " + e.getMessage());
            }
        }

        if (!results.isEmpty()) {
            writeResultsToCSV(results, "routing_comparison" + MAX_TRIPS + ".csv");
            System.err.println("Total number of trips compared: " + results.size());;
        } else {
            System.err.println("No successful trips to compare");
        }
    }

    private int getOTPTripTime(double startLat, double startLon, double endLat, double endLon, int startTimeMin) {
        try {
            String url = String.format("%s?fromPlace=%.6f,%.6f&toPlace=%.6f,%.6f&time=%s&date=%s" + "&mode=TRANSIT,WALK&maxWalkDistance=5000&arriveBy=false",
                OTP_API_URL,
                startLat, startLon,
                endLat, endLon,
                intTimeToString(startTimeMin), 
                "2024-01-06"
            );
            
            String response = sendRequest(url);
            JSONObject json = new JSONObject(response);
            JSONObject plan = json.getJSONObject("plan");
            JSONArray itineraries = plan.getJSONArray("itineraries");

            if (itineraries.length() > 0) {
                JSONObject itinerary = itineraries.getJSONObject(0);
                int duration = itinerary.getInt("duration");  
                return duration / 60;
            } else {
                return 0;
            }
        } catch (Exception e) {
            System.err.println("OTP routing error: " + e.getMessage());
            return 0;
        }
    }

    private String sendRequest(String urlString) throws IOException {
        URL url = URI.create(urlString).toURL();
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        
        int status = conn.getResponseCode();
        if (status != 200) {
            throw new IOException("OTP server returned HTTP status: " + status);
        }

        StringBuilder response = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
        }
        return response.toString();
    }

    private void writeResultsToCSV(List<TripResult> results, String filename) {
        try (PrintWriter writer = new PrintWriter(new File(filename))) {
            writer.println("start_lat,start_lon,end_lat,end_lon,my_duration_min,otp_duration_min,distance_km,start_time");
            for (TripResult r : results) {
                writer.println(r.toCSV());
            }
            System.err.println("Results written to " + filename);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }
    }

    private String intTimeToString(int startTime) {
        int hours = startTime / 60;
        int minutes = startTime % 60;
        return String.format("%02d:%02d", hours, minutes);
    }
}