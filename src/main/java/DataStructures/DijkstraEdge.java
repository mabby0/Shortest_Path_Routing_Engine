package DataStructures;
import lombok.Getter;
import lombok.Setter;
@Getter
@Setter

public class DijkstraEdge {
      int sourceId;
      int destId;
      int departureTime;  
      int arrivalTime;    
      String routeId;      
      int stopSequenceSource;
      int stopSequenceTarget;
      int travelTime;
      boolean walk;


      public DijkstraEdge(int sourceId, int destId, int departureTime, int arrivalTime, String routeId, int stopSequenceSource, int stopSequenceTarget) {
          this.sourceId = sourceId;
          this.destId = destId;
          this.departureTime = departureTime;
          this.arrivalTime = arrivalTime;
          this.routeId = routeId;
          this.stopSequenceSource = stopSequenceSource;
          this.stopSequenceTarget = stopSequenceTarget;
          this.walk= false;
      }

       public DijkstraEdge(int sourceId, int destId, int travelTime, int stopSequenceSource, int stopSequenceTarget) {
          this.sourceId = sourceId;
          this.destId = destId;
          this.travelTime= travelTime;
          this.stopSequenceSource = stopSequenceSource;
          this.stopSequenceTarget = stopSequenceTarget;
          this.walk= true;
      }
  }
