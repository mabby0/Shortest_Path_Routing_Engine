package Database.Queries;

import Database.*;
import DataStructures.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;


public abstract class WalkToStopQuery {
    // hard-coding our already existing helsinki db path. Change this for loading generic gtfs data
    protected Connection connection = Database.getDbConnection("helsinki");
    protected ResultSet resultSet;
    protected PreparedStatement statement;

    //avoid hardcoding part
    //so we can use it better

    public List<Node> queryWalkStops(Node node){
        List<Node> nearbyNodes = new ArrayList<>();
        Coordinate coord = node.getcoordinate();
        double lat = coord.getLatitude();
        double lon = coord.getLongitude();

        int departMinutes = node.gettime();
        int timePlus30 = departMinutes + 30;

        LocalTime departTime = LocalTime.of(departMinutes / 60, departMinutes % 60);
        LocalTime endTime = LocalTime.of(timePlus30 / 60 % 24, timePlus30 % 60);

        String sql = """
                SELECT
                    s.stop_id,
                    st.trip_id,
                    st.departure_time
                FROM stops s
                JOIN stop_times st ON s.stop_id = st.stop_id
                WHERE (
                    6371000 * acos(
                        cos(radians(?)) * cos(radians(s.stop_lat)) *
                        cos(radians(s.stop_lon) - radians(?)) +
                        sin(radians(?)) * sin(radians(s.stop_lat))
                    )
                ) <= 2500
                AND time(st.departure_time) BETWEEN time(?) AND time(?)
                ORDER BY st.departure_time;
                """;
        try {
            statement = connection.prepareStatement(sql);
            statement.setDouble(1, lat);       
            statement.setDouble(2, lon);       
            statement.setDouble(3, lat);       
            statement.setString(4, departTime.toString());      
            statement.setString(5, endTime.toString());     
            
            resultSet = statement.executeQuery();

            while (resultSet.next()) {
                int stopId = resultSet.getInt("stop_id");
                String tripId = resultSet.getString("trip_id");
                LocalTime stopTime = LocalTime.parse(resultSet.getString("departure_time"));
                int stopTimeMinutes = stopTime.getHour() * 60 + stopTime.getMinute();

                Node nearbyNode = new Node(stopId, tripId, stopTimeMinutes);

                nearbyNodes.add(nearbyNode);
            }
        }
        catch (Exception e){
            e.printStackTrace();
        }
        return nearbyNodes;
    }
}

