import java.util.ArrayList;
import java.util.PriorityQueue;
import java.time.LocalTime;

import Helper.DataStructures.Node;

public class AStar {
    private Stop startingStop;
    private Stop destinationStop;
    private Node startingNode;
    private Node destinationNode;
    private LocalTime startTime;
    private PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingInt(Node::getFcost));;
    private PriorityQueue<Node> closed;
    private List<Node> path;
    private int maximumTime;

    public AStar(Stop startingStop, Stop destinationStop, LocalTime startTime) {
        this.startingStop = startingStop;
        this.destinationStop = destinationStop;
        this.startTime = startTime;
        this.maximumTime = startTime.getMinute() + 30;
        
        this.startingNode = new Node(startingStop.getStopId(), query.getTripId(startingStop.getStopId(), startTime, this.maximumTime), startTime);
        this.destinationNode = new Node(destinationStop.getStopId(), null, null);
        open.enqueue(this.startingNode);

        calculatePath();
        retracePath(startingNode, destinationNode);
    }

    private void calculatePath() {
        Node current;
        while (open.peek().getHCost() > 0) {
            current = open.dequeue();
            closed.enqueue(current);
            for (Node neighbor: current.getNeighbors()) {
                int cost = current.getGCost() + query.movementCost(current, neighbor);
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

    private void retracePath(Node startNode, Node endNode) {
        path = new ArrayList<>();
        Node currentNode = endNode;
        while (currentNode != startNode) {
            path.add(currentNode) ;
            currentNode = currentNode.getParent();
        }
        path.reverse();
    }
    
}
