package UI.Components.Helper;

import java.util.HashSet;
import java.util.Set;
import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.WaypointPainter;
import org.jxmapviewer.viewer.Waypoint;

public class WaypointManager {
    private final Set<CustomWaypoint> waypoints;
    private final WaypointPainter<Waypoint> painter;
    private CustomWaypoint startWaypoint;
    private CustomWaypoint endWaypoint;

    public WaypointManager(){
        this.waypoints = new HashSet<>();
        this.painter = new WaypointPainter<>();
    }

    public void addWaypoint(GeoPosition position){
        CustomWaypoint waypoint;
        if (startWaypoint == null){
            waypoint = new CustomWaypoint(position, CustomWaypoint.WaypointType.START);
            startWaypoint = waypoint;
        } else if (endWaypoint == null) {
            waypoint = new CustomWaypoint(position, CustomWaypoint.WaypointType.END);
            endWaypoint = waypoint;
        } else {
            return; // maximum 2 waypoints allowd
        }

        waypoints.add(waypoint);
        updatePainter();
    }

    public void clearWaypoints(){
        waypoints.clear();
        startWaypoint = null;
        endWaypoint = null;
        updatePainter();
    }

    private void updatePainter(){
        painter.setWaypoints(new HashSet<>(waypoints));
    }

    public WaypointPainter<Waypoint> getPainter(){
        return painter;
    }

    public boolean hasRoute(){
        return startWaypoint != null && endWaypoint != null;
    }

    public CustomWaypoint getStartWaypoint(){
        return startWaypoint;
    }
    
    public CustomWaypoint getEndWaypoint(){
        return endWaypoint;
    }
}
