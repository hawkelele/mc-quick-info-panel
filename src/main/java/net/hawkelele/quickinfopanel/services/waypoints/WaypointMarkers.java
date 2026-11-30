package net.hawkelele.quickinfopanel.services.waypoints;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.config.Config;
import net.hawkelele.quickinfopanel.data.Waypoint;
import net.hawkelele.quickinfopanel.data.WaypointStore;
import net.hawkelele.quickinfopanel.network.SharedWaypointsClient;
import net.hawkelele.quickinfopanel.services.Coordinates;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class WaypointMarkers {
    private static final int CONVERTED_ALPHA = 0x50;
    private static String markersDimension;

    public record Marker(UUID id, BlockPos pos, int color) {
    }

    public static void tick(Minecraft minecraft) {
        if (minecraft.level != null && !Waypoints.currentDimension().equals(markersDimension)) {
            refresh(minecraft);
        }
    }

    public static void refresh(Minecraft minecraft) {
        List<Marker> markers = new ArrayList<>();
        markersDimension = minecraft.level != null ? Waypoints.currentDimension() : null;
        if (Config.read().displayMainPanel && Config.read().enableWaypoints && markersDimension != null) {
            addMarkers(minecraft, markers);
        }
        LocatorBarWaypoints.show(minecraft, markers);
    }

    private static void addMarkers(Minecraft minecraft, List<Marker> markers) {
        List<Waypoint> waypoints = WaypointStore.load(minecraft);
        waypoints.addAll(SharedWaypointsClient.received());

        boolean[] passes = Config.read().showConvertedWaypoints ? new boolean[]{false, true} : new boolean[]{false};
        for (boolean converted : passes) {
            for (Waypoint waypoint : waypoints) {
                if (markers.size() >= Waypoints.VISIBLE_LIMIT) {
                    return;
                }
                if (!waypoint.visible || converted == markersDimension.equals(waypoint.dimension)) {
                    continue;
                }
                BlockPos pos = Coordinates.convert(waypoint.position(), waypoint.dimension, markersDimension);
                if (pos == null) {
                    continue;
                }

                int color = WaypointColors.argb(waypoint);
                markers.add(new Marker(waypoint.uuid(), pos, converted ? (CONVERTED_ALPHA << 24) | (color & 0xFFFFFF) : color));
            }
        }
    }
}
//?}
