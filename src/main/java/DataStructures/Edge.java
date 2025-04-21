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
    private int shortestTime;

    public Edge(Node sourceNode, Node destinationNode, int weight) {
        this.source= sourceNode;
        this.destination= destinationNode;
        this.shortestTime= weight;
    }
    //adding some getters 
    public Node getSource(){
        return this.source;
    }

    public Node getDestination(){
        return this.destination;
    }

    public int getDeparture(){
        return this.departureTime;
    }
    public int getArrival(){
        return this.arrivalTime;
    }

    public int getWeight(){
        return this.shortestTime;
    }
}