package Helper.Calculator;

import DataStructures.Node;
/**
 * This Class handles calculations for generating radii about nodes
 * Takes an int as a perameter for the size of the radius in terms of time to get to another node from a start point
 */
public class RadCalculator {
    int radius;

    public RadCalculator(int radius) {
        this.radius = radius;
    }

    public boolean checkIfWalkable(Node start, Node end){
        WalkingCalculator wc = new WalkingCalculator();
        double timeToCheck = wc.calculateTime(start.getStop().getStopCoordinate(), end.getStop().getStopCoordinate());
        if (radius < timeToCheck){
            return false;
        }
        else return true;
    }
}
