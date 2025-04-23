package DataStructures;

import Helper.DataStructures.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import lombok.Getter;

@Getter
public class Node {
    public Stop stop;
    private String tripId;
    private int shortestTime;
    private List<Edge> edges = new ArrayList<>();;

    public Node(Stop stop, String tripId) {
        this.stop = stop;
        this.tripId = tripId;
    }

    public Node(Stop stop, String tripId, int shortestTime) {
        this.stop = stop;
        this.tripId = tripId;
    }

    public boolean compareTo(Node other) {
        if (this.stop.getStopId() == other.getStop().getStopId()) return true;
        return false;
    }
    public void addEdge(Node destination, int weight){
        this.edges.add(new Edge(this, destination, weight));
    }

    //method to get the edges that are connected to a certain node:
    public Edge getConnectedEdge( Node destination){
    for (Edge edge: edges){
        if (edge.getDestination().stop.getStopId()== destination.stop.getStopId()){
            return edge;
        }
    }
    return null;
}
    public String getId(){
        return this.tripId;
    }

    public List<Edge> getEdge(){
        return this.edges;
    }
}