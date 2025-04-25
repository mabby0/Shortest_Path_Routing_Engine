package Database.Queries;


import Helper.DataStructures.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * This class is responsible for retrieving all the trips from the database
 * It creates a list of Trip objects(route_id, service_id, trip_id) 
 */

public class TripQuery extends DbQuery{
  

    @Override
    public List<Trip> queryDb(PreparedStatement query) {
        List <Trip> trips = new ArrayList<>();
        try {
            ResultSet result = query.executeQuery();
            
            while (result.next()){
                trips.add(new Trip(
                    result.getInt(1),
                    result.getString(2),
                    result.getString(3)
                )); 
            }
        } catch (SQLException e) {
            e.printStackTrace();
        
        }
        return trips;
    }

    public List<Trip> getAllTrips() {
        List<Trip> trips = new ArrayList<>();
        String sql = "SELECT route_id, service_id, trip_id from trips";
        try(PreparedStatement stmt = connection.prepareStatement(sql)) {
            trips = queryDb(stmt);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return trips;
    }

    public List<Trip> getTripsContainingStopId(int stopId) {
        List<Trip> trips = new ArrayList<>();
        String sql = "SELECT DISTINCT t.route_id, t.service_id, t.trip_id FROM trips t " +
                     "JOIN stop_times st ON t.trip_id = st.trip_id " +
                     "WHERE st.stop_id = ?";
        try(PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, stopId);
            trips = queryDb(stmt);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return trips;
    }
}