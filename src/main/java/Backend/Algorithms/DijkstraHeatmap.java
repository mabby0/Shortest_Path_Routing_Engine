package Backend.Algorithms;
import java.util.*;

import org.jxmapviewer.viewer.*;
import com.opencsv.exceptions.CsvValidationException;

import Backend.RoutingEngine;
import DataStructures.*;
import Database.DijkstraLoader;
import Database.Queries.CoordinateQuery;

  public class DijkstraHeatmap{
    public Map<Waypoint, Integer> coordinatesEarliestArrival;
    private static Map<String, DijkstraEdge> stopArrivalEdgeMap; 
    DijkstraLoader dijkstraLoader = new DijkstraLoader();
    Map<String, List<DijkstraEdge>> scheduleMap= dijkstraLoader.DKSloader();

   public Map<String, Integer> computeEarliestArrivalTimes(String startStop, int startTime) {

      // all stops mentioned in the schedule
      Set<String> allStops = new HashSet<>();
      for (String stop : this.scheduleMap.keySet()) {
          allStops.add(stop);
          for (DijkstraEdge conn : this.scheduleMap.get(stop)) {
            allStops.add(conn.getDestId());
        }
    }

      Map<String, Integer> earliestArrival = new HashMap<>();
      for (String stop : allStops) {
        earliestArrival.put(stop, Integer.MAX_VALUE);
    }
      earliestArrival.put(startStop, startTime);

      // Priority queue to pick the stop with the smallest current arrival time first
      PriorityQueue<Stop> queue = new PriorityQueue<>();
      Map<String, DijkstraEdge> stopArrivalEdgeMap_temp= new HashMap<>() ;
      queue.offer(new Stop(startStop, String.valueOf(startTime)));

      while (!queue.isEmpty()) {
        Stop current = queue.poll();
        String currentStop = current.getStopId();
        int currentArrivalTime = Integer.valueOf(current.getArrivalTime());

      if (currentArrivalTime > earliestArrival.get(currentStop)) {
        continue;
    }

    List<DijkstraEdge> connections = this.scheduleMap.get(currentStop);
          if (connections != null) {
              for (DijkstraEdge conn : connections) {
                if(!conn.isWalk()){
                    if (conn.getDepartureTime() >= currentArrivalTime) {
                      int candidateArrival = conn.getArrivalTime(); // arrival time if you take this bus
                      //if (conn.getDestId() == 1040117){
                      //  System.out.println("I am a bus " + conn.getArrivalTime() + "  " + conn.getSourceId() + "  " + conn.getDepartureTime());
                      //}
                      if (candidateArrival < earliestArrival.get(conn.getDestId())) {
                        earliestArrival.put(conn.getDestId(), candidateArrival);
                        queue.offer(new Stop(conn.getDestId(), String.valueOf(candidateArrival)));

                        stopArrivalEdgeMap_temp.put(conn.getDestId(), conn);
                      }
                    }
                } else {
                //    System.out.println("walking edge curent stop="+ conn.getSourceId()+ "target="+ conn.getDestId()+ "travelTime" + conn.getTravelTime());
                    int candidateArrival = currentArrivalTime + conn.getTravelTime();
                //dubugging, ignore
                  /*   if (conn.getDestId() == 1040117){
                        System.out.println(candidateArrival + "  " + conn.getSourceId() + "  " + currentArrivalTime);
                    }*/
                    if(candidateArrival< earliestArrival.get(conn.getDestId())){
                        earliestArrival.put(conn.getDestId(), candidateArrival);
                        queue.offer(new Stop(conn.getDestId(), String.valueOf(candidateArrival)));    

                        stopArrivalEdgeMap_temp.put(conn.getDestId(), conn);
                    }
                }
              }
          }
      }
      stopArrivalEdgeMap= stopArrivalEdgeMap_temp;
      return earliestArrival;
  }

  public List<DijkstraEdge> retracePathDijkstra(){
    List <DijkstraEdge> path= new ArrayList<>();
    String currentId= "Destination";

    while (true){
      if (currentId.equals("Start")){
        break;
      }
      DijkstraEdge tempPath= stopArrivalEdgeMap.get(currentId);
      path.add(tempPath);

      currentId= tempPath.getSourceId();
    }

    return path;
  }

  public static List<String> getReachableStops(Map<String, Integer> earliestArrival, int startTime, int timeLimit) {
      List<String> reachable = new ArrayList<>();
      for (Map.Entry<String, Integer> entry : earliestArrival.entrySet()) {
          if (entry.getValue() != Integer.MAX_VALUE && (entry.getValue() - startTime) <= timeLimit) {
            reachable.add(entry.getKey());
          }
      }
      return reachable;
    }

  public int printTime(Coordinate start, Coordinate end, int startTime) {
   this.scheduleMap = dijkstraLoader.addStartStop(this.scheduleMap, start);
   this.scheduleMap = dijkstraLoader.addDestinationStop(this.scheduleMap, end);

    Map<String, Integer> earliestArrival = computeEarliestArrivalTimes( "Start", startTime);
    int arrivalTime = earliestArrival.getOrDefault("Destination", Integer.MAX_VALUE);
    if (arrivalTime == Integer.MAX_VALUE) {
        // no route was found considerin the walking limit between stops of 60 min
        return -1;
    }
    return arrivalTime - startTime;
  }

  public DijkstraHeatmap (Coordinate start, int startTime) {

    CoordinateQuery coordinateQuery= new CoordinateQuery();
   this.scheduleMap = dijkstraLoader.addStartStop(this.scheduleMap, start);
  
    Map<String, Integer> earliestArrival = computeEarliestArrivalTimes("Start", startTime);
    this.coordinatesEarliestArrival = new HashMap<>();
    for(Map.Entry<String, Integer> elem : earliestArrival.entrySet()){
      if(elem.getKey().equals("Start")){
        continue;
      }
      double tempLat = coordinateQuery.getCoordinateByStopId(elem.getKey()).getLatitude();
      double tempLon = coordinateQuery.getCoordinateByStopId(elem.getKey()).getLongitude();
      GeoPosition tempGeo = new GeoPosition(tempLat,tempLon);
      Waypoint tempWaypoint = new DefaultWaypoint(tempGeo); 
      this.coordinatesEarliestArrival.put(tempWaypoint, elem.getValue() - startTime);
    }
  }

  public DijkstraHeatmap(Coordinate start, Coordinate dest, int startTime) { 
    this.scheduleMap = dijkstraLoader.addStartStop(this.scheduleMap, start);
    this.scheduleMap = dijkstraLoader.addDestinationStop(this.scheduleMap, dest);
    computeEarliestArrivalTimes("Start", startTime);
  }

  public Route getRoute( List<DijkstraEdge> dijkstraRoute, int arrival_time, Coordinate startCoord, Coordinate destCoord, int startTime) {
    CoordinateQuery coordinateQuery = new CoordinateQuery();
    
    if (dijkstraRoute == null || dijkstraRoute.isEmpty()) {
      return new Route(Collections.emptyList(), 0);
    }
    // I chekced on stack and it says we can use Collections.reverse() without clone()
    Collections.reverse(dijkstraRoute);

    int currentTime = startTime;
    List<Node> nodePath = new LinkedList<>();

    Node startNode = new Node(startCoord, startTime);
    nodePath.add(startNode);
    
    for (DijkstraEdge edge : dijkstraRoute) {
      String destId = edge.getDestId();

      if (edge.isWalk()) {
        int travel = edge.getTravelTime();
        currentTime += travel;
        Coordinate nextCoord;
        
        if (destId.equals("Destination")) {
          // for the final walk to dest we use the destCoord that has as id "Destination" and we always make it a walking edge!
          nextCoord = destCoord;
        } else {
          nextCoord = coordinateQuery.getCoordinateByStopId(destId);
        }
        
        Node walkNode = new Node(nextCoord, currentTime);
        nodePath.add(walkNode);
      }
      else {
        int depart = edge.getDepartureTime();
        int arrive = edge.getArrivalTime();
        int travel = arrive - depart;
        currentTime += travel;
        
        Node rideNode = new Node(destId, edge.getRouteId(), currentTime);
        nodePath.add(rideNode);
      }
    }
    return new Route(nodePath, arrival_time);
} 
    public static void main(String[] args) throws CsvValidationException {
      int startTime = 736;
      RoutingEngine engine = new RoutingEngine();
      engine.loadDatabase("src/main/resources/hsl.zip");
      DijkstraHeatmap hm= new DijkstraHeatmap(new Coordinate(60.301432,24.9670729),startTime);
      System.out.println("it took a total time of : "+ hm.printTime(new Coordinate(60.301432,24.9670729), new Coordinate(60.1520068, 24.9258908), startTime));
      List<DijkstraEdge> finalpath = hm.retracePathDijkstra();

      //ignore, for debugging:
     /*  Route route = hm.getRoute(finalpath, hm.printTime(new Coordinate(60.301432,24.9670729), new Coordinate(60.1520068, 24.9258908), startTime),new Coordinate(60.301432,24.9670729), new Coordinate(60.1520068, 24.9258908), startTime);

      List<Node> nodePath = route.getPath();
      System.out.println("what will gui see");
      for (int i = 0; i < nodePath.size(); i++) {
          Node n = nodePath.get(i);
          Coordinate c = n.getCoordinate();
          System.out.printf(
              "  [%02d] Lat=%.7f  Lon=%.7f   Time=%s   Mode=%s\n",
              i,
              c.getLatitude(),
              c.getLongitude(),
              n.getDateTime(),
              n.getTransportType()
          );
        }
  */  
  /*  for(DijkstraEdge edge: finalpath){
       System.out.println("Stop IDs along the path:");
        System.out.println("From stop " + edge.getSourceId() + " to stop " + edge.getDestId() +
        (edge.isWalk() ? " (walk)" : " (transport)") +
        ", travel time: " + (edge.isWalk() ? edge.getTravelTime() : edge.getArrivalTime()));
  }*/
  }
}
