package Database.Queries;

import Helper.*;
import Helper.DataStructures.StopTime;

import java.beans.Statement;
import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

public class StopTimeQuery extends DbQuery{
    public StopTimeQuery(Connection connection) {
        super(connection);
    }

    @Override
    public List<StopTime> queryDb(Statement query) {
        List<StopTime> stopTimes = new ArrayList<>();
        return stopTimes;
    }

    public List<StopTime> getStopTimesByTripId(String tripId) {
        List<StopTime> stopTimes = new ArrayList<>();
        // query DB
        return stopTimes;
    }
}
