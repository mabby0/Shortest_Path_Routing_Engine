package UI.Components;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class DirectionsWindow {
    private String directionsTitle = "GET DIRECTIONS";
    private static final String FONT_FAMILY = "Raleway";
    private static final int FONT_SIZE = 20;


    public DirectionsWindow(){}
    
    public VBox createLeftDirectionsWindow(){
        Label getDirectionsTitle = new Label (directionsTitle);
        getDirectionsTitle.setFont(new Font(FONT_FAMILY, FONT_SIZE));
        getDirectionsTitle.setTextFill(Color.WHITE);
        
        TextField startField = createTextField("Start");
        TextField endField = createTextField("End");  
        
        ComboBox<String> timeOptions = new ComboBox<>();
        timeOptions.getItems().addAll("Leave now", "Leave at ...", "Arrive at ...");
        timeOptions.setValue("Leave now");

        Button goButton = new Button ("Go");

        VBox directionsBox = new VBox (10, getDirectionsTitle, startField, endField, timeOptions, goButton);
        directionsBox.setPadding( new Insets(40,20,20,40));
        directionsBox.setPrefWidth(250);
        return directionsBox;
    }
    private TextField createTextField(String title){
        TextField textField =  new TextField();
        textField.setPromptText(title);
        return textField;
    }
}
