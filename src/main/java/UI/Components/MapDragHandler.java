package UI.Components;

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
        if (event.isSecondaryButtonDown()) {
            dragStart = new Point2D.Double(event.getX(), event.getY());
            isDragging = true;
            event.consume();
        }
    }

    public void handleMouseDragged(MouseEvent event) {
        if (!isDragging || !event.isSecondaryButtonDown()) {
            return;
        }

        updateMapPosition(event);
        event.consume();
    }

    public void handleMouseReleased(MouseEvent event) {
        if (event.isSecondaryButtonDown()) {
            isDragging = false;
            dragStart = null;
            event.consume();
        }
    }

    private void updateMapPosition(MouseEvent event) {
        double dx = event.getX() - dragStart.getX();
        double dy = event.getY() - dragStart.getY();

        Point2D centerPoint = mapViewer.getTileFactory().geoToPixel(
            mapViewer.getCenterPosition(), 
            mapViewer.getZoom()
        );

        centerPoint.setLocation(
            centerPoint.getX() - dx,
            centerPoint.getY() - dy
        );

        GeoPosition newCenter = mapViewer.getTileFactory().pixelToGeo(
            centerPoint, 
            mapViewer.getZoom()
        );

        mapViewer.setAddressLocation(newCenter);
        dragStart = new Point2D.Double(event.getX(), event.getY());
    }
}