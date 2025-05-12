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
            System.err.println("time at destination: " + node.getDateTime());
            System.err.println("type: " + node.getTransportType());
        }
        System.err.println("final time: " + tripTime + " minutes");
    }
}
