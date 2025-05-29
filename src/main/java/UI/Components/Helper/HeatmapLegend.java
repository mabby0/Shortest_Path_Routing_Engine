package UI.Components.Helper;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;

public class HeatmapLegend {
    private static final double LEGEND_WIDTH = 250;
    private static final double LEGEND_HEIGHT = 20;
    private static final String FONT_FAMILY = "Raleway";

    public VBox createLegend(){
        Rectangle gradientRect = new Rectangle(LEGEND_WIDTH, LEGEND_HEIGHT);
        gradientRect.setFill(createGradient());

        HBox timeLabels = createTimeLabels();

        Label title = new Label("Travel Time Heatmap");
        title.setFont(Font.font(FONT_FAMILY, 14));

        VBox legendContainer = new VBox(2);
        legendContainer.getChildren().addAll(title, gradientRect, timeLabels);
        legendContainer.setAlignment(Pos.CENTER);
        legendContainer.setPadding(new Insets(5));
        legendContainer.setStyle("-fx-background-color: white;");
        legendContainer.setMaxWidth(LEGEND_WIDTH);

        return legendContainer;
    }

    private LinearGradient createGradient(){
        Stop[] stops = new Stop[]{
            new Stop(0, javafx.scene.paint.Color.GREEN),
            new Stop(0.25, javafx.scene.paint.Color.YELLOW),
            new Stop(0.5, javafx.scene.paint.Color.ORANGE),
            new Stop(1, javafx.scene.paint.Color.RED)
        };
        return new LinearGradient(0, 0, 1, 0, true, null, stops);
    }

    private HBox createTimeLabels(){
        HBox labels = new HBox();
        labels.setAlignment(Pos.CENTER);
        labels.setSpacing(40);

        String[] times = {"0", "30", "60", "90", "120"};
        for (String time : times) {
            Label label = new Label(time);
            label.setFont(Font.font(FONT_FAMILY, 11));
            label.setStyle("-fx-text-fill: rgb(132, 132, 132);");  
            labels.getChildren().add(label);
        }

        return labels;
    }
}
