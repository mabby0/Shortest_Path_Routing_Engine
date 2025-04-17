package Helper.DataStructures;
import lombok.Getter;

@Getter
public class Stop {
    private int stopId;
    private String stopCode;
    private String stopName;
    private Coordinate stopCoordinate;

    public Stop(int stopId, String stopCode, String stopName, Coordinate stopCoordinate) {
        this.stopId = stopId;
        this.stopCode = stopCode;
        this.stopName = stopName;
        this.stopCoordinate = stopCoordinate;
    }
}