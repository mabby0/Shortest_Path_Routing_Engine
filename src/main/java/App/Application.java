package App;


import java.io.IOException;
import java.sql.Connection;

import Backend.*;
import UI.*;
import Helper.*;
import Helper.DataStructures.Heatmap;
import Helper.DataStructures.Route;
import Request.*;

public class Application {
    private MainPage mainPage;
    private Engine engine;

    public Application() {
        this.engine = new Engine();
        try {
            engine.run();
        } catch (IOException e) {
            System.err.println("Engine crashed " + e);
        }
    }

    public Route sendRouteRequest(RouteRequest request) {
        // Stub method
        return null;
    }

    public Heatmap sendHeatmapRequest(HeatmapRequest request) {
        // Stub method
        return null;
    }

    public Connection sendLoadGtfsRequest(GtfsRequest request) {
        // Stub method
        return null;
    }

    public static void main(String[] args) {
        new Application();
    }
}