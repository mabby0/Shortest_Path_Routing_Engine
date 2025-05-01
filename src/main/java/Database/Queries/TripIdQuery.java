package Database.Queries;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

public class TripIdQuery extends DbQuery{
    private List<String> trips = new ArrayList<>();

    public List<String> getTripId(int stopId, int startTime, int maximumTime) {
    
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
        
        Time timeUntil = new Time((maximumTime + startTime) * 60L * 1000);
        Time startSearch = new Time(startTime * 60L * 1000);

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, stopId);
            pstmt.setTime(2, startSearch);
            pstmt.setTime(3, timeUntil);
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
