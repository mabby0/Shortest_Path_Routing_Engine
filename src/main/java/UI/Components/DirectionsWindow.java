package UI.Components;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.painter.CompoundPainter;
import org.jxmapviewer.viewer.GeoPosition;

import com.opencsv.exceptions.CsvValidationException;

import UI.Components.Helper.RoutePainter;
import UI.Components.Helper.WaypointManager;
import Backend.RoutingEngine;

import javafx.scene.control.TextArea;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.jxmapviewer.painter.Painter;
import DataStructures.Coordinate;
import DataStructures.Node;
import DataStructures.Route;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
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
    private RoutePainter routePainter;
    private TextField activeField = null; //Track which field is active
    private WaypointManager waypointManager;
    private TextArea routeInformation; 
    
    public DirectionsWindow(){}

    public void setWaypointManager(WaypointManager waypointManager){
        this.waypointManager = waypointManager;
        this.routePainter = new RoutePainter();
        waypointManager.setRoutePainter(routePainter);
    }


    public VBox createLeftDirectionsWindow(){
        HBox directionsHeader = createHeader(directionsTitle);

        startField = createTextField("Start");
        endField = createTextField("End");  
        
        timeOptions = new ComboBox<>();
        timeOptions.getItems().addAll("Leave now", "Leave at ...", "Arrive at ...");
        timeOptions.setValue("Leave now");
        timeOptions.setStyle(  "-fx-font-family: 'Raleway';" +  
                             "-fx-font-size: 12px;" +          
                            "-fx-font-weight: bold;" +  
                            "-fx-background-color: white;" +
                             "-fx-control-inner-background: rgb(255, 255, 255);" + 
                                    "-fx-text-fill: rgb(0, 0, 0);"
        );
        timeOptions.setPrefWidth(120);
            
            hours = new ComboBox<>();
            for(int i = 00; i<24; i++){
            hours.getItems().add(i);
            }
            //TODO: make all these same styles in a css doc
            hours.setStyle(  "-fx-font-family: 'Raleway';" +  
            "-fx-font-size: 10px;" +          
           "-fx-font-weight: bold;" +  
           "-fx-background-color: white;" +
            "-fx-control-inner-background: rgb(255, 255, 255);" + 
                   "-fx-text-fill: rgb(0, 0, 0);"
);
            // hours.setPromptText("H");
            hours.setPrefWidth(25);

            colon = new Label();
            colon.setText(":");


            minutes = new ComboBox<>();
            for(int j = 0; j<60; j++){
                minutes.getItems().add(j);
            }
            minutes.setStyle(  "-fx-font-family: 'Raleway';" +  
            "-fx-font-size: 10px;" +          
           "-fx-font-weight: bold;" +  
           "-fx-background-color: white;" +
            "-fx-control-inner-background: rgb(255, 255, 255);" + 
                   "-fx-text-fill: rgb(0, 0, 0);"
);
            // minutes.setPromptText("M");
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
        String buttonStyle = "-fx-background-color: rgb(173, 173, 173);" +    
                            "-fx-text-fill: rgb(9, 9, 9);";
        goButton.setStyle(buttonStyle);
        goButton.setPrefWidth(80);
        resetButton.setStyle(buttonStyle);
        resetButton.setPrefWidth(80);
        
        directionsBox = new VBox (10, startField, endField, hourMinBox, goButton, resetButton);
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
        routeInformation.setStyle("-fx-control-inner-background: rgb(255, 255, 255);" + 
                                    "-fx-text-fill: rgb(132, 132, 132);" + 
                                    "-fx-border-color: rgb(8, 185, 255);"
        );
        routeInformation.setVisible(false);


        goButton.setOnAction(event -> {
            removeComponentsGoButton();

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
            try {
                engine.loadDatabase("src/main/resources/hsl.zip");
            } catch (CsvValidationException e1) {
                // TODO Auto-generated catch block
                e1.printStackTrace();
            }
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


        VBox container = new VBox(0);
        container.getChildren().addAll(directionsHeader, directionsBox, routeInformation);

        return container;
    }

    private Coordinate stringToCoordinate(String coordinateString){
        String[] split = coordinateString.trim().split(",");
        if (split.length == 2) {
            double x = Double.parseDouble(split[0]);
            double y = Double.parseDouble(split[1]);
            return new Coordinate(x, y);
        } else if (split.length == 4) {
            String xCord = String.join(".", List.of(split[0],split[1]));
            String yCord = String.join(".", List.of(split[2],split[3]));
            double x = Double.parseDouble(xCord);
            double y = Double.parseDouble(yCord);
            return new Coordinate(x, y);
        }
        throw new IllegalArgumentException("Inconsistent coordinate format!");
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
    
    private void removeComponentsGoButton(){
        timeOptions.setVisible(false);
        colon.setVisible(false);   
        goButton.setVisible(false);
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
    }
}   
