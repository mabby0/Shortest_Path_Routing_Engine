package UI.Components;

import Backend.Engine;

import java.time.LocalTime;

import org.jxmapviewer.viewer.GeoPosition;

import DataStructures.Coordinate;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.Light.Point;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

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

    public DirectionsWindow(){}
    
    public VBox createLeftDirectionsWindow(){
        HBox directionsHeader = createHeader(directionsTitle);

        startField = createTextField("Start Coordinate");
        endField = createTextField("End Coordinate");  
        
        timeOptions = new ComboBox<>();
        timeOptions.getItems().addAll("Leave now", "Leave at ...");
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
            hours.setPrefWidth(40);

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
            minutes.setPrefWidth(40);
          
            HBox hourMinBox = new HBox( 3, timeOptions, hours, colon, minutes);
            hourMinBox.setAlignment(Pos.CENTER_LEFT);
            hours.setVisible(false);
            minutes.setVisible(false);
            colon.setVisible(false);
            
        timeOptions.setOnAction(e -> {
            String selection = timeOptions.getValue();
            boolean show = selection.equals("Leave at ..."); 
                hours.setVisible(show);
                minutes.setVisible(show);
                colon.setVisible(show);
        });



        goButton = new Button ("Go");
        goButton.setStyle( "-fx-background-color: rgb(173, 173, 173);" +    
                            "-fx-text-fill: rgb(9, 9, 9);"
                            );
        goButton.setPrefWidth(80);

        
        directionsBox = new VBox (10, startField, endField, hourMinBox, goButton);
        directionsBox.setStyle("-fx-background-color: white;");
        directionsBox.setPadding( new Insets(40,20,20,20));
        directionsBox.setPrefWidth(250);
        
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


            Engine engine = new Engine();
            engine.calculateTrip(startCoordinate, endCoordinate, selectedTime);

        });
        VBox container = new VBox();
        container.getChildren().addAll(directionsHeader, directionsBox);

        return container;
    }

    private Coordinate stringToCoordinate(String coordinateString){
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
        startField.setVisible(false);
        endField.setVisible(false);
        timeOptions.setVisible(false);
        goButton.setVisible(false);
        hours.setVisible(false);
        minutes.setVisible(false);
        colon.setVisible(false);
        directionsBox.setPadding( new Insets(40,20,260,20));    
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
    
}
