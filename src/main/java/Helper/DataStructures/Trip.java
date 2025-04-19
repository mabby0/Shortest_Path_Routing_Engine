package Helper.DataStructures;

import Database.Queries.*;

import java.util.List;

import lombok.Getter;

@Getter
public class Trip {
    private int routeId;
    private String serviceId; 
    private String tripId; 
    private List<StopTime> stopTimes;

    public Trip(int routeId, String serviceId, String tripId) {
        this.routeId = routeId;
        this.serviceId = serviceId;
        this.tripId = tripId;
        StopTimeQuery query = new StopTimeQuery();
        stopTimes = query.getStopTimesByTripId(tripId);
    }
    public List<StopTime> getStopTimes(){
        return stopTimes;
    }

}
