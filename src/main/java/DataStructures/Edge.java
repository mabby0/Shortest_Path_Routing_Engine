package DataStructures;

import Helper.*;
import Helper.DataStructures.TransportType;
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