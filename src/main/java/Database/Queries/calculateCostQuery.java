package Database.Queries;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Time;

import DataStructures.Node;

public class CalculateCostQuery extends DbQuery{
    private String arrivalTimeAtNeighbor;
    private String departureTimeFromCurrent;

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
            pstmt.setInt(1, neighbor.getStopId());
            pstmt.setString(2, neighbor.getTripId());
            // pstmt.setInt(1, 1050417);
            // pstmt.setString(2, "1001_20250319_Ke_1_0547");
            resultSet = pstmt.executeQuery();
            
            while (resultSet.next()) {
                System.err.println("query result: " + resultSet.getString("arrival_time"));
                arrivalTimeAtNeighbor = resultSet.getString("arrival_time");
            }

            pstmt = connection.prepareStatement(sql2);
            pstmt.setInt(1, current.getStopId());
            pstmt.setString(2, current.getTripId());
            
            resultSet = pstmt.executeQuery();
            
            while (resultSet.next()) {
                departureTimeFromCurrent = resultSet.getString("departure_time");
            }

        System.err.println("arrivalTimeAtNeighbor: " + arrivalTimeAtNeighbor + ", departureTimeFromCurrent: " + departureTimeFromCurrent);
        int arrivalTimeAtNeighborMinutes = timeToMinutes(arrivalTimeAtNeighbor);
        int departureTimeFromCurrentMinutes;
        if (departureTimeFromCurrent == null && current.getStopId() == 0) {
            departureTimeFromCurrentMinutes = current.getTime();
        } else {
            departureTimeFromCurrentMinutes = timeToMinutes(departureTimeFromCurrent);
        }
        return  arrivalTimeAtNeighborMinutes - departureTimeFromCurrentMinutes; 

        } catch (SQLException e) {
            System.err.println("Error TripIdQuery: " + e.getMessage());
            return 0;
        }
    }

    public int timeToMinutes(String time) {
        String[] splitTime = time.split(":");
        int minutes = Integer.valueOf(splitTime[0]) * 60 + Integer.valueOf(splitTime[1]);
        return minutes;
    }
}
