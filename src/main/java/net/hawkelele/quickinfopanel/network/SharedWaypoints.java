package net.hawkelele.quickinfopanel.network;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.Constants;
import net.hawkelele.quickinfopanel.data.Waypoint;
import net.hawkelele.quickinfopanel.data.WaypointStore;
import net.hawkelele.quickinfopanel.services.Coordinates;
import net.minecraft.ChatFormatting;

import java.util.ArrayList;
import java.util.List;

public class SharedWaypoints {
    public static final String NONE = "[]";
    public static final String HOST = "";

    // All limits here are to avoid hitting the 1MB packet size limit unexpectedly
    public static final int MAX_LENGTH = 1 << 20;
    // Vanilla rejects bigger payloads sent from a client
    public static final int MAX_UPLOAD_BYTES = 32767;
    private static final int MAX_WAYPOINTS = 200;
    private static final int MAX_NAME_LENGTH = 64;

    public static List<Waypoint> sanitize(String json) {
        List<Waypoint> sanitized = new ArrayList<>();
        try {
            List<Waypoint> waypoints = WaypointStore.parse(json);
            for (Waypoint waypoint : waypoints.subList(0, Math.min(waypoints.size(), MAX_WAYPOINTS))) {
                String name = ChatFormatting.stripFormatting(waypoint.name != null ? waypoint.name : "");
                waypoint.name = name.length() > MAX_NAME_LENGTH ? name.substring(0, MAX_NAME_LENGTH) : name;
                if (waypoint.dimension == null) {
                    waypoint.dimension = Coordinates.OVERWORLD;
                }
                sanitized.add(waypoint);
            }
        } catch (Exception exception) {
            Constants.LOG.warn("Ignoring shared waypoints that aren't valid JSON: {}", exception.getMessage());
        }
        return sanitized;
    }
}
//?}
