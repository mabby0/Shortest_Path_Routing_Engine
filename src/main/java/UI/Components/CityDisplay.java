package UI.Components;

import javafx.scene.control.Label;
import javafx.scene.text.Font;
import javafx.scene.paint.Color;

public class CityDisplay {
    private final Label cityLabel;
    private static final String FONT_FAMILY = "Raleway";
    private static final int FONT_SIZE = 70;
    private static final int TOP_PADDING = 40;
    private static final int RIGHT_PADDING = 60;
    private String cityName;

    public CityDisplay(String cityName) {
        this.cityName = cityName;
        this.cityLabel = createCityLabel();
    }

    private Label createCityLabel() {
        Label label = new Label(cityName);
        label.setFont(new Font(FONT_FAMILY, FONT_SIZE));
        label.setTextFill(Color.WHITE);
        // label.setTranslateX(RIGHT_PADDING);  
        // label.setTranslateY(TOP_PADDING);  
        return label;
    }

    public Label getDisplay() {
        return cityLabel;
    }

    public void updateCity(String newCity) {
        this.cityName = newCity;
        cityLabel.setText(newCity);
    }
}