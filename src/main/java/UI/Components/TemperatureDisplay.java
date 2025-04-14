package UI.Components;

import javafx.scene.control.Label;
import javafx.scene.text.Font;
import javafx.scene.paint.Color;
import javafx.scene.layout.HBox;
import UI.Config.UIConfig;
import javafx.geometry.Pos;

public class TemperatureDisplay {
    private final HBox container;
    private static final String FONT_FAMILY = "Raleway";
    private static final int FONT_SIZE = 70;  
    private static final int TOP_PADDING = 40;
    private static final int RIGHT_PADDING = 220;
    private double temperature;
    private final WeatherIcon weatherIcon;

    public TemperatureDisplay(double temperature) {
        this.temperature = temperature;
        this.weatherIcon = new WeatherIcon();
        this.container = createTemperatureDisplay();
    }

    private HBox createTemperatureDisplay() {
        HBox box = new HBox(10); 
        box.setAlignment(Pos.CENTER);
        
        Label tempLabel = new Label(String.format("%.0f°", temperature));
        tempLabel.setFont(new Font(FONT_FAMILY, FONT_SIZE));
        tempLabel.setTextFill(Color.WHITE);
        
        box.getChildren().addAll(tempLabel, weatherIcon.getDisplay());
        
        // box.setTranslateX(UIConfig.WINDOW_WIDTH - box.getWidth() - RIGHT_PADDING);
        // box.setTranslateY(TOP_PADDING);
        box.setStyle("-fx-background-color: transparent;");
        
        return box;
    }

    public HBox getDisplay() {
        return container;
    }

    public void updateTemperature(double newTemp) {
        this.temperature = newTemp;
        Label tempLabel = (Label) container.getChildren().get(0);
        tempLabel.setText(String.format("%.0f°", temperature));
    }
}