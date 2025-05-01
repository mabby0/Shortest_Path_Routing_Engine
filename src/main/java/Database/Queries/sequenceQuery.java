package Database.Queries;

import java.sql.PreparedStatement;
import java.sql.SQLException;


public class sequenceQuery extends DbQuery{
    //get neighbors class/method
    public int getNextImmediateNeighbor(int stopId, String tripId){
         String sql = """
            SELECT stop_id
            FROM stop_times
            WHERE trip_id = ? AND stop_sequence = 
                (SELECT stop_sequence +1 
                FROM stop_times WHERE stop_id = ? 
                AND trip_id = ?) 
            """;
        
         try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, tripId);
            pstmt.setInt(2, stopId);
            pstmt.setString(3, tripId);

            var rs = pstmt.executeQuery();
            
            while (rs.next()) {
                int stopIdNeighbor = rs.getInt("stop_id");
                return stopIdNeighbor;
            }
            

        } catch (SQLException e) {
            System.err.println("Error TripIdQuery: " + e.getMessage());
        }

        return 0;
    }
}
