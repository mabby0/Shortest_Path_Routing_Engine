package DataStructures;

import Helper.DataStructures.*;

import java.util.List;
import java.util.Map;

import lombok.Getter;

@Getter
public class Node {
    private Stop stop;
    private String tripId;
    private int shortestTime;
    private List<Edge> shortestPath;

    public Node(Stop stop) {
        // Stub constructor
    }

    public boolean compareTo(Node other) {
        if (this.stop.getStopId() == other.getStop().getStopId()) return true;
        return false;
    }
}