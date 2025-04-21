package Helper.DataStructures;

import lombok.Getter;

@Getter
public class StopTime {
    private String tripId;
    private int arrivalTime;
    private int departureTime;
    private int stopId;

    public StopTime(String tripId, int arrivalTime, int departureTime, int stopId){
        this.tripId = tripId;
        this.arrivalTime = arrivalTime;
        this.departureTime = departureTime;
        this.stopId = stopId;
    }

    private int stop_sequence;



public int getStopSequence(){
    return this.stop_sequence;
}

public String getTripId(){
    return this.tripId;
}

}
