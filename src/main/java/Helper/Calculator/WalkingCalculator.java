package Helper.Calculator;

import Helper.DataStructures.Coordinate;
import static java.lang.Math.*;

/**
 * Calculator is using the haversine formula -- used for latitude and lonigtude distances.
 *
 */


public class WalkingCalculator {
    private double walkingSpeed = 5; // km/h

    public double calculateTime(Coordinate start, Coordinate end) {

        final double R = 6371; // radius of the earth in KM

        double lat1 = toRadians(start.getLatitude());
        double lat2 = toRadians(end.getLatitude());
        double lon1 = toRadians(start.getLongitude());
        double lon2 = toRadians(end.getLongitude());
        double deltaLat = lat2 - lat1;
        double deltaLon = lon2 - lon1;

        double a = Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2) + Math.cos(lat1) * Math.cos(lat2) * Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        double distance = R * c;
        //System.out.println(distance);
        double time = (distance/ walkingSpeed) * 60;
        return time;
    }

    //public static void main(String[] args) {
    //    System.out.println(new WalkingCalculator().calculateTime(new Coordinate(40.7128,  74.0060 ),new Coordinate(40.7128,  74.0060 )));
    //}
}
