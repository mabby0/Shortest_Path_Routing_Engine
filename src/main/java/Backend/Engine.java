package Backend;

import Database.*;

import java.io.*;
import java.sql.Connection;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import com.leastfixedpoint.json.JSONReader;
import com.leastfixedpoint.json.JSONSyntaxError;
import com.leastfixedpoint.json.JSONWriter;

import Backend.Algorithms.AStar;
import DataStructures.Coordinate;
import DataStructures.Node;

public class Engine {
    private JSONReader requestReader = new JSONReader(new InputStreamReader(System.in));
    private JSONWriter<OutputStreamWriter> responseWriter = new JSONWriter<>(new OutputStreamWriter(System.out));
    private GtfsLoader loader;

    public void run() throws IOException {
        System.err.println("Starting");
        while (true) {
            Object json;
            try {
                json = requestReader.read();
            } catch (JSONSyntaxError e) {
                sendError("Bad JSON input");
                break;
            } catch (EOFException e) {
                System.err.println("End of input detected");
                break;
            }

            if (json instanceof Map<?,?>) {
                Map<?,?> request = (Map<?,?>) json;
                if (request.containsKey("ping")) {
                    sendOk(Map.of("pong", request.get("ping")));
                    continue;
                }
                else if (request.containsKey("load")) {
                    loader = new GtfsLoader(request.get("load").toString());
                    Connection connection = loader.loadGtfsFolder();
                    if (connection != null) {
                        sendOk(("loaded"));
                        continue;
                    } else {
                        sendError("File not found");
                        continue;
                    }
                    
                }
            }

            sendError("Bad request");
        }
    }

    public List<Node> calculateTrip(Coordinate startingCoordinate, Coordinate destinationCoordinate, LocalTime startTime){
        int startTimeMinutes = startTime.getMinute();
        Node startingNode = new Node(startingCoordinate, startTimeMinutes);
        Node finalDestinationNode = new Node(destinationCoordinate, LocalTime.MAX);
        AStar aStar = new AStar(startingNode, finalDestinationNode, startTimeMinutes);
        return aStar.getPath();
    }

    private void sendOk(Object value) throws IOException {
        responseWriter.write(Map.of("ok", value));
        responseWriter.getWriter().write('\n');
        responseWriter.getWriter().flush();
    }

    private void sendError(String message) throws IOException {
        responseWriter.write(Map.of("error", message));
        responseWriter.getWriter().write('\n');
        responseWriter.getWriter().flush();
    }
}

