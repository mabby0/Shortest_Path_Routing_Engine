package DataStructures;

import Helper.DataStructures.*;
import Helper.Calculator.*;
import Database.Queries.*;

import java.util.*;

/**
 * This class
 */
public class Graph {
    private Map<Node, List<Edge>> adjacencyList;
    private Coordinate startCoordinate, destinationCoordinate;
    private int startingTime;
    private WalkingCalculator walkingCalculator = new WalkingCalculator();
    private TripQuery tripQuery = new TripQuery(null);
    private StopQuery stopQuery = new StopQuery(null);

    public Graph(Coordinate startCoordinate, Coordinate destinationCoordinate, int startingTime) {
        this.startCoordinate = startCoordinate;
        this.destinationCoordinate = destinationCoordinate;
        this.startingTime = startingTime;
        createGraph();
    }
    /**
     * 
     */
    private void createGraph() {
        List<Trip> trips = tripQuery.getAllTrips();
        // determine which stops we add in first iteration (aka stops we can walk to given the time contraint)
        for (Trip trip: trips) {
            for (StopTime stopTime: trip.getStopTimes()) {
                Stop stop = stopQuery.getStopById(stopTime.getStopId());
                Coordinate stopCoordinate = stop.getStopCoordinate();
                double walkingTime = walkingCalculator.calculateTime(startCoordinate, stopCoordinate);
                if (stopTime.getDepartureTime() >= (startingTime + walkingTime) && walkingTime < 30) { // TODO: fine-tune walking time
                    Node node = new Node(stop);
                    addNodeToGraph(node);
                }
            }



        }

        // for each node that we can walk to (already in the graph), we iteratively add the next node on that trip
        
        
    }

    private void addNodeToGraph(Node node) {
        adjacencyList.put(node, null);
    }

    public List<Edge> getEdges() {
        // Stub method
        return null;
    }
}