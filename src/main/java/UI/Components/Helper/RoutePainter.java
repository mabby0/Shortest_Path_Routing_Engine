package UI.Components.Helper;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.painter.Painter;

public class RoutePainter implements Painter<JXMapViewer> {
    private List<GeoPosition> track;
    private final Color routeColor = Color.RED;
    private final float routeWidth = 3.0f;

    public RoutePainter() {
        this.track = new ArrayList<>();
    }

    public void setTrack(List<GeoPosition> track) {
        this.track = track;
    }

    @Override
    public void paint(Graphics2D g, JXMapViewer map, int w, int h) {
        g = (Graphics2D) g.create();

        Rectangle rect = map.getViewportBounds();
        g.translate(-rect.x, -rect.y);

        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setStroke(new BasicStroke(routeWidth));
        g.setColor(routeColor);

        // Draw the route
        drawRoute(g, map);

        g.dispose();
    }

    private void drawRoute(Graphics2D g, JXMapViewer map) {
        if (track.size() < 2) return;

        for (int i = 0; i < track.size() - 1; i++) {
            Point2D pt1 = map.getTileFactory().geoToPixel(track.get(i), map.getZoom());
            Point2D pt2 = map.getTileFactory().geoToPixel(track.get(i + 1), map.getZoom());

            g.drawLine((int) pt1.getX(), (int) pt1.getY(), 
                      (int) pt2.getX(), (int) pt2.getY());
        }
    }
}