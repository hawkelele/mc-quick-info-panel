package net.hawkelele.quickinfopanel.services.waypoints;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.config.Config;
import net.hawkelele.quickinfopanel.data.Waypoint;
import net.hawkelele.quickinfopanel.data.WaypointStore;
import net.hawkelele.quickinfopanel.network.SharedWaypointsClient;
import net.hawkelele.quickinfopanel.providers.client.PlayerDimensionProvider;
import net.hawkelele.quickinfopanel.services.Coordinates;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// What the locator bar shows, rebuilt when waypoints or the dimension change
public class WaypointMarkers {
    private static final int CONVERTED_ALPHA = 0x50;
    private static final PlayerDimensionProvider dimensionProvider = new PlayerDimensionProvider();

    private static final List<Marker> MARKERS = new ArrayList<>();
    private static String markersDimension;

    public record Marker(UUID id, int x, int y, int z, int color) {
    }

    public static List<Marker> markers() {
        return MARKERS;
    }

    public static void tick(Minecraft minecraft) {
        if (minecraft.level != null && !dimensionProvider.getDimension().equals(markersDimension)) {
            refresh(minecraft);
        }
    }

    public static void refresh(Minecraft minecraft) {
        MARKERS.clear();
        markersDimension = minecraft.level != null ? dimensionProvider.getDimension() : null;
        if (Config.read().displayMainPanel && Config.read().enableWaypoints && markersDimension != null) {
            addMarkers(minecraft);
        }
        LocatorBarWaypoints.show(minecraft, MARKERS);
    }

    private static void addMarkers(Minecraft minecraft) {
        List<Waypoint> waypoints = WaypointStore.load(minecraft);
        waypoints.addAll(SharedWaypointsClient.received());
        // Waypoints of the current dimension get the slots first, converted ones fill the rest
        boolean[] passes = Config.read().showConvertedWaypoints ? new boolean[]{false, true} : new boolean[]{false};
        for (boolean converted : passes) {
            for (Waypoint waypoint : waypoints) {
                if (MARKERS.size() >= Waypoints.VISIBLE_LIMIT) {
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
                MARKERS.add(new Marker(waypoint.uuid(), pos.getX(), pos.getY(), pos.getZ(), converted ? (CONVERTED_ALPHA << 24) | (color & 0xFFFFFF) : color));
            }
        }
    }
}
//?}
