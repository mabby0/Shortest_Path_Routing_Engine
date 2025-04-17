package DataStructures;

import Helper.*;
import Helper.DataStructures.Coordinate;
import Helper.DataStructures.StopTime;
import Helper.DataStructures.Trip;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import Database.StopQuery;
import Database.TripQuery;

/*
 * This class
 */
public class Graph {
    private Map<Node, List<Edge>> adjacencyList;
    private Coordinate startCoordinate, destinationCoordinate;
    private int startingTime;

    public Graph(Map<Node, List<Edge>> adjacencyList, Coordinate startCoordinate, Coordinate destinationCoordinate, int startingTime) {
        this.startCoordinate = startCoordinate;
        this.destinationCoordinate = destinationCoordinate;
        this.startingTime = startingTime;
        createGraph();
    }

    private void createGraph() {
        List<Trip> trips = new TripQuery(null).getAllTrips();
        // determine which stops we add in first iteration (aka stops we can walk to)
        for (Trip trip: trips) {
            for (StopTime stopTime: trip.getStopTimes()) {
                if (stopTime.getDepartureTime() >= (startingTime + )
            }
        }
        
    }

    public List<Edge> getEdges() {
        // Stub method
        return null;
    }
}