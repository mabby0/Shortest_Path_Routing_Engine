package App;

import java.io.IOException;

import Backend.*;
import UI.*;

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

    public static void main(String[] args) {
        new Application();
    }
}