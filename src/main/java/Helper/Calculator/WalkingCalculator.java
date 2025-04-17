package Helper.Calculator;

import Helper.DataStructures.Coordinate;

public class WalkingCalculator {
    private double walkingSpeed = 5; // km/h

    public double calculateTime(Coordinate start, Coordinate end) {
        // calculate time: time = ∆s * v
        double distance = 5;
        double time = walkingSpeed * distance;
        return time;
    }
}
