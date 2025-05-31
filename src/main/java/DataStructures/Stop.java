package DataStructures;

import lombok.Getter;

@Getter
public class Stop {
    private String stopId;
    private String stopName;
    private Coordinate stopCoordinate;
    private String arrivalTime;
    public static final String VIRTUAL_STOP = "VIRTUAL_STOP";
    public static final String INVALID_STOP = "INVALID_STOP";

    public Stop(String stopId, String stopName, Coordinate stopCoordinate) {
        this.stopId = stopId;
        this.stopName = stopName;
        this.stopCoordinate = stopCoordinate;
    }

    public Stop(String stopId, String arrivalTime) {
        this.stopId = stopId;
        this.arrivalTime = arrivalTime;
    }
}
