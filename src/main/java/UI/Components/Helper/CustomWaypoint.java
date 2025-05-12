package UI.Components.Helper;

import org.jxmapviewer.viewer.DefaultWaypoint;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.Waypoint;

import lombok.Getter;

@Getter
public class CustomWaypoint extends DefaultWaypoint{
    private final WaypointType type;

    public enum WaypointType {
        ROUTE,
        START,
        END
    }

    public CustomWaypoint(GeoPosition coord, WaypointType type) {
        super(coord);
        this.type = type;
    }

    public WaypointType getType() {
        return type;
    }   
}
