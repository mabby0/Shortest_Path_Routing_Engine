package DataStructures;
import java.sql.Time;

import lombok.Getter;

@Getter
public class Stop {
    private int stopId;
    private String stopName;
    private Coordinate stopCoordinate;
    private Time arrivalTime;

    public Stop(int stopId, String stopName, Coordinate stopCoordinate) {
        this.stopId = stopId;
        this.stopName = stopName;
        this.stopCoordinate = stopCoordinate;
    }

    public Stop(int stopId, Time arrivalTime) {
        this.stopId = stopId;
        this.arrivalTime = arrivalTime;
    }

    public int getStopId(){
        return this.stopId;
    }
}
