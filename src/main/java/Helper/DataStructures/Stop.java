package Helper.DataStructures;
import lombok.Getter;

@Getter
public class Stop {
    private int stopId;
    private String stopCode;
    private String stopName;
    private double stopCoordinate;

    public Stop(int stopId, String stopCode, String stopName, double stopCoordinate) {
        this.stopId = stopId;
        this.stopCode = stopCode;
        this.stopName = stopName;
        this.stopCoordinate = stopCoordinate;
    }
}