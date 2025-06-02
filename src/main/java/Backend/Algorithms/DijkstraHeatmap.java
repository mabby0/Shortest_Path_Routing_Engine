package Backend.Algorithms;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

import org.jxmapviewer.viewer.*;

import Backend.RoutingEngine;
import DataStructures.Coordinate;
import DataStructures.DijkstraEdge;
import DataStructures.Route;
import DataStructures.Stop;
import Database.DijkstraLoader;
import Database.Queries.CoordinateQuery;

  public class DijkstraHeatmap{
    public Map<Waypoint, Integer> coordinatesEarliestArrival;
    private static Map<Integer, DijkstraEdge> stopArrivalEdgeMap; 
     Map<Integer, List<DijkstraEdge>> scheduleMap;

   public Map<Integer, Integer> computeEarliestArrivalTimes(int startStop, int startTime) {

      // all stops mentioned in the schedule
      Set<Integer> allStops = new HashSet<>();
      for (int stop : scheduleMap.keySet()) {
          allStops.add(stop);
          for (DijkstraEdge conn : scheduleMap.get(stop)) {
            allStops.add(conn.getDestId());
        }
    }

      Map<Integer, Integer> earliestArrival = new HashMap<>();
      for (int stop : allStops) {
        earliestArrival.put(stop, Integer.MAX_VALUE);
    }
      earliestArrival.put(startStop, startTime);

      // Priority queue to pick the stop with the smallest current arrival time first
      PriorityQueue<Stop> queue = new PriorityQueue<>();
      Map<Integer, DijkstraEdge> stopArrivalEdgeMap_temp= new HashMap<>() ;
      queue.offer(new Stop(startStop, String.valueOf(startTime)));

      while (!queue.isEmpty()) {
        Stop current = queue.poll();
        int currentStop = current.getStopId();
        int currentArrivalTime = Integer.valueOf(current.getArrivalTime());

      if (currentArrivalTime > earliestArrival.get(currentStop)) {
        continue;
    }

    List<DijkstraEdge> connections = scheduleMap.get(currentStop);
          if (connections != null) {
              for (DijkstraEdge conn : connections) {
                if(!conn.isWalk()){
                    if (conn.getDepartureTime() >= currentArrivalTime) {
                      int candidateArrival = conn.getArrivalTime(); // arrival time if you take this bus
                      if (conn.getDestId() == 1040117){
                      //  System.out.println("I am a bus " + conn.getArrivalTime() + "  " + conn.getSourceId() + "  " + conn.getDepartureTime());
                      }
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

  public static List<DijkstraEdge> retracePathDijkstra(){
    List <DijkstraEdge> path= new ArrayList<>();
    int currentId= -1;

    while (true){
      if (currentId==0){
        break;
      }
      DijkstraEdge tempPath= stopArrivalEdgeMap.get(currentId);
      path.add(tempPath);

      currentId= tempPath.getSourceId();
    }

    return path;
  }

  public static List<Integer> getReachableStops(Map<Integer, Integer> earliestArrival, int startTime, int timeLimit) {
      List<Integer> reachable = new ArrayList<>();
      for (Map.Entry<Integer, Integer> entry : earliestArrival.entrySet()) {
          if (entry.getValue() != Integer.MAX_VALUE && (entry.getValue() - startTime) <= timeLimit) {
            reachable.add(entry.getKey());
          }
      }
      return reachable;
    }

  public int printTime(Coordinate start, Coordinate end, int startTime) {
    DijkstraLoader dijkstraLoader= new DijkstraLoader();
    
    Map<Integer, List<DijkstraEdge>> scheduleMap = dijkstraLoader.DKSloader(); //we assme the user wont want to walk for more than an hour, we can decrease that ofc 
    scheduleMap = dijkstraLoader.addStartStop(scheduleMap, start);
    scheduleMap = dijkstraLoader.addDestinationStop(scheduleMap, end);
    int destStopId = -1;
    
    DijkstraHeatmap dkmìh = new DijkstraHeatmap ();
    Map<Integer, Integer> earliestArrival = computeEarliestArrivalTimes( 0, startTime);
    int arrivalTime = earliestArrival.getOrDefault(destStopId, Integer.MAX_VALUE);
    if (arrivalTime == Integer.MAX_VALUE) {
        // no route was found considerin the walking limit between stops of 60 min
        return -1;
    }
    return arrivalTime - startTime;
  }

  public DijkstraHeatmap (Coordinate start, int startTime) {
    DijkstraLoader dijkstraLoader= new DijkstraLoader();
    CoordinateQuery coordinateQuery= new CoordinateQuery();
    Map<Integer, List<DijkstraEdge>> scheduleMap = dijkstraLoader.DKSloader();
    scheduleMap = dijkstraLoader.addStartStop(scheduleMap, start);
    DijkstraHeatmap dkmìh = new DijkstraHeatmap ();
    Map<Integer, Integer> earliestArrival = computeEarliestArrivalTimes(0, startTime);
    Map<Waypoint, Integer> coordinatesEarliestArrival= new HashMap<>();
    for(Map.Entry<Integer, Integer> elem : earliestArrival.entrySet()){
      if(elem.getKey() == 0){
        continue;
      }
      double tempLat = coordinateQuery.getCoordinateByStopId(elem.getKey()).getLatitude();
      double tempLon = coordinateQuery.getCoordinateByStopId(elem.getKey()).getLongitude();
      GeoPosition tempGeo = new GeoPosition(tempLat,tempLon);
      Waypoint tempWaypoint = new DefaultWaypoint(tempGeo); 
      coordinatesEarliestArrival.put(tempWaypoint, elem.getValue() - startTime);
    }

    this.coordinatesEarliestArrival = coordinatesEarliestArrival;
  }

  public DijkstraHeatmap (){
    DijkstraLoader dijkstraLoader= new DijkstraLoader();
    Map<Integer, List<DijkstraEdge>> scheduleMap = dijkstraLoader.DKSloader();
    this.scheduleMap = scheduleMap;
  }

  //public Route getRoute(){
  //}
    
    public static void main(String[] args) {
      int startTime = 600;
      RoutingEngine engine = new RoutingEngine();
      engine.loadDatabase("src/main/resources/hsl.zip");
      DijkstraHeatmap hm= new DijkstraHeatmap(new Coordinate(60.1571193,24.8578216),startTime);
      System.out.println("it took a total time of : "+ hm.printTime(new Coordinate(60.1571193,24.8578216), new Coordinate(60.2123793,24.9491987), startTime));

      List<DijkstraEdge> finalpath = retracePathDijkstra();

      for(DijkstraEdge edge: finalpath){
       System.out.println("Stop IDs along the path:");
        System.out.println("From stop " + edge.getSourceId() + " to stop " + edge.getDestId() +
        (edge.isWalk() ? " (walk)" : " (transport)") +
        ", travel time: " + (edge.isWalk() ? edge.getTravelTime() : edge.getArrivalTime()));
  }
}
}
