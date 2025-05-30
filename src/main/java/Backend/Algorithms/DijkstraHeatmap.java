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
                    }
                }
              }
          }
      }
      return earliestArrival;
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
      int timeLimit = 60;
      int startTime = 600;
      RoutingEngine engine = new RoutingEngine();
      engine.loadDatabase("src/main/resources/hsl.zip");
      DijkstraLoader dijkstraLoader= new DijkstraLoader();
      Map<Integer, List<DijkstraEdge>> scheduleMap = dijkstraLoader.DKSloader(new Coordinate(60.1753365, 24.8031078), startTime, timeLimit);
      int startStop = 0;

      Map<Integer, Integer> earliestArrival = computeEarliestArrivalTimes(scheduleMap, startStop, startTime);
      List<Integer> reachableStops = getReachableStops(earliestArrival, startTime, timeLimit);

     // System.out.println("Stops reachable in " + timeLimit + " minutes from " + startTime + ":");
      int i=0;
      for (int stop : reachableStops) {
        //System.out.println(stop + " (arrival at " + earliestArrival.get(stop) + ")");
        if (stop== 1040117){
            System.out.println(" (arrival at " + earliestArrival.get(stop) + ")");
        }
        i++;
  
    }
  }
}
