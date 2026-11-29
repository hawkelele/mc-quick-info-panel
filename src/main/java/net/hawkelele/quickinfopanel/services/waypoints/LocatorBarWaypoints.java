package net.hawkelele.quickinfopanel.services.waypoints;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.Constants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.waypoints.ClientWaypointManager;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.waypoints.TrackedWaypoint;
import net.minecraft.world.waypoints.Waypoint;
import net.minecraft.world.waypoints.WaypointStyleAsset;
import net.minecraft.world.waypoints.WaypointStyleAssets;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Shows the markers on the vanilla locator bar, which only exists from 1.21.6
public class LocatorBarWaypoints {
    private static final ResourceKey<WaypointStyleAsset> STYLE = ResourceKey.create(WaypointStyleAssets.ROOT_ID, Constants.id("banner"));
    private static final List<TrackedWaypoint> TRACKED = new ArrayList<>();

    public static void show(Minecraft minecraft, List<WaypointMarkers.Marker> markers) {
        if (minecraft.getConnection() == null) {
            TRACKED.clear();
            return;
        }

        ClientWaypointManager manager = minecraft.getConnection().getWaypointManager();
        TRACKED.forEach(manager::untrackWaypoint);
        TRACKED.clear();
        for (WaypointMarkers.Marker marker : markers) {
            Waypoint.Icon icon = new Waypoint.Icon();
            icon.style = STYLE;
            icon.color = Optional.of(marker.color());
            TrackedWaypoint tracked = TrackedWaypoint.setPosition(marker.id(), icon, new BlockPos(marker.x(), marker.y(), marker.z()));
            manager.trackWaypoint(tracked);
            TRACKED.add(tracked);
        }
    }
}
//?}
