package Database.Queries;

import Helper.DataStructures.*;

import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class TripQuery extends DbQuery{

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
