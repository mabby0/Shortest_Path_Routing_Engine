package Helper;
import lombok.Getter;

@Getter
public class Stop {
    private int stopId;
    private String stopCode;
    private String stopName;
    private double stopLat;
    private double stopLon;

    public Stop(int stopId, String stopCode, String stopName, double stopLat, double stopLon) {
        this.stopId = stopId;
        this.stopCode = stopCode;
        this.stopName = stopName;
        this.stopLat = stopLat;
        this.stopLon = stopLon;
    }
}