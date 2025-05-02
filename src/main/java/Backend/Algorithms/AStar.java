package Backend.Algorithms;
import java.util.*;
import java.sql.Connection;

import DataStructures.*;
import Database.Database;
import Database.Queries.CalculateCostQuery;
import Database.Queries.TripIdQuery;
import Helper.Calculator.WalkingCalculator;
import lombok.Getter;

@Getter
public class AStar {
    private Node startingNode;
    private Node destinationNode;
    private int startTime;
    private PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingInt(Node::getFCost));
    private List<Node> closed = new ArrayList<>();
    private List<Node> path;
    private TripIdQuery tripIdQuery = new TripIdQuery();
    private WalkingCalculator walkingCalculator = new WalkingCalculator();
    private int threshold;

    public static void main(String[] args) {
        Connection connection = Database.getDbConnection("helsinki");
        Node startingNode = new Node(new Coordinate(60.158541, 24.933045), 462);
        Node destinationNode = new Node(new Coordinate(60.174084, 24.954763), 0);
        AStar a = new AStar(startingNode, destinationNode, 462);
        for (Node node : a.getPath()) {
            Coordinate coordinate = node.getCoordinate();
            System.err.println(coordinate.getLatitude() + ", " + coordinate.getLongitude());
        }
    }

    public AStar(Node startingNode, Node destinationNode, int startTime) {
        this.startingNode = startingNode;
        this.destinationNode = destinationNode;
        this.startTime = startTime;
        this.threshold = 2;

        this.startingNode.setHCost(this.destinationNode);
        this.startingNode.setGCost(0);
        this.startingNode.setFCost(this.startingNode.calculateFCost());
        open.add(this.startingNode);
        calculatePath();
        retracePath(this.startingNode, this.destinationNode);
    }

    private void calculatePath() {
        Node current;
        CalculateCostQuery calculateCostQuery = new CalculateCostQuery();
        System.err.println("First H cost (walking time from source to destination): " + open.peek().getHCost());
        while (!open.isEmpty()) {
            current = open.remove();
            closed.add(current);
            current.setHCost(destinationNode);
            current.setFCost(current.calculateFCost());

            if (current.equals(destinationNode)) {
                break;
            }

            closed.add(current);

            System.err.println("Processing node: " + current.getStopId() + ", " + current.getTripId());
            for (Node neighbor : current.generateNeighbors(100000)) {
                System.err.println(current.getCoordinate().getLatitude() + " " + current.getCoordinate().getLongitude() + ":C   D:" + destinationNode.getCoordinate().getLatitude() + " " + destinationNode.getCoordinate().getLongitude());
                System.err.println("current H cost: " + current.getHCost());

                //Currently I am pruning a connection based on 30 mins walking time (We can later decide to prune based on total cost,
                // What I mean by this, is if a trip take 2hours then prune)
                int edgeTime = calculateCostQuery.movementCost(current, neighbor);
                int cumulativeGCost = current.getGCost() + edgeTime;

                //I've also assumed walking nodes added to the graph have a negative id
                if ((edgeTime > 30) && (neighbor.getTripId().equals("0"))) {
                    continue;
                }
                if (open.contains(neighbor) && cumulativeGCost < neighbor.getGCost()) {
                    open.remove(neighbor);
                }
                if (closed.contains(neighbor) && cumulativeGCost < neighbor.getGCost()) {
                    closed.remove(neighbor);
                }
// … then the usual “if not in open and not in closed” add path …

                if (!open.contains(neighbor) && !closed.contains(neighbor)) {
                    neighbor.setGCost(cumulativeGCost);
                    neighbor.setHCost(destinationNode);
                    neighbor.setFCost(neighbor.calculateFCost());
                    open.add(neighbor);
                    neighbor.setParent(current);
                }
                if (current.getHCost() < 5) {
                    if (current.getHCost() < threshold) {
                        open.add(destinationNode);
                        destinationNode.setGCost(cumulativeGCost);
                        destinationNode.setHCost(destinationNode);
                        destinationNode.setFCost(neighbor.calculateFCost());
                        destinationNode.setParent(current);
                        break;
                    } else if (threshold < 10) {
                        threshold++;
                    }
                }
            }

            System.err.println("closed array size: " + closed.size());
            System.err.println("open array size: " + open.size());
        }
    }

    private void retracePath (Node startNode, Node destinationNode){
        path = new ArrayList<>();
        Node currentNode = destinationNode;
        while (currentNode != startNode) {
            path.add(currentNode);
            currentNode = currentNode.getParent();
        }
        path.add(startNode);
        Collections.reverse(path);
    }
}


