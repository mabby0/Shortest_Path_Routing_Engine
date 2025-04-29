package DataStructures;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import Database.Queries.CoordinateQuery;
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

    public Node (int stopId, String tripId, LocalTime time){
        this.stopId = stopId;
        this.tripId = tripId;
        this.time = time;
        this.edges = new ArrayList<>();
        this.coordinate = coordinateQuery.getCoordinateByStopId(this.stopId);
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

    public List<Node> getNeighbors() {
        if (neighbors == null) {
            generateNeighbors();
            return neighbors;
        }
        return neighbors;
    }

    public void generateNeighbors(){
        
    }

    private void calculateFCost() {
        fCost = gCost + hCost;
    }
}
