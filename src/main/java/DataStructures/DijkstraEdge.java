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


      public DijkstraEdge(int sourceId, int destId, int departureTime, int arrivalTime, String routeId, int stopSequenceSource, int stopSequenceTarget) {
          this.sourceId = sourceId;
          this.destId = destId;
          this.departureTime = departureTime;
          this.arrivalTime = arrivalTime;
          this.routeId = routeId;
          this.stopSequenceSource = stopSequenceSource;
          this.stopSequenceTarget = stopSequenceTarget;
      }
  }
