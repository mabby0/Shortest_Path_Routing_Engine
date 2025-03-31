package Data;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Route {
    private String routeId;
    private String agencyId;
    private String routeShortName;
    private String routeLongName;
    private int routeType;
}
