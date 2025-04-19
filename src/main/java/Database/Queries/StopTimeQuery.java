package Database.Queries;


import Helper.DataStructures.*;

import java.beans.Statement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * This class is responsible for retrieving the stop times for each trip
 * It creates a list of StopTime objects for each Trip object
 */

public class StopTimeQuery extends DbQuery{


    @Override
    public List<StopTime> queryDb(PreparedStatement query) {
        List<StopTime> stopTimes = new ArrayList<>();
        try {
            ResultSet result = query.executeQuery();
            
            while (result.next()){
                String arrivalTime = result.getString("arrival_time");
                String departureTime = result.getString("departure_time");

                stopTimes.add(new StopTime(
                    result.getString("trip_id"),
                    convertTimeToMinutes(arrivalTime),
                    convertTimeToMinutes(departureTime),
                    result.getInt("stop_id")
                )); 
            }
        } catch (SQLException e) {
            e.printStackTrace();
        
        }
        return stopTimes;
    }

    public List<StopTime> getStopTimesByTripId(String tripId) {
        List<StopTime> stopTimes = new ArrayList<>();
        String sql = "SELECT trip_id, arrival_time, departure_time, stop_id FROM stop_times WHERE trip_id = ?";
        try(PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1,tripId);

            stopTimes = queryDb(stmt);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return stopTimes;
    }

    public static int convertTimeToMinutes(String time){
        if (time == null|| !time.matches("\\d{1,2}:\\d{2}(:\\d{2})?")){
            System.err.println("Invalid time format: " + time);
            return -1;
        }
        else{
            String[] parts = time.split(":");
            int hours = Integer.parseInt(parts[0]);
            int minutes = Integer.parseInt(parts[1]);
            return hours * 60 + minutes;
        }
    }
}
