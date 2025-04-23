package DataStructures;

import Helper.DataStructures.*;
import Helper.Calculator.*;
import Database.Queries.*;

import java.util.*;

/**
 * This class is added to represet the transport & walking netwrok by a directed, weighted graph. the weights are the time it takes to get from a node to another.
 * it is built by using the GTFS data that we collected and stored in our database: we are mainly using the Stop_times and Stops tables.
 * it uses a createGraph method to add the stops as nodes and the edges as connections between 2 stops and it deegates the weight calculation for walking to a walkingCalculator Class and the overlapping logic to the RadiusCalculator class
 */
public class Graph {
    //private Map<Node, List<Edge>> adjacencyList;
    private Coordinate startCoordinate, destinationCoordinate;
    private int startingTime;
    private WalkingCalculator walkingCalculator = new WalkingCalculator();
    private TripQuery tripQuery = new TripQuery();
    private StopQuery stopQuery = new StopQuery();
    private ArrayList<Node> nodes= new ArrayList<>();
    private Node sourceNode;
    private Node finalNode;

    public Graph(Coordinate startCoordinate, Coordinate destinationCoordinate, int startingTime) {
        this.startCoordinate = startCoordinate;
        this.destinationCoordinate = destinationCoordinate;
        this.startingTime = startingTime;
        createGraph();
    }
    /**
     * main method of this class: it starts by limiting teh numbers of vertices the graph will have by adding nodes that are walkable to (if initila coordinates doesn't fall into an existing transport stop).
     * then, it addds the edges between nodes connected by the same trip. Finally, it adds the destination node to the graph and th walkable edges .
     */
    private void createGraph() {
        List<Trip> trips = tripQuery.getAllTrips();
        // determine which stops we add in first iteration (aka stops we can walk to given the time contraint)
        for (Trip trip: trips) {
            List<StopTime> stopTimes = trip.getStopTimes();
            for(int i = 0; i< stopTimes.size()-1; i++) {
                StopTime currentStopTime = stopTimes.get(i);
                StopTime nextStopTime = stopTimes.get(i+1);

                Stop stop = stopQuery.getStopById(currentStopTime.getStopId());
                Coordinate stopCoordinate = stop.getStopCoordinate();
                int walkingTime = walkingCalculator.calculateTime(startCoordinate, stopCoordinate);
                
                // this adds all nodes to the graph
                if (currentStopTime.getDepartureTime() >= (startingTime + walkingTime) ) { // TODO: fine-tune walking time (add to if statmenmt && walkingTime < 100000)
                    Node nextNode = new Node(stop, trip.getTripId(), walkingTime);
                    // only add walking edge if the stop is nearby
                    if (walkingTime < 30) sourceNode.addEdge(nextNode, walkingTime);
                    addNodeToGraph(nextNode);
                }

                // I assume we can get StopSequeence from the stop_sequence column in the stop_times table
                if (nextStopTime.getTripId()== currentStopTime.getTripId() && nextStopTime.getStopSequence() == currentStopTime.getStopSequence()+ 1){
                Node source= findNode(currentStopTime.getStopId());
                Node destination= findNode(nextStopTime.getStopId());  

                if (source!= null && destination!=null){
                    int weight= nextStopTime.getArrivalTime()- currentStopTime.getDepartureTime();
                    Edge existingEdge = source.getConnectedEdge(destination); //check if the already existing edges for ths node
                    if (existingEdge== null || weight< existingEdge.getWeight()){
                    source.addEdge(destination, weight);  
                    }    
                }
            }
            }
        }
        addDestination();
        walkEdges();

    }
    /**
     * To respect the separation of concenrns principle, we decided to avoid adding the walking logics in the graph creation method.
     * now this methos is only for adding walking edges between two nodes if their radius overlaps.
     */
    private void walkEdges(){
        for (Node source: nodes){
            for (Node destination: nodes){
                if (!source.equals(destination)){
                     RadCalculator radiusCalculator = new RadCalculator(30); //I'm just giving the radius a value of 30 minutes, otherwsie it keeps giving an error
                    if(radiusCalculator.checkIfWalkable(source, destination)){
                        int walkingTime = (int)walkingCalculator.calculateTime(source.getStop().getStopCoordinate(), destination.getStop().getStopCoordinate()); //had to parse into integer because addEdge has int as parameter
                        Edge existing= source.getConnectedEdge(destination);
                        if(existing== null|| walkingTime< existing.getWeight()){
                            source.addEdge(destination, walkingTime);
                        }
                    }
                }
            }
        }
    }
// method to create the destination node only if it doesn't coincide with an existing transport stop
    private void addDestination(){
        Node existingFinal= findNodeCoordinate (destinationCoordinate);
       
        if (existingFinal != null){
            this.finalNode= existingFinal;
        } 
        else {
         Stop destinationStop= new Stop(-1, "LastNode", destinationCoordinate);
         Node finalNode= new Node(destinationStop);
         nodes.add(finalNode);
         this.finalNode= finalNode;}
    }

    private void addNodeToGraph(Node node) {
        this.nodes.add(node);
    }

    public ArrayList<Node> getNodes(){
        return this.nodes;
    }

    private Node findNode(int stopId){
        for (Node node: nodes){
            if (node.stop.getStopId()==stopId){
                return node;
            }
        }
        return null;
    }
//same as previous but for finding node through the given coordinates
    private Node findNodeCoordinate (Coordinate coordinate){
        for (Node node: nodes){
            if (node.getStop().getStopCoordinate().equals(coordinate)){
                return node;
            }
        }
        return null;
    }
}