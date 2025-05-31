package Backend.Algorithms;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import Backend.RoutingEngine;
import DataStructures.Coordinate;
import DataStructures.DijkstraEdge;
import DataStructures.Stop;
import Database.DijkstraLoader;

  public class DijkstraHeatmap{
     private static Map<Integer, DijkstraEdge> stopArrivalEdgeMap; 

   public static Map<Integer, Integer> computeEarliestArrivalTimes( Map<Integer, List<DijkstraEdge>> scheduleMap, int startStop, int startTime) {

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
    
    public static void main(String[] args) {
      int timeLimit = 120;
      int startTime = 600;
      RoutingEngine engine = new RoutingEngine();
      engine.loadDatabase("src/main/resources/hsl.zip");
      DijkstraLoader dijkstraLoader= new DijkstraLoader();
      Map<Integer, List<DijkstraEdge>> scheduleMap = dijkstraLoader.DKSloader(new Coordinate(60.2046248,24.9636657), startTime, timeLimit);
      scheduleMap= DijkstraLoader.addDestinationStop(scheduleMap, new Coordinate(60.1685074,24.9259689));
      int startStop = 0;

      Map<Integer, Integer> earliestArrival = computeEarliestArrivalTimes(scheduleMap, startStop, startTime);
      List<Integer> reachableStops = getReachableStops(earliestArrival, startTime, timeLimit);

      List<DijkstraEdge> finalpath = retracePathDijkstra();
      int time=0;
      int count= 0;
      for(DijkstraEdge edge: finalpath){
       System.out.println("Stop IDs along the path:");
        System.out.println("From stop " + edge.getSourceId() + " to stop " + edge.getDestId() +
        (edge.isWalk() ? " (walk)" : " (bus)") +
        ", travel time: " + (edge.isWalk() ? edge.getTravelTime() : edge.getArrivalTime()));
        if (count==0){
          time += edge.getTravelTime();
        }
        if (count==1){
          if(!edge.isWalk()){
            time += edge.getArrivalTime() - startTime;
          }
          else{
            time += edge.getTravelTime();
          }
        }
        count++;
      }
      System.out.println(time);

     // System.out.println("Stops reachable in " + timeLimit + " minutes from " + startTime + ":");
      for (int stop : reachableStops) {
        if (stop== -1){
            //System.out.println(" (arrival at " + earliestArrival.get(stop) + ")");
        }  
    }
  }
}
