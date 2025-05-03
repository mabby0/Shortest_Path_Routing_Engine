package Database.Queries;

import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

public class TripIdQuery extends DbQuery{
    private List<String> trips;

    public List<String> getTripId(int stopId, int startTime, int maximumTime) {
      //calculate maximumtime: for now, we can pretend = 00:30:00 
      //?= prepared statements= objects -> see video form nimute 4 if needed: https://www.youtube.com/watch?v=0beocykXUag&ab_channel=LogicLambda
      //checkout this: https://www.sqlitetutorial.net/sqlite-java/select/ to undretsand terminology used
            String sql = """
        SELECT trip_id,
               departure_time
        FROM stop_times
        WHERE stop_id         = ?
          AND departure_time >= ?
          AND departure_time <= ?
        ORDER BY departure_time       -- soonest first
        LIMIT 1;                      -- only the very first row
        """;
        trips = new ArrayList<>();

        try {
            statement = connection.prepareStatement(sql);
            String timeUntil = minuteToString(maximumTime + startTime);
            String startSearch = minuteToString(startTime);
            
            statement.setInt(1, stopId);
            statement.setString(2, startSearch);
            statement.setString(3, timeUntil);
            var rs = statement.executeQuery();

            while (rs.next()) {
                trips.add(rs.getString("trip_id"));
            }

        } catch (SQLException e) {
            System.err.println("Error TripIdQuery: " + e.getMessage());
        }

        return trips;
    }

    private String minuteToString(int minutes) {
        String s = "";
        String hours = String.valueOf(minutes / 60);
        String newMinutes = String.valueOf(minutes % 60);
        if (Integer.valueOf(hours) < 10) hours = "0" + hours;
        if (Integer.valueOf(newMinutes) < 10) newMinutes = "0" + newMinutes;

        s = hours + ":" + newMinutes + ":" + "00";
        return s;
    }
}
