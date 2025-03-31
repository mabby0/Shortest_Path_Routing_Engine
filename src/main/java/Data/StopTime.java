package Data;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StopTime {
    private String tripId;
    private String arrivalTime;
    private String departureTime;
    private String stopId;
    private int stopSequence;
}
