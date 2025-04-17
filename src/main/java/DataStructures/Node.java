package DataStructures;

import Helper.*;
import Helper.DataStructures.Stop;

import java.util.List;
import java.util.Map;
import lombok.Getter;

@Getter
public class Node {
    private Stop stop;
    private int shortestTime;
    private Map<Node, List<Edge>> adjacent;
    private List<Edge> shortestPath;

    public Node(Stop stop) {
        // Stub constructor
    }

    public int compareTo(Node other) {
        // Stub method
        return 0;
    }
}