package Backend.Algorithms;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.time.LocalTime;

import DataStructures.*;
import Database.Queries.CalculateCostQuery;
import Database.Queries.TripIdQuery;
import lombok.Getter;

@Getter
public class AStar {
    private Node startingNode;
    private Node destinationNode;
    private LocalTime startTime;
    private PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingInt(Node::getFCost));;
    private PriorityQueue<Node> closed;
    private List<Node> path;
    private int maximumTime;
    private TripIdQuery tripIdQuery = new TripIdQuery();

    public AStar(Node startingNode, Node destinationNode, LocalTime startTime) {
        this.startingNode = startingNode;
        this.destinationNode = destinationNode;
        this.startTime = startTime;
        this.maximumTime = startTime.getMinute() + 30;

        open.add(this.startingNode);

        calculatePath();
        retracePath(startingNode, destinationNode);
    }

    private void calculatePath() {
        Node current;
        CalculateCostQuery calculateCostQuery = new CalculateCostQuery();
        while (open.peek().getHCost() > 0) {
            current = open.remove();
            closed.add(current);
            for (Node neighbor: current.getNeighbors()) {
                int cost = current.getGCost() + calculateCostQuery.movementCost(current, neighbor);
                if (open.contains(neighbor) && cost < neighbor.getGCost()) {
                    open.remove(neighbor);
                }
                if (closed.contains(neighbor) && cost < neighbor.getGCost()) {
                    closed.remove(neighbor);
                }
                if (!open.contains(neighbor) && !closed.contains(neighbor)) {
                    neighbor.setGCost(cost);
                    open.add(neighbor);
                    neighbor.setParent(current);
                } 
            }
        }
    }

    private void retracePath(Node startNode, Node destinationNode) {
        path = new ArrayList<>();
        Node currentNode = destinationNode;
        while (currentNode != startNode) {
            path.add(currentNode) ;
            currentNode = currentNode.getParent();
        }
        path.reversed();
    }
    
}
