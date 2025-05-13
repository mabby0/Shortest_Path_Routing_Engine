package Backend.Algorithms;

import java.util.*;
import DataStructures.*;
import Database.Queries.*;
import Helper.Calculator.*;

import lombok.Getter;

public class AStar2 {
    private Node startingNode;
    private Node destinationNode;
    private int startTime;
    private PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingInt(Node::getFCost));
    private List<Node> closed = new ArrayList<>();
    private List<Node> path;
}
