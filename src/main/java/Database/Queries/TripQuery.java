package Database.Queries;

import Helper.*;
import Helper.DataStructures.Trip;

import java.beans.Statement;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

public class TripQuery extends DbQuery{
    public TripQuery(Connection connection) {
        super(connection);
    }

    @Override
    public List<Trip> queryDb(Statement query) {
        List<Trip> trips = new ArrayList<>();
        return trips;
    }

    public List<Trip> getAllTrips() {
        List<Trip> trips = new ArrayList<>();
        return trips;
    }
}
