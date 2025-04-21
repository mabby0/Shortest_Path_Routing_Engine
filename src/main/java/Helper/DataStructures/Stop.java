package Helper.DataStructures;
import lombok.Getter;

@Getter
public class Stop {
    private int stopId;
    private String stopName;
    private Coordinate stopCoordinate;

    public Stop(int stopId, String stopName, Coordinate stopCoordinate) {
        this.stopId = stopId;
        this.stopName = stopName;
        this.stopCoordinate = stopCoordinate;
    }

    public int getStopId(){
        return this.stopId;
    }
}