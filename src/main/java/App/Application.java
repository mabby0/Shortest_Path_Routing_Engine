package App;

import java.io.IOException;

import Backend.*;
import UI.*;

public class Application {
    private MainPage mainPage;
    private RoutingEngine engine;

    public Application() {
        this.engine = new RoutingEngine();
        try {
            engine.run();
        } catch (IOException e) {
            System.err.println("Engine crashed " + e);
        }
    }

    public static void main(String[] args) {
        new Application();
    }
}