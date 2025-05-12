package UI.Window;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import UI.Config.UIConfig;
import UI.Style.BackgroundFactory;
import UI.Components.CityDisplay;
import UI.Components.DirectionsWindow;
import UI.Components.TemperatureDisplay;
import UI.Components.MapComponent;

public class WindowManager {
    private final Stage stage;
    private final BorderPane root;
    private Scene scene;
    private final CityDisplay cityDisplay;
    private final TemperatureDisplay temperatureDisplay;
    private final DirectionsWindow directionsWindow;
    private final MapComponent mapComponent;

    public WindowManager(Stage stage) {
        this.stage = stage;
        this.root = new BorderPane();
        this.cityDisplay = new CityDisplay("Helsinki");
        this.temperatureDisplay = new TemperatureDisplay(9.0);
        this.directionsWindow= new DirectionsWindow();
        this.mapComponent = new MapComponent();
        initializeWindow();
    }

    private void initializeWindow() {
        configureRoot();
        createScene();
        configureStage();
    }


    private void configureRoot(){
        root.setBackground(BackgroundFactory.createGradientBackground());
        root.setPadding(new Insets(13));
        root.setPrefSize(UIConfig.WINDOW_WIDTH, UIConfig.WINDOW_HEIGHT);

        HBox topBar = new HBox();
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        topBar.setPadding(new Insets(30, 40, 0, 40));
        topBar.getChildren().addAll(cityDisplay.getDisplay(), spacer, temperatureDisplay.getDisplay());


        //for the space between the map and the directions
        VBox leftSide = directionsWindow.createLeftDirectionsWindow();
        BorderPane.setMargin(leftSide, new Insets(0, 20, 0, 0));
        root.setLeft(leftSide);

        directionsWindow.setWaypointManager(mapComponent.getWaypointManager());
        mapComponent.setDirectionsWindow(directionsWindow);
        
        Pane mapContainer = mapComponent.getMapPane();
        mapContainer.setPadding(new Insets(25, 25, 25, 25));
        root.setTop(topBar);
        root.setCenter(mapContainer);

        /*mapComponent.getMapPane().setOnMouseClicked(event -> {
            directionsWindow.updateWaypoints(mapComponent.getStartWaypoint(), mapComponent.getEndWaypoint());
        });*/

        mapComponent.getMapPane().setOnMouseClicked(event -> {
            directionsWindow.updateWaypoints(mapComponent.getStartWaypoint(), mapComponent.getEndWaypoint());
        });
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