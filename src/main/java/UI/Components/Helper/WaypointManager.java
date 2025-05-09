package UI.Components.Helper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.WaypointPainter;
import org.jxmapviewer.viewer.Waypoint;

public class WaypointManager {
    private final List<CustomWaypoint> orderedWaypoints;
    private final Set<CustomWaypoint> waypointSet;
    private final WaypointPainter<Waypoint> painter;

    public WaypointManager() {
        this.orderedWaypoints = new ArrayList<>();
        this.waypointSet = new HashSet<>();
        this.painter = new WaypointPainter<>();
    }

    public void addWaypoint(GeoPosition position) {
        CustomWaypoint waypoint = new CustomWaypoint(
            position, 
            CustomWaypoint.WaypointType.ROUTE
        );
        orderedWaypoints.add(waypoint);
        waypointSet.add(waypoint);
        updatePainter();
    }

    public void clearWaypoints() {
        orderedWaypoints.clear();
        waypointSet.clear();
        updatePainter();
    }

    private void updatePainter() {
        painter.setWaypoints(waypointSet);
    }

    public WaypointPainter<Waypoint> getPainter() {
        return painter;
    }

    public boolean hasRoute() {
        return orderedWaypoints.size() >= 2;
    }

    public List<GeoPosition> getRoutePositions() {
        List<GeoPosition> positions = new ArrayList<>();
        for (CustomWaypoint waypoint : orderedWaypoints) {
            positions.add(waypoint.getPosition());
        }
        return positions;
    }
    
    public List<CustomWaypoint> getWaypoints() {
        return new ArrayList<>(orderedWaypoints);
    }
}