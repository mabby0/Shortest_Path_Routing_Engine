package Database.Queries;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class TripIdQuery extends DbQuery{
    private ArrayList<String> trips= new ArrayList<>();
    public ArrayList<String> getTripId(int stopId, LocalTime startTime, int maximumTime) {

      //calculate maximumtime: for now, we can pretend = 00:30:00 
      //?= prepared statements= objects -> see video form nimute 4 if needed: https://www.youtube.com/watch?v=0beocykXUag&ab_channel=LogicLambda
      //checkout this: https://www.sqlitetutorial.net/sqlite-java/select/ to undretsand terminology used
      String sql = """
            SELECT trip_id
            FROM stop_times
            WHERE stop_id = ?
            AND departure_time >= ?
            AND departure_time <= ?
            ORDER BY departure_time
            """;
        
      //query stop_times for departue_time (transform in LocalTime) (do it with a method)
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
        String startSearch = startTime.format(formatter);
        String until = startTime.plusMinutes(maximumTime).format(formatter);

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, stopId);
            pstmt.setString(2, startSearch);
            pstmt.setString(3, until);
            var rs = pstmt.executeQuery();

            while (rs.next()) {
                trips.add(rs.getString("trip_id"));
            }

        } catch (SQLException e) {
            System.err.println("Error TripIdQuery: " + e.getMessage());
        }

        return trips;
    }
}
