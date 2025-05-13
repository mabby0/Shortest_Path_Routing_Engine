package DataStructures;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;

@Getter
public class Route {
    private List<Node> path;
    private int tripTime;

    public Route(List<Node> path, int tripTime) {
        this.path = path;
        this.tripTime = tripTime;
    }

    public void printRoute() {
        for (Node node : path) {
            Coordinate coordinate = node.getCoordinate();
            System.err.println(coordinate.getLatitude() + ", " + coordinate.getLongitude());
            System.err.println("current gCost: " + node.getGCost());
            System.err.println("current integer time: " + node.getTime());
            System.err.println("time at destination: " + node.getDateTime());
            System.err.println("type: " + node.getTransportType());
        }
        System.err.println("final time: " + tripTime + " minutes");
    }
    
    public List<String> printRouteGUI() {
        List<String> routeInstructions = new ArrayList<>();
        routeInstructions.add("Journey time: " + tripTime + " minutes");
        
        Node startingNode = path.getFirst();
        Coordinate startingCoordinate = startingNode.getCoordinate();
        routeInstructions.add(String.format("\nOrigin: %.6f, %.6f Starting time: %s stop number %d Transport type: %s",
            startingCoordinate.getLatitude(), 
            startingCoordinate.getLongitude(),
            startingNode.getDateTime(),
            0,
            startingNode.getTransportType()));

        for (int i = 1; i < path.size() - 1; i++) {
            Node node = path.get(i);
            Coordinate coordinate = node.getCoordinate();
            routeInstructions.add(String.format("\nIntermediary node: %.6f, %.6f Arrival Time: %s stop number: %d Transport type: %s",
                coordinate.getLatitude(),
                coordinate.getLongitude(),
                node.getDateTime(),
                i,
                node.getTransportType()));
        }

        Node destinationNode = path.getLast();
        Coordinate destinationCoordinate = destinationNode.getCoordinate();
        routeInstructions.add(String.format("\nDestination: %.6f, %.6f Arrival time: %s stop number %d Transport type: %s",
            destinationCoordinate.getLatitude(),
            destinationCoordinate.getLongitude(),
            destinationNode.getDateTime(),
            path.size() - 1,
            destinationNode.getTransportType()));

        return routeInstructions;
    }
}
