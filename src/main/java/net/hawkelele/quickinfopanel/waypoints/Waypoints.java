package net.hawkelele.quickinfopanel.waypoints;

import net.minecraft.client.Minecraft;
//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.config.Config;
import net.minecraft.client.waypoints.ClientWaypointManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.waypoints.TrackedWaypoint;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
//?}

public class Waypoints {
    //? if >=1.21.6 {
    private static final List<TrackedWaypoint> TRACKED = new ArrayList<>();
    //?}

    public static void refresh(Minecraft minecraft) {
        //? if >=1.21.6 {
        if (minecraft.getConnection() == null) {
            return;
        }

        ClientWaypointManager manager = minecraft.getConnection().getWaypointManager();
        for (TrackedWaypoint waypoint : TRACKED) {
            manager.untrackWaypoint(waypoint);
        }
        TRACKED.clear();

        if (!Config.read().enableWaypoints || minecraft.level == null) {
            return;
        }

        String dimension = dimension(minecraft);
        for (Waypoint waypoint : WaypointStore.load(minecraft)) {
            if (!waypoint.visible || !dimension.equals(waypoint.dimension)) {
                continue;
            }

            net.minecraft.world.waypoints.Waypoint.Icon icon = new net.minecraft.world.waypoints.Waypoint.Icon();
            icon.color = color(waypoint.color);
            TrackedWaypoint tracked = TrackedWaypoint.setPosition(waypoint.uuid(), icon, new BlockPos(waypoint.x, waypoint.y, waypoint.z));
            manager.trackWaypoint(tracked);
            TRACKED.add(tracked);
        }
        //?}
    }

    //? if >=1.21.6 {
    public static Waypoint add(Minecraft minecraft, String name, BlockPos pos) {
        if (minecraft.level == null || !WaypointStore.isAvailable(minecraft)) {
            return null;
        }

        List<Waypoint> waypoints = WaypointStore.load(minecraft);
        Waypoint waypoint = new Waypoint();
        waypoint.id = UUID.randomUUID().toString();
        waypoint.name = name != null ? name : "Waypoint " + (waypoints.size() + 1);
        waypoint.x = pos.getX();
        waypoint.y = pos.getY();
        waypoint.z = pos.getZ();
        waypoint.dimension = dimension(minecraft);
        waypoint.created = System.currentTimeMillis();
        waypoints.add(waypoint);
        WaypointStore.save(minecraft, waypoints);
        refresh(minecraft);
        return waypoint;
    }

    public static void update(Minecraft minecraft, Waypoint waypoint) {
        List<Waypoint> waypoints = WaypointStore.load(minecraft);
        waypoints.replaceAll(existing -> existing.id.equals(waypoint.id) ? waypoint : existing);
        WaypointStore.save(minecraft, waypoints);
        refresh(minecraft);
    }

    public static void remove(Minecraft minecraft, Waypoint waypoint) {
        List<Waypoint> waypoints = WaypointStore.load(minecraft);
        waypoints.removeIf(existing -> existing.id.equals(waypoint.id));
        WaypointStore.save(minecraft, waypoints);
        refresh(minecraft);
    }

    public static List<String> dimensions(Minecraft minecraft) {
        List<String> dimensions = new ArrayList<>();
        if (minecraft.getConnection() != null) {
            //? if >=1.21.11 {
            minecraft.getConnection().levels().forEach(key -> dimensions.add(key.identifier().toString()));
            //?} else {
            /*minecraft.getConnection().levels().forEach(key -> dimensions.add(key.location().toString()));
            *///?}
        }
        dimensions.sort(null);
        return dimensions;
    }

    private static String dimension(Minecraft minecraft) {
        //? if >=1.21.11 {
        return minecraft.level.dimension().identifier().toString();
        //?} else {
        /*return minecraft.level.dimension().location().toString();
        *///?}
    }

    private static Optional<Integer> color(String hex) {
        if (hex == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(Integer.parseInt(hex.startsWith("#") ? hex.substring(1) : hex, 16));
        } catch (NumberFormatException exception) {
            return Optional.empty();
        }
    }
    //?}
}
