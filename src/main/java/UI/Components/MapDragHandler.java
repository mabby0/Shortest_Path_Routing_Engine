package UI.Components;

import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.GeoPosition;

import java.awt.Rectangle;
import java.awt.geom.Point2D;
import javax.swing.SwingUtilities;

public class MapDragHandler {
    private Point2D dragStart;
    private boolean isDragging;
    private final JXMapViewer mapViewer;

    public MapDragHandler(JXMapViewer mapViewer) {
        this.mapViewer = mapViewer;
        this.isDragging = false;
        this.dragStart = null;
    }

    public void handleMousePressed(MouseEvent event) {
        if (event.getButton() == MouseButton.PRIMARY) {
            dragStart = new Point2D.Double(event.getX(), event.getY());
            isDragging = true;
            System.out.println("Drag started");
            event.consume();
        }
    }

    public void handleMouseDragged(MouseEvent event) {
        if (!isDragging || dragStart == null) {
            return;
        }

        // Calculate drag distance
        double dx = event.getX() - dragStart.getX();
        double dy = event.getY() - dragStart.getY();

        // Get the map's viewport bounds
        Rectangle viewport = mapViewer.getViewportBounds();
        
        // Convert to world coordinates
        Point2D currentCenter = new Point2D.Double(
            viewport.getCenterX(),
            viewport.getCenterY()
        );

        // Apply the drag offset
        currentCenter.setLocation(
            currentCenter.getX() - dx,
            currentCenter.getY() - dy
        );

        // Convert to geo position
        GeoPosition newCenter = mapViewer.getTileFactory().pixelToGeo(
            currentCenter,
            mapViewer.getZoom()
        );

        // Update the map on the Swing EDT
        SwingUtilities.invokeLater(() -> {
            mapViewer.setCenterPosition(newCenter);
            mapViewer.setAddressLocation(newCenter);
            mapViewer.recenterToAddressLocation();
            mapViewer.repaint();
        });

        // Update drag start point
        dragStart = new Point2D.Double(event.getX(), event.getY());
        System.out.println("Map dragged to: " + newCenter);
        event.consume();
    }

    public void handleMouseReleased(MouseEvent event) {
        if (event.getButton() == MouseButton.PRIMARY) {
            isDragging = false;
            dragStart = null;
            System.out.println("Drag ended");
            event.consume();
        }
    }

    public boolean isDragging() {
        return isDragging;
    }
}