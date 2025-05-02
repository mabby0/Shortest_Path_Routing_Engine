package DataStructures;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

import Database.Queries.CalculateCostQuery;
import Database.Queries.CoordinateQuery;
import Database.Queries.SequenceQuery;
import Database.Queries.TripIdQuery;
import Database.Queries.WalkToStopQuery;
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
    private WalkToStopQuery walkToStopQuery = new WalkToStopQuery();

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

    public List<Node> generateNeighbors(){
        neighbors = new ArrayList<>();
        System.err.println("Generating neighbors...");
        if (this.neighbors.size() > 1 || this.neighbors == null) {
            this.neighbors = new ArrayList<>();
        }
        if (this.stopId != 0) {
            System.err.println("Generating neighbors from current node to other stops");
            List<String> trips = tripIdQuery.getTripId(this.stopId, this.time, 15); // change 30 to a global constant
            System.err.println("trips size: " + trips.size()); 
            for (String tripId: trips) {
                Stop nextStop = sequenceQuery.getNextImmediateNeighbor(this.stopId,this.tripId);
                if (nextStop == null) continue;
                System.err.println("next stop: " + nextStop.getStopId());
                int totalMinutes = timeToMinutes(nextStop.getArrivalTime());
                neighbors.add(new Node(nextStop.getStopId(), tripId, totalMinutes));
            }
        }
        List<Node> nodesFromWalking = walkToStopQuery.queryWalkStops(this);
        System.err.println("Number of nodes that we are willing to walk to from current node: " + nodesFromWalking.size()); 
        for (Node node: nodesFromWalking) {
            neighbors.add(node);
        }
        System.err.println("Number of neighbors to the current node: " + neighbors.size());
        return neighbors;
    }

    public void setGCost(Node neighbor) {
        this.gCost = calculateCostQuery.movementCost(this, neighbor);
    }

    public void setGCost (int gCost) {
        this.gCost = gCost;
    }

    public void setHCost(Node destination) {
        this.hCost = calculateHCost(this.coordinate, destination.getCoordinate());
    }
    public int getHCost() {
        return this.hCost;
    }

    public void addNeighbor(Node node) {
        if (this.neighbors == null) {
            neighbors = new ArrayList<>();
        }
        this.neighbors.add(node);
    }

    //CALCULATORS
    //Currently I've set our heuristic is set to an as the crow flies walking distance, needs some fine-tuning keep in mind
    public int calculateHCost(Coordinate currentNodeCoord, Coordinate destinationNodeCoord){
        return(wCal.calculateTime(currentNodeCoord, destinationNodeCoord));
    }

    public int calculateFCost() {
        return gCost + hCost;
    }

    public int timeToMinutes(String time) {
        String[] parts = time.split(":");
        int hours = Integer.parseInt(parts[0]);
        int minutes = Integer.parseInt(parts[1]);
        return hours * 60 + minutes;
    }
}
