package DataStructures;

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

    public void printRouteGUI() {
        Node startingNode = path.getFirst();
        Coordinate startingCoordinate = startingNode.getCoordinate();
        System.err.println("Origin: " + startingCoordinate.getLatitude() + ", " + startingCoordinate.getLongitude() + "Starting time: " + startingNode.getDateTime() + "stop number " + 0 + "Transport type:" + startingNode.getTransportType());
        for (int i = 1; i < path.size() - 1; i++) {
            Node node =path.get(i);
            Coordinate coordinate = node.getCoordinate();
            System.err.println("Intermediary node: " + coordinate.getLatitude() + ", " + coordinate.getLongitude() + ", Arrival Time" + node.getDateTime() + "stop number: " + i + " Transport type:" + node.getTransportType());

        }
        Node destinationNode = path.getLast();
        Coordinate destinationCoordinate = destinationNode.getCoordinate();
        System.err.println("Origin: " + destinationCoordinate.getLatitude() + ", " + destinationCoordinate.getLongitude() + "Starting time: " + destinationNode.getDateTime() + "stop number " + (path.size() - 1) + " Transport type:" + destinationNode.getTransportType());
    }
}
