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
    private CalculateCostQuery calculateCostQuery = new CalculateCostQuery();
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
        return neighbors;
    }

}
