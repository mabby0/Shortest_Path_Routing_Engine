package DataStructures;
import java.util.*;
import Database.Queries.*;
import Helper.Calculator.*;

import lombok.Getter;
import lombok.Setter;
@Getter
@Setter

public class Node2 {
    private int stopId;
    private String tripId;
    private int time;
    private String dateTime;
    private Node parent;
    private int gCost;
    private int hCost;
    private int fCost;
    private String transportType;
    private List<Node> neighbors;
    private Coordinate coordinate;
    //-----
    private CoordinateQuery coordinateQuery = new CoordinateQuery();
    private WalkingCalculator wCal = new WalkingCalculator();
    private RadCalculator rCal = new RadCalculator(30);
    private SequenceQuery sequenceQuery = new SequenceQuery();
    private TripIdQuery tripIdQuery = new TripIdQuery();
    private WalkToStopQuery walkToStopQuery = new WalkToStopQuery();

    public Node2 (int stopId, String tripId, int time){
        this.stopId = stopId;
        this.tripId = tripId;
        this.time = time;
        this.coordinate = coordinateQuery.getCoordinateByStopId(this.stopId);
        this.gCost = Integer.MAX_VALUE;
        this.transportType = "ride";
    }
    //walking node constructor
    public Node2 (Coordinate coordinate, int time){
        this.stopId = 0;
        this.tripId = "0";
        this.time = time;
        this.coordinate = coordinate;
        this.transportType = "walk";
    }
    // we want all the neighbours in a 30 minute interval
    public List<Node> generateNeighbors(int maxArrival) {
        Set<Node> neighborSet = new LinkedHashSet<>();

        if (this.stopId != 0) {
            List<String> tripIds = tripIdQuery.getTripId(this.stopId, this.time, 30);
            for (String tripId : tripIds) {
                Stop nextStop = sequenceQuery.getNextImmediateNeighbor(this.stopId, tripId);
                //if we are at the end of a line prune
                int arrival = timeToMinutes(nextStop.getArrivalTime());
                if ((nextStop == null) || ((arrival <= this.time || arrival > this.time + maxArrival)))
                    continue;
                Node neighbor = new Node(nextStop.getStopId(), tripId, arrival);
                neighborSet.add(neighbor);  // duplicates removed by set
            }
        }
        //List<Node> walkables = walkToStopQuery.queryWalkStops(this);
        return new ArrayList<>(neighborSet);
    }

    public int timeToMinutes(String time) {
        String[] parts = time.split(":");
        int hours = Integer.parseInt(parts[0]);
        int minutes = Integer.parseInt(parts[1]);
        return hours * 60 + minutes;
    }

    private String minuteToString(int minutes) {
        String s = "";
        String hours = String.valueOf(minutes / 60);
        String newMinutes = String.valueOf(minutes % 60);
        if (Integer.valueOf(hours) < 10) hours = "0" + hours;
        if (Integer.valueOf(newMinutes) < 10) newMinutes = "0" + newMinutes;

        s = hours + ":" + newMinutes + ":" + "00";
        return s;
    }


}
