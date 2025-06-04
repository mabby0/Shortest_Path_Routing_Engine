package Backend.Algorithms;
import java.util.*;

import org.jxmapviewer.viewer.*;
import DataStructures.*;
import Database.DijkstraLoader;
import Database.Queries.CoordinateQuery;

  public class DijkstraHeatmap{
    public Map<Waypoint, Integer> coordinatesEarliestArrival;
    DijkstraLoader dijkstraLoader = new DijkstraLoader();
    Map<String, List<DijkstraEdge>> scheduleMap= dijkstraLoader.DKSloader();

    public static List<String> getReachableStops(Map<String, Integer> earliestArrival, int startTime, int timeLimit) {
        List<String> reachable = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : earliestArrival.entrySet()) {
            if (entry.getValue() != Integer.MAX_VALUE && (entry.getValue() - startTime) <= timeLimit) {
              reachable.add(entry.getKey());
            }
        }
        return reachable;
    }

    public DijkstraHeatmap (Coordinate start, int startTime) {
      CoordinateQuery coordinateQuery= new CoordinateQuery();
      this.scheduleMap = dijkstraLoader.addStartStop(this.scheduleMap, start);
      DijkstraAlgorithm alg= new DijkstraAlgorithm(start, startTime);
    
      Map<String, Integer> earliestArrival = alg.computeEarliestArrivalTimes("Start", startTime);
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
}
