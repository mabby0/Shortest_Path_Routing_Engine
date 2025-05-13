package Backend.Algorithms;

import java.util.*;
import DataStructures.*;
import Database.Queries.*;
import Helper.Calculator.*;

import lombok.Getter;

@Getter
public class AStar {
    private Node startingNode;
    private Node destinationNode;
    private int startTime;
    private int tripTime;
    private PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingInt(Node::getFCost));
    private List<Node> closed = new ArrayList<>();
    private List<Node> path;
    private TripIdQuery tripIdQuery = new TripIdQuery();
    private WalkingCalculator walkingCalculator = new WalkingCalculator();
    private int threshold;
    private Route route;

    public static void main(String[] args) {
        Node startingNode = new Node(new Coordinate(60.194560, 25.030990), 660);
        Node destinationNode = new Node(new Coordinate(60.156807, 24.911678), 0);

        long start = System.currentTimeMillis();
        AStar a = new AStar(startingNode, destinationNode, 660);
        System.err.println("A* runtime = " + (System.currentTimeMillis() - start) + " ms");
        a.getRoute().printRoute();
        System.err.println("final time: " + a.getTripTime() + " minutes");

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
        path.add(destinationNode);
        int walkingTime = walkingCalculator.calculateTime(startingNode.getCoordinate(), destinationNode.getCoordinate());
        System.err.println("time from source to destination walking: " + walkingTime + " minutes");
        // if (tripTime > walkingTime || (walkingTime < 10)) {
        //     System.err.println("walking directly is faster:  " + walkingTime + " minutes. Route using transit takes " + tripTime + " minutes");
        //     tripTime = walkingTime;
        //     path = new ArrayList<>();
        //     path.add(startingNode);
        //     destinationNode.setDateTime(startTime + walkingTime);
        //     path.add(destinationNode);
        // }
        this.route = new Route(path, tripTime);
    }

    private void calculatePath() {
        Node current;
        long start = System.currentTimeMillis();
        System.err.println("First H cost (walking time from source to destination): " + open.peek().getHCost());
        while (!open.isEmpty()) {
            current = open.remove();
            closed.add(current);
            int walkingTimeFromCurrent = walkingCalculator.calculateTime(
                    current.getCoordinate(),
                    destinationNode.getCoordinate()
            );
            if (!"walk".equals(current.getTransportType()) && walkingTimeFromCurrent <= 10) {
                // Create a walking edge to destination
                destinationNode.setGCost(current.getGCost() + walkingTimeFromCurrent);
                destinationNode.setParent(current);
                destinationNode.setTransportType("walk");
                destinationNode.setTime(startTime + destinationNode.getGCost());
                System.err.println("Transit stop close to destination. Walking directly from here.");
                break;
            }

            current.setHCost(destinationNode);
            current.setFCost(current.calculateFCost());

            if (current.equals(destinationNode)) {
                break;
            }
            // if ((System.currentTimeMillis() - start) > 2000) {
            //     System.err.println("runtime exceeded 2s");
            //     break;
            // }

            closed.add(current);

            System.err.println("Processing node: " + current.getStopId() + ", " + current.getTripId());
            // I have made it so that maxtimes are now 30 mins after getting to a node
            for (Node neighbor : current.generateNeighbors(current.getGCost()+startTime+30)) {
                System.err.println(current.getCoordinate().getLatitude() + " " + current.getCoordinate().getLongitude() + ":C   D:" + destinationNode.getCoordinate().getLatitude() + " " + destinationNode.getCoordinate().getLongitude());
                System.err.println("current H cost: " + current.getHCost());

                //Currently I am pruning a connection based on 30 mins walking time (We can later decide to prune based on total cost,
                // What I mean by this, is if a trip take 2hours then prune)]
                //try() catch \\ work on later null pointer should default
                int edgeTime;
                try {
                    if ("walk".equals(neighbor.getTransportType())) {
                        edgeTime = walkingCalculator.calculateTime(current.getCoordinate(), neighbor.getCoordinate());
                    }
                    if (("ride".equals(neighbor.getTransportType())) && (current.getTransportType().equals("walk"))) {
                        edgeTime = walkingCalculator.calculateTime(current.getCoordinate(), neighbor.getCoordinate());
                    }
                    if ((current.getTransportType().equals("ride")) && (neighbor.getTransportType().equals("walk"))) {
                        // Ensure walking starts AFTER transit arrival time
                        int walkingTime = walkingCalculator.calculateTime(current.getCoordinate(), neighbor.getCoordinate());
                        edgeTime = walkingTime;
                        // Set neighbor's time to current time + walking time (ensures correct sequencing)
                        neighbor.setTime(current.getTime() + walkingTime);
                    }
                    else {
                        edgeTime = neighbor.getTime()-current.getTime();
                    }

                } catch (NullPointerException e) { // this is for the first node
                    edgeTime = neighbor.getTime()-current.getTime();
                }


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
                        destinationNode.setFCost(destinationNode.calculateFCost());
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

    private void retracePath(Node startNode, Node destinationNode) {
        path = new ArrayList<>();
        Node currentNode = destinationNode;

        if (currentNode.getParent() == null) { // edge case when we walk from start to destination without taking public transit
            tripTime = startNode.getHCost();
            path.add(startNode);
            path.add(destinationNode);
            return;
        }

        tripTime = currentNode.getGCost();
        currentNode.setDateTime(tripTime + startTime);

        while (currentNode != startNode) {
            path.add(currentNode);
            currentNode = currentNode.getParent();
        }
        path.add(startNode);
        Collections.reverse(path);

        // Remove consecutive walking nodes
        List<Node> filteredPath = new ArrayList<>();
        Node previousNode = null;

        for (Node node : path) {
            if (previousNode != null && "walk".equals(previousNode.getTransportType()) && "walk".equals(node.getTransportType())) {
                // Skip adding this node if it's a consecutive walking node
                continue;
            }
            filteredPath.add(node);
            previousNode = node;
        }

        path = filteredPath;

        int destinationTime = destinationNode.getGCost() + this.startTime;
        destinationNode.setTime(destinationTime);
    }
}