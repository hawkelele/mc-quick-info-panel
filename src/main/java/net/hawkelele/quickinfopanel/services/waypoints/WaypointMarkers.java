package net.hawkelele.quickinfopanel.services.waypoints;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.config.Config;
import net.hawkelele.quickinfopanel.data.Waypoint;
import net.hawkelele.quickinfopanel.data.WaypointStore;
import net.hawkelele.quickinfopanel.network.SharedWaypointsClient;
import net.hawkelele.quickinfopanel.services.Coordinates;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class WaypointMarkers {
    static final int CONVERTED_ALPHA = 0x50;
    private static String markersDimension;
    private static String deathKey;
    private static String dismissedDeath;
    private static boolean dismissedLoaded = false;
    private static boolean deathShown = false;

    public record Marker(UUID id, BlockPos pos, int color, boolean death) {
    }

    public static void join(Minecraft minecraft) {
        deathKey = null;
        dismissedLoaded = false;
        refresh(minecraft);
    }

    public static void tick(Minecraft minecraft) {
        if (minecraft.level != null && !Waypoints.currentDimension().equals(markersDimension)) {
            refresh(minecraft);
        }
        tickDeath(minecraft);
    }

    public static void refresh(Minecraft minecraft) {
        List<Marker> markers = new ArrayList<>();
        markersDimension = minecraft.level != null ? Waypoints.currentDimension() : null;
        deathShown = false;
        if (Config.read().displayMainPanel && Config.read().enableWaypoints && markersDimension != null) {
            addMarkers(minecraft, markers);
            addDeathMarker(minecraft, markers);
        }
        LocatorBarWaypoints.show(minecraft, markers);
    }

    private static void addDeathMarker(Minecraft minecraft, List<Marker> markers) {
        GlobalPos death = lastDeath(minecraft);
        if (!Config.read().showDeathMarker || death == null) {
            return;
        }
        if (!dismissedLoaded) {
            dismissedDeath = WaypointStore.loadDismissedDeath(minecraft);
            dismissedLoaded = true;
        }
        if (DeathMarker.key(dimension(death), death.pos()).equals(dismissedDeath)) {
            return;
        }
        Marker marker = DeathMarker.marker(death.pos(), dimension(death), markersDimension);
        if (marker != null) {
            markers.add(marker);
            deathShown = true;
        }
    }

    private static void tickDeath(Minecraft minecraft) {
        GlobalPos death = lastDeath(minecraft);
        String key = death != null ? DeathMarker.key(dimension(death), death.pos()) : null;
        if (!Objects.equals(key, deathKey)) {
            deathKey = key;
            refresh(minecraft);
            return;
        }
        if (deathShown && dimension(death).equals(markersDimension) && DeathMarker.reached(minecraft.player.blockPosition(), death.pos())) {
            dismissedDeath = key;
            WaypointStore.saveDismissedDeath(minecraft, key);
            refresh(minecraft);
        }
    }

    private static GlobalPos lastDeath(Minecraft minecraft) {
        return minecraft.player != null ? minecraft.player.getLastDeathLocation().orElse(null) : null;
    }

    private static String dimension(GlobalPos pos) {
        //? if >=1.21.11 {
        return pos.dimension().identifier().toString();
        //?} else {
        /*return pos.dimension().location().toString();
        *///?}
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
                markers.add(new Marker(waypoint.uuid(), pos, converted ? (CONVERTED_ALPHA << 24) | (color & 0xFFFFFF) : color, false));
            }
        }
    }
}
//?}
