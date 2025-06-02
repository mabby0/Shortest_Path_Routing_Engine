package UI.Components.Helper;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.DefaultWaypoint;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.Waypoint;
import org.jxmapviewer.viewer.WaypointPainter;

import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.util.Map;

// this is purley for changing the colour of the waypoints, had to do this because waypoint painter didn't
// have colour changing points

public class  CustomWaypointPainter extends WaypointPainter<Waypoint> {
    private final Map<Waypoint, Integer> waypoints;

    public CustomWaypointPainter(Map<Waypoint, Integer> waypoints) {
        this.waypoints = waypoints;
    }

    @Override
    protected void doPaint(Graphics2D g, JXMapViewer map, int width, int height) {
        Color color = Color.blue;

        for (Map.Entry<Waypoint, Integer> elem : waypoints.entrySet()) {
            Point2D wpPoint = map.convertGeoPositionToPoint(elem.getKey().getPosition());

            // Convert Point2D to Point
            Point point = new Point((int) wpPoint.getX(), (int) wpPoint.getY());
            
            color = getColor(elem.getValue());

            g.setColor(color);
            g.fill(new Ellipse2D.Double(point.x - 5, point.y - 5, 25, 25));
        }
    }

    private static Color getColor(int value) {
        Color color = Color.black;
    // ill try to get see-thorigh effect through changing just opacity to around 0.3

        if (value < 15){
            Color lightGreen = new Color(0, 204, 51, 40);
            color = lightGreen;
        }
        else if (value < 30){
            Color darkGreen = new Color(0, 153, 0, 30);
            color = darkGreen;
        }
        else if (value < 60){
            Color yellow = new Color(255, 255, 102, 40);
            color = yellow;
        }
        else if (value <90){
            Color orange = new Color(255, 179, 102, 60);
            color = orange;
        }
        else if (value < 120){
            Color red = new Color(255, 102, 102, 60);
            color = red;
        }
        else if (value < 165){
            color = Color.GRAY;
        }

        return color;
    }

    public void clearHeatmap() {
        waypoints.clear();
    }
    
}