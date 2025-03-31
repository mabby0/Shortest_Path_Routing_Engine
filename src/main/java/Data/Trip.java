package Data;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Trip {
    private String routeId;
    private String serviceId;
    private String tripId;
    private String tripHeadsign;
    private String tripShortName;
    private int directionId;
}
