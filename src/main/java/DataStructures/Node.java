package DataStructures;
import java.sql.Time;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import Database.Queries.CalculateCostQuery;
import Database.Queries.CoordinateQuery;
import Database.Queries.SequenceQuery;
import Database.Queries.TripIdQuery;
import Database.Queries.sequenceQuery;
import Helper.Calculator.RadCalculator;
import Helper.Calculator.WalkingCalculator;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter
public class Node {
    private int stopId;
    private String tripId;
    private int time;
    private List<Edge> edges;
    private Node parent;
    private int gCost;
    private int hCost;
    private int fCost;
    private List<Node> neighbors;
    private Coordinate coordinate;
    private CoordinateQuery coordinateQuery = new CoordinateQuery();
    private WalkingCalculator wCal = new WalkingCalculator();
    private RadCalculator rCal = new RadCalculator(30);
    private CalculateCostQuery calculateCostQuery = new CalculateCostQuery();
    private SequenceQuery sequenceQuery = new SequenceQuery();
    private TripIdQuery tripIdQuery = new TripIdQuery();

    public Node (int stopId, String tripId, int time){
        this.stopId = stopId;
        this.tripId = tripId;
        this.time = time;
        this.edges = new ArrayList<>();
        this.coordinate = coordinateQuery.getCoordinateByStopId(this.stopId);
        this.gCost = Integer.MAX_VALUE;
    }

    /**
     * Special constructor in case we have to create a node for the starting coordinate or destination coordinate
     * @param stopId
     * @param tripId
     * @param time
     */
    public Node (Coordinate coordinate, int time){
        this.stopId = 0;
        this.tripId = "0";
        this.time = time;
        this.coordinate = coordinate;
        this.edges = new ArrayList<>();
    }

    public List<Node> getNeighbors() {
        if (neighbors == null) {
            generateNeighbors();
            return neighbors;
        }
        return neighbors;
    }
    // walking node
    // node continue trip
    // transfer node
    // walk from current to destination
    public void generateNeighbors(){
        neighbors = new ArrayList<>();
        if (this.stopId != 0) {
            List<String> trips = tripIdQuery.getTripId(this.stopId, this.time, 30); // change 30 to a global constant
            for (String tripId: trips) {
                Stop nextStop = sequenceQuery.getNextImmediateNeighbor(this.stopId,this.tripId);
                int totalMinutes = timeToMinutes(nextStop.getArrivalTime());
                neighbors.add(new Node(nextStop.getStopId(), tripId, totalMinutes));
            }
        }
        List<Node> nodesFromWalking = 
        // List<Node> nodes_from_walking get nodes from walking
        // for each node in nodes_from_walking -> neighbors.add(node)
        // if we can walk to destination: neighbor.add(new Node)
        int neighborStopId = sequenceQuery.getNextImmediateNeighbor(this.stopId, this.tripId);

    }

    public void setGCost(Node neighbor) {
        this.gCost = calculateCostQuery.movementCost(this, neighbor);
    }

    public void setGCost (int gCost) {
        this.gCost = gCost;
    }

    public void setHCost(Node destination) {
        this.hCost = calculateHCost(this.getCoordinate(), destination.getCoordinate());
    }
    public int getHCost() {
        return this.hCost;
    }

    //CALCULATORS
    //Currently I've set our heuristic is set to an as the crow flies walking distance, needs some fine-tuning keep in mind
    public int calculateHCost(Coordinate currentNodeCoord, Coordinate destinationNodeCoord){
        return(wCal.calculateTime(currentNodeCoord, destinationNodeCoord));
    }

    public int calculateFCost() {
        return gCost + hCost;
    }

    public int timeToMinutes(Time time) {
        int hours = time.getHours();
        int minutes = time.getMinutes();
        return hours * 60 + minutes;
    }
}
