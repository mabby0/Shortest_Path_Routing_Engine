package DataStructures;

import Helper.DataStructures.*;
import lombok.Getter;

@Getter
public class Edge {
    private int departureTime;
    private int arrivalTime;
    private Node source;
    private Node destination;
    private int tripid;
    private int routeid;
    private TransportType transportType;

    public Edge() {
        // Stub constructor
    }
}