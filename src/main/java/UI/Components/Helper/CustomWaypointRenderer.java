package UI.Components.Helper;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.WaypointRenderer;
import org.jxmapviewer.viewer.Waypoint;

public class CustomWaypointRenderer implements WaypointRenderer<Waypoint> {
    @Override
    public void paintWaypoint(Graphics2D g, JXMapViewer map, Waypoint waypoint) {
        if (!(waypoint instanceof CustomWaypoint)) return;
        
        CustomWaypoint custom = (CustomWaypoint) waypoint;
        Point2D point = map.getTileFactory().geoToPixel(
            waypoint.getPosition(), map.getZoom());
        
        int x = (int) point.getX();
        int y = (int) point.getY();
        
        Color color;
        switch (custom.getType()) {
            case START:
                color = Color.BLUE;
                break;
            case END:
                color = Color.BLUE;
                break;
            case ROUTE:
            default:
                color = Color.RED;
                break;
        }
        
        g.setColor(color);
        g.fillOval(x - 5, y - 5, 10, 10);
        g.setColor(Color.BLACK);
        g.drawOval(x - 5, y - 5, 10, 10);
    }
}