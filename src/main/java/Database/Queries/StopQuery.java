package Database.Queries;

import Helper.DataStructures.*;

import java.beans.Statement;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

public class StopQuery extends DbQuery{
    public StopQuery(Connection connection) {
        super(connection);
    }

    @Override
    public List<Stop> queryDb(Statement query) {
        // Stub method
        return null;
    }

    public List<Stop> getAllStops() {
        List<Stop> stops = new ArrayList<>();
        return stops;
    }

    public Stop getStopById(int stopId) {
        Stop stop = new Stop(stopId, null, null, null);
        return stop;
    }
}
