package Database.Queries;

import Helper.DataStructures.*;

import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class StopTimeQuery extends DbQuery{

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
