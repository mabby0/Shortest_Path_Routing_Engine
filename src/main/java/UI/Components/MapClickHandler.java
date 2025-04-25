package UI.Components;

import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.scene.paint.Color;
import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.GeoPosition;
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

public class MapClickHandler {
    private final JXMapViewer mapViewer;
    private final StackPane container;
    private final List<GeoPosition> checkpoints;
    private static final double CHECKPOINT_RADIUS = 5.0;

    public MapClickHandler(JXMapViewer mapViewer, StackPane container){
        this.mapViewer = mapViewer;
        this.container = container;
        this.checkpoints = new ArrayList<>();
    }

    public void handleClick(MouseEvent event) {
        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 1) {
            System.out.println("Click detected at: " + event.getX() + ", " + event.getY());
            
            Point convertedPoint = new Point((int)event.getX(), (int)event.getY());
            
            GeoPosition geoPos = mapViewer.convertPointToGeoPosition(convertedPoint);
            
            checkpoints.add(geoPos);

            Circle checkpoint = createCheckpointMarker();
            checkpoint.setTranslateX(event.getX() - CHECKPOINT_RADIUS);
            checkpoint.setTranslateY(event.getY() - CHECKPOINT_RADIUS);

            container.getChildren().add(checkpoint);
            
            System.out.println("Checkpoint added at coordinates: " + 
                String.format("%.6f", geoPos.getLatitude()) + ", " + 
                String.format("%.6f", geoPos.getLongitude()));
        }
    }

    private Circle createCheckpointMarker() {
        Circle circle = new Circle(CHECKPOINT_RADIUS);
        circle.setFill(Color.RED);
        circle.setStroke(Color.WHITE);
        circle.setStrokeWidth(1.0);
        return circle;
    }

    public List<GeoPosition> getCheckpoints() {
        return new ArrayList<>(checkpoints);
    }

    public void clearCheckpoints() {
        checkpoints.clear();
        container.getChildren().removeIf(node -> node instanceof Circle);
    }
}
