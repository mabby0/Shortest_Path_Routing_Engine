package Data;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Stop {
    private String stopId;
    private String stopCode;
    private String stopName;
    private String stopDesc;
    private double stopLat;
    private double stopLon;
    private String zoneId;
}
