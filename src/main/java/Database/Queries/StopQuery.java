package Database.Queries;

import Helper.DataStructures.*;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StopQuery extends DbQuery{
    private List<Stop> stops = new ArrayList<>();

    @Override
    public List<Stop> queryDb(PreparedStatement query) {
        // Stub method
        return null;
    }

     /**
      * Queries database for all stops and adds them to a List of stops
      * @return list of all stops in database
      */
    public List<Stop> getAllStops() {
        String selectQuery = "SELECT stop_id, stop_name, stop_lat, stop_lon FROM stops";
        try {
            connection.setAutoCommit(true);
            statement = connection.prepareStatement(selectQuery);   
            resultSet = statement.executeQuery();
            while(resultSet.next()) {
                try {
                    int stopId = Integer.parseInt(resultSet.getString(1));
                    String stopName = resultSet.getString(2);
                    Coordinate coordinate = new Coordinate(Double.parseDouble(resultSet.getString(3)), Double.parseDouble(resultSet.getString(4)));
                    stops.add(new Stop(stopId, stopName, coordinate));
                } catch (NumberFormatException e) {
                    System.err.println("Error adding stop: " + e.getLocalizedMessage());
                }

            }
        } catch (SQLException e) {
            System.err.println("Error querying database for all stops: " + e.getMessage());
        }
        return stops;
    }

    public Stop getStopById(int stopId) {
        Stop stop = new Stop(stopId, null, null);
        return stop;
    }

    public static void main (String[] args) {
        StopQuery query = new StopQuery();
        for (Stop stop: query.getAllStops()) {
            System.err.println("stop_id: " + stop.getStopId() + ", stop_name: " + stop.getStopName() + ", coordinates" + stop.getStopCoordinate());
        }
    }
}
