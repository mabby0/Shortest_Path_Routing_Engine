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

    public AStar2(Node startingNode, Node destinationNode, int startTime){
        this.startingNode = startingNode;
        this.destinationNode = destinationNode;
        this.startTime = startTime;

        this.startingNode.setHCost(this.destinationNode);
        this.startingNode.setGCost(0);
        this.startingNode.setFCost(this.startingNode.calculateFCost());
        open.add(this.startingNode);
        calculatePath();
    }

    private void calculatePath() {
        Node current;
        while(!open.isEmpty()){
            current = open.poll();
            closed.add(current);

            if (current.equals(destinationNode)) {
                break;
            }

            closed.add(current);
                                                            //30 minutes after NOW
            for (Node neighbor : current.generateNeighbors(current.getGCost()+startTime+30)){

            }




        }
    }


}


