package Database.Queries;

import java.time.LocalTime;

public class TripIdQuery extends DbQuery{
    public String getTripId(int stopId, LocalTime startTime, int maximumTime) {
        return null;
        //query stop_times for stop_id (transform in integer)
        //query stop_times for departue_time (transform in LocalTime) (do it with a method)
        //calculate maximumtime, 
        //return tripId();
    }
}
