package Database.Queries;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Time;

import DataStructures.Coordinate;
import DataStructures.Node;

public class CalculateCostQuery extends DbQuery{
    private Time arrivalTimeAtNeighbor;
    private Time departureTimeFromCurrent;

    public int movementCost(Node current, Node neighbor) {
        String sql1 = """
            SELECT arrival_time FROM stop_times WHERE stop_id = ? AND trip_id = ?
            """;
        String sql2 = """
            SELECT departure_time FROM stop_times WHERE stop_id = ? AND trip_id = ?
            """;

        try {
            PreparedStatement pstmt = connection.prepareStatement(sql1);
            System.err.println("neighbor: " + neighbor.getStopId() + ", " + neighbor.getTripId());
            System.err.println("current: " + current.getStopId() + ", " + current.getTripId());
            // pstmt.setInt(1, neighbor.getStopId());
            // pstmt.setString(2, neighbor.getTripId());
            pstmt.setInt(1, 1050417);
            pstmt.setString(2, "1001_20250319_Ke_1_0547");
            var rs = pstmt.executeQuery();
            
            while (rs.next()) {
                arrivalTimeAtNeighbor = rs.getTime("arrival_time");
            }

            pstmt = connection.prepareStatement(sql2);
            pstmt.setInt(1, current.getStopId());
            pstmt.setString(2, current.getTripId());
            
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                departureTimeFromCurrent = rs.getTime("departure_time");
            }
        System.err.println("arrivalTimeAtNeighbor: " + arrivalTimeAtNeighbor + ", departureTimeFromCurrent: " + departureTimeFromCurrent);
        
        return timeToMinutes(arrivalTimeAtNeighbor) - timeToMinutes(departureTimeFromCurrent); 

        } catch (SQLException e) {
            System.err.println("Error TripIdQuery: " + e.getMessage());
        }

        return 0;
    }

    public int timeToMinutes(Time time) {
        int hours = time.getHours();
        int minutes = time.getMinutes();
        return hours * 60 + minutes;
    }
}
