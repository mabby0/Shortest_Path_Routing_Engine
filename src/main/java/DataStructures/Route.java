package DataStructures;

import java.util.List;

import lombok.Getter;

@Getter
public class Route {
    private List<Node> path;
    private int tripTime;

    public Route(List<Node> path, int tripTime) {
        this.path = path;
        this.tripTime = tripTime;
    }
}
