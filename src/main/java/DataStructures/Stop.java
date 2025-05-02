package DataStructures;
import java.sql.Time;

import lombok.Getter;

@Getter
public class Stop {
    private int stopId;
    private String stopName;
    private Coordinate stopCoordinate;
    private String arrivalTime;

    public Stop(int stopId, String stopName, Coordinate stopCoordinate) {
        this.stopId = stopId;
        this.stopName = stopName;
        this.stopCoordinate = stopCoordinate;
    }

    public Stop(int stopId, String arrivalTime) {
        this.stopId = stopId;
        this.arrivalTime = arrivalTime;
    }
}
