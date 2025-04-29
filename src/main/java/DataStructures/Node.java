package DataStructures;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Node {
    private int stopId;
    private int tripId;
    private LocalTime time;
    private List<Edge> edges;
    private Node parent;
    private int gCost;
    private int hCost;
    private int fCost;
    private List<Node> neighbors;

    public Node (int stopId, int tripId, LocalTime time){
        this.stopId = stopId;
        this.tripId = tripId;
        this.time = time;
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
