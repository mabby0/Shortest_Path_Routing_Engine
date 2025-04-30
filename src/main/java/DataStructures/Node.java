package DataStructures;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import Database.Queries.CalculateCostQuery;
import Database.Queries.CoordinateQuery;
import Helper.Calculator.RadCalculator;
import Helper.Calculator.WalkingCalculator;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Node {
    private int stopId;
    private String tripId;
    private LocalTime time;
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
    private String transportType;

    public Node (int stopId, String tripId, LocalTime time){
        this.stopId = stopId;
        this.tripId = tripId;
        this.time = time;
        this.edges = new ArrayList<>();
        this.coordinate = coordinateQuery.getCoordinateByStopId(this.stopId);
        this.gCost = Integer.MAX_VALUE;
        this.transportType = ""; //QueryTransportType
    }

    /**
     * Special constructor in case we have to create a node for the starting coordinate or destination coordinate
     * @param stopId
     * @param tripId
     * @param time
     */
    public Node (Coordinate coordinate, LocalTime time){
        this.stopId = 0;
        this.tripId = "0";
        this.time = time;
        this.coordinate = coordinate;
        this.edges = new ArrayList<>();
    }

    public Coordinate getCoordFromNode(){
        return coordinateQuery.getCoordinateByStopId(this.stopId);
    }

    public List<Node> getNeighbors() {
        if (neighbors == null) {
            generateNeighbors();
            return neighbors;
        }
        return neighbors;
    }

    public void generateNeighbors(){
        neighbors = new ArrayList<>();
        //we'll get another node with the same ID but now you can walk from it
        if (!this.transportType.equals("w")) {
            Node walkingAlt = this;
            walkingAlt.setTransportType("w");
            neighbors.add(walkingAlt);
        }
        if(this.transportType.equals("w")){
            //query for stops close by (we need something to check longitudes and latitudes)
            //iterate through the query and do the check, if yes we add to the neighbours
            List<Stop> queriedStops = new ArrayList<>();
            for (Stop queriedStop : queriedStops){
                if (rCal.checkIfWalkable(this.coordinate, queriedStop.getStopCoordinate())){
                    //I've added random stuff here, for the tripId and time, this needs to be queried as well

                    neighbors.add(new Node(queriedStop.getStopId(), this.tripId, this.time ));
                }
            }

        }
        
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



    public int getFCost(){}

    //CALCULATORS
    //Currently I've set our heuristic is set to an as the crow flies walking distance, needs some fine-tuning keep in mind
    public int calculateHCost(Coordinate currentNodeCoord, Coordinate destinationNodeCoord){
        return(wCal.calculateTime(currentNodeCoord, destinationNodeCoord));
    }

    public int calculateFCost() {
        return gCost + hCost;
    }
}
