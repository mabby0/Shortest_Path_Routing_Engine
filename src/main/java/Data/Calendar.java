package Data;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Calendar {
    private String serviceId;
    private int monday;
    private int tuesday;
    private int wednesday;
    private int thursday;
    private int friday;
    private int saturday;
    private int sunday;
    private String startDate;
    private String endDate;
}
