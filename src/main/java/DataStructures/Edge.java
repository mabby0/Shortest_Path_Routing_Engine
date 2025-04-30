package DataStructures;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Edge {
    private Node source;
    private Node dest;
    private double weight;
    private String type;

    public Edge(Node source, Node dest, double weight, String type){
        this.source = source;
        this.dest = dest;
        this.weight = weight;
        this.type = type;
    }

    //        if (!this.transportType.equals("w")) {
    //            Node walkingAlt = this;
    //            walkingAlt.setTransportType("w");
    //            neighbors.add(walkingAlt);
    //        }
    //        if(this.transportType.equals("w")){
    //            //query for stops close by (we need something to check longitudes and latitudes)
    //            //iterate through the query and do the check, if yes we add to the neighbours
    //            List<Stop> queriedStops = new List<Stop>();
    //            for (Stop queriedStop : queriedStops){
    //                if (rCal.checkIfWalkable(this.coordinate, queriedStop.getStopCoordinate())){
    //                    //I've added random stuff here, for the tripId and time, this needs to be queried as well
    //
    //                    neighbors.add(new Node(queriedStop.getStopId(), this.tripId, this.time ));
    //                }
    //            }
    //
    //        }
}
