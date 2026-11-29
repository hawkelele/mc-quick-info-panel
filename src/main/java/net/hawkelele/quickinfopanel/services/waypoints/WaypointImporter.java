package net.hawkelele.quickinfopanel.services.waypoints;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.data.Waypoint;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class WaypointImporter {
    public static List<Waypoint> addTo(List<Waypoint> waypoints, List<Waypoint> imported) {
        List<Waypoint> added = new ArrayList<>();
        for (Waypoint waypoint : imported) {
            if (waypoint.id == null || waypoints.stream().anyMatch(existing -> existing.id.equals(waypoint.id))) {
                waypoint.id = UUID.randomUUID().toString();
            }
            if (waypoint.name == null || waypoint.name.isBlank()) {
                waypoint.name = "Waypoint " + (waypoints.size() + 1);
            }
            waypoint.name = uniqueName(waypoints, waypoint.name);
            if (waypoint.dimension == null) {
                waypoint.dimension = "minecraft:overworld";
            }
            if (waypoint.created == 0) {
                waypoint.created = System.currentTimeMillis();
            }
            waypoint.color = WaypointColors.hex(waypoint.color);
            if (waypoint.color == null) {
                waypoint.color = WaypointColors.forIndex(waypoints.size());
            }
            waypoint.visible = waypoint.visible && Waypoints.shownCount(waypoints) < Waypoints.VISIBLE_LIMIT;
            waypoints.add(waypoint);
            added.add(waypoint);
        }
        return added;
    }

    private static String uniqueName(List<Waypoint> waypoints, String name) {
        String unique = name;
        for (int number = 2; nameTaken(waypoints, unique); number++) {
            unique = name + " (" + number + ")";
        }
        return unique;
    }

    private static boolean nameTaken(List<Waypoint> waypoints, String name) {
        return waypoints.stream().anyMatch(existing -> name.equalsIgnoreCase(existing.name));
    }
}
//?}
