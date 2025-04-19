package UI.Components;

import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.GeoPosition;
import java.awt.geom.Point2D;

public class MapDragHandler {
    private Point2D dragStart;
    private boolean isDragging;
    private final JXMapViewer mapViewer;

    public MapDragHandler(JXMapViewer mapViewer) {
        this.mapViewer = mapViewer;
    }

    public void handleMousePressed(MouseEvent event) {
        if (event.getButton() == MouseButton.PRIMARY || event.getButton() == MouseButton.SECONDARY) {
            dragStart = new Point2D.Double(event.getX(), event.getY());
            isDragging = true;
            event.consume();
        }
    }

    public void handleMouseDragged(MouseEvent event) {
        if (!isDragging) {
            return;
        }
        updateMapPosition(event);
        event.consume();
    }

    public void handleMouseReleased(MouseEvent event) {
        isDragging = false;
        dragStart = null;
        event.consume();
    }

    private void updateMapPosition(MouseEvent event) {
        if (dragStart == null) {
            return;
        }

        double dx = dragStart.getX() - event.getX();
        double dy = dragStart.getY() - event.getY();

        Point2D centerPoint = mapViewer.getTileFactory().geoToPixel(
                mapViewer.getCenterPosition(),
                mapViewer.getZoom()
        );

        centerPoint.setLocation(
                centerPoint.getX() + dx,
                centerPoint.getY() + dy
        );

        GeoPosition newCenter = mapViewer.getTileFactory().pixelToGeo(
                centerPoint,
                mapViewer.getZoom()
        );

        mapViewer.setAddressLocation(newCenter);
        mapViewer.repaint();

        dragStart = new Point2D.Double(event.getX(), event.getY());
    }
}