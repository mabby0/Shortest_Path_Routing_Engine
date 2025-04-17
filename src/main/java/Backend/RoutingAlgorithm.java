package Backend;

import DataStructures.*;
import Helper.*;
import Helper.DataStructures.Route;

public interface RoutingAlgorithm {
    public Route calculateRoute(Graph graph);
}
