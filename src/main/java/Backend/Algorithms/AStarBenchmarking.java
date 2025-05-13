package Backend.Algorithms;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.sql.Connection;

import Database.Database;
import DataStructures.*;
import Helper.Calculator.WalkingCalculator;
import lombok.Getter;

/**
 * Benchmraking class for the following cases(returns type of test, runtime, number of NodesNum ):
 * 1. both source and destination on actual bus stops, very far away
 * 2. both source and destination on actual bus stops, medium distance
 * 3. both source and destination on actual bus stops, very close
 * 4. source walking, destination bus-stop
 * 5. source bus-stop, destination walking
 * 6. both walking far apart
 * to add: benchmarking between A star with and without indexes
 * printf:
 * %s= formats a string (in our case, name)
   %d= formats a decimal integer (in our case time)
   %n= adds a newline
 */

public class AStarBenchmarking {
    private static class Test {
        String name;
        Coordinate source;
        Coordinate dest;
        int startTime;
        Test(String name, Coordinate source, Coordinate dest, int startTime) {
            this.name = name;
            this.source = source;
            this.dest = dest;
            this.startTime = startTime;
        }
    
    }

    public static void main(String[] args) {
     Connection connection = Database.getDbConnection("helsinki");

        List<Test> tests = List.of(
            // both source and destination on actual bus stops, very far away (54 min): https://maps.app.goo.gl/YBayFEymaqWpS73d9
            new Test("VeryFarBustStop",
                         new Coordinate(60.194560, 25.030990),
                         new Coordinate(60.156807, 24.911678),
                         462),
            // both source and destination on actual bus stops, medium distance ( 23 min) : https://maps.app.goo.gl/BP4uPuHJRXddSy9c7
            new Test("MediumBustStop",
                         new Coordinate(60.163350, 24.914840),
                         new Coordinate(60.193336, 24.964555),
                         462),
            // both source and destination on actual bus stops, very close ( 1 min): https://maps.app.goo.gl/kUD3agNxuCjLC51R8
            new Test("CloseBustStop",
                         new Coordinate(60.178538, 24.929308),
                         new Coordinate(60.184650, 24.923130),
                         462),
            // source walking, destination bus-stop ( 35 min):from  60.164966, 24.927487, https://maps.app.goo.gl/UsTJc9YdyBaP6TYr9  
            new Test("WalkSource",
                         new Coordinate(60.164966, 24.927487),
                         new Coordinate(60.196616, 24.942090),
                         462),
            // source bus-stop, destination walking (5 min):walking 60.1628799, 24.9177703, https://maps.app.goo.gl/8UCYhrRfsGBA9PDdA
            new Test("BusStopSource",
                         new Coordinate(60.168853, 24.931183),
                         new Coordinate(60.1628799, 24.9177703),
                         462),
            // both walking far apart (1h 17 min): 60.1497287, 24.9238802--- 60.237511, 24.960109, https://maps.app.goo.gl/bFrFdnyDeYf2NiL27
            new Test("VeryFarWalking",
                         new Coordinate(60.1497287, 24.9238802),
                         new Coordinate(60.237511, 24.960109),
                         462)
        );

//csv file creation
        File csvFile= new File("differentPaths.csv");
        PrintWriter out = null;
            try {
                 out= new PrintWriter(csvFile);
            } catch (FileNotFoundException e) {
                System.err.println("Error: the CSV file created is not found: " + csvFile.getAbsolutePath());
                return;
            }
        
        out.println("Test,Time_ms,Path_Length");
        for (Test t : tests) {
            //we get the nodes structure from Astar in this case 
            Node sourceNode = new Node(t.source, t.startTime);
            Node destNode = new Node(t.dest, t.startTime);;

            long t0 = System.nanoTime();
            AStar astar = new AStar(sourceNode, destNode, t.startTime);
            List<Node> path = astar.getPath();
            long elapsedNs = System.nanoTime() - t0;

            long elapsedMs  = TimeUnit.MILLISECONDS.convert(elapsedNs, TimeUnit.NANOSECONDS);
            double elapsedSec = TimeUnit.SECONDS.convert(elapsedNs, TimeUnit.NANOSECONDS);

            //we can also count the path size 
            int NodesNum;
            if (path != null && path.size() > 0) {
                NodesNum = path.size() - 1;
            } else {
                NodesNum = 0;
            }


            out.printf("%s,%d,%.0f,%d%n",
            t.name,
            elapsedMs,
            elapsedSec,
            NodesNum);
        }

        out.close();

    }
}
