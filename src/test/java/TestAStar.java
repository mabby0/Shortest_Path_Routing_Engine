import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import Backend.Algorithms.AStar;
import DataStructures.Coordinate;
import DataStructures.Node;

public class TestAStar {
    private AStar algorithm;
    private Node startingNode;
    private Node destinationNode;

    @Test
    public void testWalkJourneTime() {
        // 280m in a straight line, should take approximately 4 minutes
        startingNode = new Node(new Coordinate(60.164750, 24.933773), 460);
        destinationNode = new Node(new Coordinate(60.166163, 24.937927), 0);
        algorithm = new AStar(startingNode, destinationNode, 460);
        algorithm.run();
        int fastestTime = algorithm.getFastestTime();

        assertTrue(fastestTime >= 3 && fastestTime <= 5, "Walking time should be close to 4 minutes");
    }

    @Test
    public void testWalkJourneyRoute() {
        List<Node> expectedPath = new ArrayList<>();
        expectedPath.add(startingNode);
        expectedPath.add(destinationNode);

        assertEquals(algorithm.getPath(), algorithm, "List of nodes containing the path are different. For the case when we're walking it should only contain the starting and destination nodes");
    }  
}
