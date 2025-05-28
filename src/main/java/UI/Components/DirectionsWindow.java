package UI.Components;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.painter.CompoundPainter;
import org.jxmapviewer.viewer.GeoPosition;

import UI.Components.Helper.HeatmapPainter;
import UI.Components.Helper.RoutePainter;
import UI.Components.Helper.WaypointManager;
import UI.Window.WindowManager;
import Backend.RoutingEngine;
import Backend.Algorithms.Heatmap;
import javafx.scene.control.TextArea;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jxmapviewer.painter.Painter;
import DataStructures.Coordinate;
import DataStructures.Node;
import DataStructures.Route;
import Helper.Polygon.GridPolygonGenerator;
import Helper.Polygon.HelsinkiPolygonMap;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;


public class DirectionsWindow {
    private String directionsTitle = "GET DIRECTIONS";
    private static final String FONT_FAMILY = "Raleway";
    private static final int FONT_SIZE = 20;
    private TextField startField;
    private TextField endField;
    private ComboBox<String> timeOptions;
    private ComboBox<Integer> hours;
    private ComboBox<Integer> minutes;
    private Label colon;
    private VBox directionsBox;
    private Button goButton;
    private Button resetButton;
    private Button heatmapButton;
    private RoutePainter routePainter;
    private TextField activeField = null; //Track which field is active
    private WaypointManager waypointManager;
    private TextArea routeInformation;
    private WindowManager windowManager;
    private HeatmapPainter heatmapPainter;
    private Map<Coordinate, Integer> heatmapData = new HashMap<>(); 
    
    public DirectionsWindow(){}

    public void setWaypointManager(WaypointManager waypointManager){
        this.waypointManager = waypointManager;
        this.routePainter = new RoutePainter();
        waypointManager.setRoutePainter(routePainter);
    }

    public void setWindowManager(WindowManager windowManager) {
        this.windowManager = windowManager;
    }


    public VBox createLeftDirectionsWindow(){
        HBox directionsHeader = createHeader(directionsTitle);

        startField = createTextField("Start");
        endField = createTextField("End");  
        
        timeOptions = new ComboBox<>();
        timeOptions.getItems().addAll("Leave now", "Leave at ...", "Arrive at ...");
        timeOptions.setValue("Leave now");
        timeOptions.setStyle(UI.Components.Styles.UIStyles.TIMEOPTIONSTYLE);
        timeOptions.setPrefWidth(120);
            
            hours = new ComboBox<>();
            for(int i = 00; i<24; i++){
            hours.getItems().add(i);
            }
            hours.setStyle(UI.Components.Styles.UIStyles.HOURMINUTESTYLE);
            hours.setPrefWidth(25);

            colon = new Label();
            colon.setText(":");


            minutes = new ComboBox<>();
            for(int j = 0; j<60; j++){
                minutes.getItems().add(j);
            }
            minutes.setStyle(UI.Components.Styles.UIStyles.HOURMINUTESTYLE);
            minutes.setPrefWidth(25);
          
            HBox hourMinBox = new HBox( 3, timeOptions, hours, colon, minutes);
            hourMinBox.setAlignment(Pos.CENTER_LEFT);
            hours.setVisible(false);
            minutes.setVisible(false);
            colon.setVisible(false);
            
        timeOptions.setOnAction(e -> {
            String selection = timeOptions.getValue();
            boolean show = selection.equals("Leave at ...") || selection.equals("Arrive at ..."); 
                hours.setVisible(show);
                minutes.setVisible(show);
                colon.setVisible(show);
        });



        goButton = new Button ("Go");
        resetButton = new Button ("Reset");
        goButton.setStyle(UI.Components.Styles.UIStyles.BUTTONSTYLE);
        goButton.setPrefWidth(80);
        resetButton.setStyle(UI.Components.Styles.UIStyles.BUTTONSTYLE);
        resetButton.setPrefWidth(80);

        heatmapButton = new Button("Heatmap");
        heatmapButton.setStyle(UI.Components.Styles.UIStyles.BUTTONSTYLE);
        heatmapButton.setPrefWidth(80);
        
        directionsBox = new VBox (10, startField, endField, hourMinBox, goButton, heatmapButton, resetButton);
        directionsBox.setStyle("-fx-background-color: white;");
        directionsBox.setPadding( new Insets(20,20,20,20));
        directionsBox.setPrefWidth(250);

        resetButton.setOnAction(e -> {
            resetMap();
        });
        
        routeInformation = new TextArea();
        routeInformation.setEditable(false);
        routeInformation.setWrapText(true);
        routeInformation.setPrefRowCount(20);
        routeInformation.setPrefWidth(250);
        routeInformation.setStyle(UI.Components.Styles.UIStyles.ROUTEINFORMATIONSTYLE);
        routeInformation.setVisible(false);

        heatmapButton.setOnAction(event -> {
            removeComponents();
            int gridSize = 4; // get user input instead of hardcoding. Need to add a field or think of something
            List<Coordinate> helsinkiSquare = HelsinkiPolygonMap.getSquare();
            List<Coordinate> gridCells = new GridPolygonGenerator().generateGridPoints(helsinkiSquare, gridSize);
            
            Coordinate startCoordinate = stringToCoordinate(startField.getText());
            Node originNode = new Node(startCoordinate, 600); // do the same as we do for the route for the time
            
            Heatmap heatmap = new Heatmap(gridCells, originNode);
            heatmapData = heatmap.calculateHeatmap();
            
            heatmapPainter = new HeatmapPainter(gridCells, heatmapData, helsinkiSquare.get(0), helsinkiSquare.get(1), gridSize);
            
            CompoundPainter<JXMapViewer> painter = new CompoundPainter<>();
            List<Painter<JXMapViewer>> painters = new ArrayList<>();
            painters.add(routePainter);
            painters.add(waypointManager.getPainter());
            painters.add(heatmapPainter);
            painter.setPainters(painters);
            
            waypointManager.getMapViewer().setOverlayPainter(painter);
            waypointManager.updateMap();

        });

        goButton.setOnAction(event -> {

            if(startField.getText().isEmpty() || endField.getText().isEmpty()){
                showError("Please fill in both start and end coordinates.", "Input Error");
                return;
            }
            
            removeComponents();

            Coordinate startCoordinate = stringToCoordinate(startField.getText());
            Coordinate endCoordinate = stringToCoordinate(endField.getText());

            LocalTime selectedTime = LocalTime.now();

            String selectedOption = timeOptions.getValue();
            if (selectedOption.equals("Leave at ...")){
                int selectedHour = hours.getValue();
                int selectedMinute = minutes.getValue();
                selectedTime = LocalTime.of(selectedHour, selectedMinute);
            }


            RoutingEngine engine = new RoutingEngine();

            Route route = engine.calculateTrip(startCoordinate, endCoordinate, selectedTime.toString());

            StringBuilder routeText = new StringBuilder();
            for (String instruction: route.printRouteGUI()) {
                routeText.append(instruction).append("\n");
            }

            System.out.println(routeText.toString());
            routeInformation.setText(routeText.toString());
            routeInformation.setVisible(true);

            if (waypointManager != null) {
                List<GeoPosition> routePoints = new ArrayList<>();

                GeoPosition startGeo = new GeoPosition(startCoordinate.getLatitude(), startCoordinate.getLongitude());
                routePoints.add(startGeo);
                waypointManager.setStartWaypoint(startGeo);

                for (Node node : route.getPath()) {
                    Coordinate coord = node.getCoordinate();
                    if (coord != null) {
                        GeoPosition geo = new GeoPosition(coord.getLatitude(), coord.getLongitude());
                        routePoints.add(geo);
                        waypointManager.addWaypoint(geo);
                    }
                }
                
                GeoPosition endGeo = new GeoPosition(endCoordinate.getLatitude(), endCoordinate.getLongitude());
                routePoints.add(endGeo);
                waypointManager.setEndWaypoint(endGeo);

                if (!routePoints.isEmpty()) {
                    routePainter.setTrack(routePoints);

                    CompoundPainter<JXMapViewer> painter = new CompoundPainter<>();
                    List<Painter<JXMapViewer>> painters = new ArrayList<>();
                    painters.add(routePainter);  
                    painters.add(waypointManager.getPainter());  
                    painter.setPainters(painters);

                    waypointManager.getMapViewer().setOverlayPainter(painter);
                    waypointManager.updateMap();
                }
            }
        });

        Button returnButton = new Button("Return to Main Menu");
        returnButton.setStyle(UI.Components.Styles.UIStyles.BUTTONSTYLE);
        returnButton.setStyle("-fx-background-color: white;");
        returnButton.setPrefWidth(200);
        returnButton.setOnAction(e -> {
            resetMap();
            windowManager.returnToMainMenu();
        });



        VBox container = new VBox(0);
        container.getChildren().addAll(directionsHeader, directionsBox, routeInformation, new VBox(20, returnButton));

        return container;
    }

    public static Coordinate stringToCoordinate(String coordinateString){
        String[] split = coordinateString.trim().split(", "); 
        double x = Double.parseDouble(split[0]);
        double y = Double.parseDouble(split[1]);
        return new Coordinate(x, y);
    }

    private TextField createTextField(String title){
        TextField textField =  new TextField();
        textField.setPromptText(title);
        textField.setFont(Font.font("Raleway", 10));
        textField.setStyle( "-fx-control-inner-background: rgb(255, 255, 255);" + 
                                    "-fx-text-fill: rgb(132, 132, 132);" + 
                                    "-fx-border-color: rgb(8, 185, 255);" 
        );
        textField.setOnMouseClicked(e -> {
            activeField = textField;
        });

        return textField;
    }

    public HBox createHeader (String header){
        HBox headerBox = new HBox();

        headerBox.setPadding(new Insets (10));
        headerBox.setStyle("-fx-background-color:rgb(126, 137, 218);");
        Label getDirectionsTitle = new Label (directionsTitle);
        getDirectionsTitle.setFont(new Font(FONT_FAMILY, FONT_SIZE));
        getDirectionsTitle.setTextFill(Color.WHITE);
        headerBox.getChildren().add(getDirectionsTitle);

        return headerBox;
    }
    
    private void removeComponents(){
        timeOptions.setVisible(false);
        colon.setVisible(false);   
        goButton.setVisible(false);
        heatmapButton.setVisible(false);
    }

    public void updateWaypoints(GeoPosition start, GeoPosition end){
        VBox content = (VBox) directionsBox.getChildren().get(0);
        content.getChildren().clear();
    
        if (start != null) {
            Label startLabel = new Label(String.format("Start: %.6f, %.6f", 
                start.getLatitude(), start.getLongitude()));
            content.getChildren().add(startLabel);
        }
        
        if (end != null) {
            Label endLabel = new Label(String.format("End: %.6f, %.6f", 
                end.getLatitude(), end.getLongitude()));
            content.getChildren().add(endLabel);
        }
    }
    
    public TextField getActiveField() {
        return activeField;
    }

    public void setCoordinates(GeoPosition position){
        if(activeField == null) return;

        String coords = String.format("%.6f, %.6f", position.getLatitude(), position.getLongitude());
        if(activeField == startField){
            startField.setText(coords);
            waypointManager.setStartWaypoint(position);
        } else if(activeField == endField){
            endField.setText(coords);
            waypointManager.setEndWaypoint(position);
        }

        activeField = null; //Reset active field after use
    }

    private void resetMap(){
        if (waypointManager != null) {
            waypointManager.clearWaypoints();
            waypointManager.clearRoute();
        }

        if (heatmapPainter != null) {
            heatmapPainter.clearHeatmap();

            CompoundPainter<JXMapViewer> painter = new CompoundPainter<>();
            List<Painter<JXMapViewer>> painters = new ArrayList<>();
            painters.add(routePainter);
            painters.add(waypointManager.getPainter());
            painter.setPainters(painters);

            waypointManager.getMapViewer().setOverlayPainter(painter);
            waypointManager.updateMap();
        }

        startField.clear();
        endField.clear();

        activeField = null;

        startField.setVisible(true);
        endField.setVisible(true);
        timeOptions.setVisible(true);
        goButton.setVisible(true);
        directionsBox.setPadding( new Insets(40,20,20,20));
        routeInformation.clear();
        routeInformation.setVisible(false);
        heatmapButton.setVisible(true);
    }

    public static void showError(String message, String title) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}   
