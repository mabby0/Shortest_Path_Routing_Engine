package UI.Window;

import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.layout.Pane;
import UI.Config.UIConfig;
import UI.Style.BackgroundFactory;
import UI.Components.CityDisplay;
import UI.Components.TemperatureDisplay;

public class WindowManager {
    private final Stage stage;
    private final Pane root;
    private Scene scene;
    private final CityDisplay cityDisplay;
    private final TemperatureDisplay temperatureDisplay;

    public WindowManager(Stage stage) {
        this.stage = stage;
        this.root = new Pane();
        this.cityDisplay = new CityDisplay("Helsinki");
        this.temperatureDisplay = new TemperatureDisplay(9.0);
        initializeWindow();
    }

    private void initializeWindow() {
        configureRoot();
        createScene();
        configureStage();
    }

    private void configureRoot() {
        root.setBackground(BackgroundFactory.createGradientBackground());
        root.setPrefSize(UIConfig.WINDOW_WIDTH, UIConfig.WINDOW_HEIGHT);
        root.getChildren().addAll(
            cityDisplay.getDisplay(),
            temperatureDisplay.getDisplay()
        );
    }

    private void createScene() {
        scene = new Scene(root);
    }

    private void configureStage() {
        stage.setTitle(UIConfig.WINDOW_TITLE);
        stage.setScene(scene);
    }

    public void show() {
        stage.show();
    }
}