package Backend.Algorithms;
import java.util.*;
import java.time.LocalTime;

import DataStructures.*;
import Database.Queries.CalculateCostQuery;
import Database.Queries.TripIdQuery;
import Helper.Calculator.RadCalculator;
import Helper.Calculator.WalkingCalculator;
import lombok.Getter;

@Getter
public class AStar {
    private Node startingNode;
    private Node destinationNode;
    private LocalTime startTime;
    private PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingInt(Node::getFCost));
    private List<Node> closed = new ArrayList<>();
    private List<Node> path;
    private int maximumTimeArrival;
    private TripIdQuery tripIdQuery = new TripIdQuery();

    public AStar(Node startingNode, Node destinationNode, LocalTime startTime) {
        this.startingNode = startingNode;
        this.destinationNode = destinationNode;
        this.startTime = startTime;
        this.maximumTimeArrival = startTime.getMinute() + 30;

        startingNode.setHCost(destinationNode);
        startingNode.setGCost(0);
        startingNode.setFCost(startingNode.calculateFCost());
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
            current.setHCost(destinationNode);
            current.setFCost(current.calculateFCost());
            for (Node neighbor: current.getNeighbors()) {
                //Currently I am pruning a connection based on 30 mins walking time (We can later decide to prune based on total cost,
                // What I mean by this, is if a trip take 2hours then prune)
                int edgeTime = calculateCostQuery.movementCost(current, neighbor);
                int cumulativeGCost = current.getGCost() + edgeTime;
                //placeholder type because idk what you guys wanna do
                //I've also assumed walking nodes added to the graph have a negative id
                if((edgeTime > 30) && (neighbor.getStopId() < 0)) {
                continue;
                }
                if (open.contains(neighbor) && cumulativeGCost < neighbor.getGCost()) {
                    open.remove(neighbor);
                }
                if (closed.contains(neighbor) && cumulativeGCost < neighbor.getGCost()) {
                    closed.remove(neighbor);
                }
                if (!open.contains(neighbor) && !closed.contains(neighbor)) {
                    neighbor.setGCost(cumulativeGCost);
                    neighbor.setHCost(destinationNode);
                    neighbor.setFCost(neighbor.calculateFCost());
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
        Collections.reverse(path);
    }
    
}
