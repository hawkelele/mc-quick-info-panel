package net.hawkelele.quickinfopanel.services.waypoints;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.data.Waypoint;
import net.hawkelele.quickinfopanel.data.WaypointStore;
import net.hawkelele.quickinfopanel.network.SharedWaypointsClient;
import net.hawkelele.quickinfopanel.providers.client.PlayerDimensionProvider;
import net.hawkelele.quickinfopanel.services.Coordinates;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

import java.util.List;
import java.util.UUID;

public class Waypoints {
    public static final int VISIBLE_LIMIT = 16;

    private static final PlayerDimensionProvider dimensionProvider = new PlayerDimensionProvider();

    public static Waypoint add(Minecraft minecraft, String name, BlockPos pos) {
        if (minecraft.level == null || !WaypointStore.isAvailable(minecraft)) {
            return null;
        }

        List<Waypoint> waypoints = WaypointStore.load(minecraft);
        Waypoint waypoint = create(waypoints, name, pos);
        waypoints.add(waypoint);
        saveAll(minecraft, waypoints);
        return waypoint;
    }

    public static Waypoint create(List<Waypoint> waypoints, String name, BlockPos pos) {
        Waypoint waypoint = new Waypoint();
        waypoint.id = UUID.randomUUID().toString();
        waypoint.name = name != null ? name : "Waypoint " + (waypoints.size() + 1);
        waypoint.x = pos.getX();
        waypoint.y = pos.getY();
        waypoint.z = pos.getZ();
        waypoint.dimension = dimensionProvider.getDimension();
        waypoint.color = WaypointColors.forIndex(waypoints.size());
        waypoint.visible = shownCount(waypoints) < VISIBLE_LIMIT;
        waypoint.created = System.currentTimeMillis();
        return waypoint;
    }

    public static void update(Minecraft minecraft, Waypoint waypoint) {
        List<Waypoint> waypoints = WaypointStore.load(minecraft);
        waypoints.replaceAll(existing -> existing.id.equals(waypoint.id) ? waypoint : existing);
        saveAll(minecraft, waypoints);
    }

    public static void remove(Minecraft minecraft, Waypoint waypoint) {
        List<Waypoint> waypoints = WaypointStore.load(minecraft);
        waypoints.removeIf(existing -> existing.id.equals(waypoint.id));
        saveAll(minecraft, waypoints);
    }

    public static void saveAll(Minecraft minecraft, List<Waypoint> waypoints) {
        WaypointStore.save(minecraft, waypoints);
        WaypointMarkers.refresh(minecraft);
    }

    public static long shownCount(List<Waypoint> waypoints) {
        return visibleCount(waypoints) + SharedWaypointsClient.shownCount();
    }

    public static long visibleCount(List<Waypoint> waypoints) {
        return waypoints.stream().filter(waypoint -> waypoint.visible).count();
    }

    public static double distanceSquared(Minecraft minecraft, Waypoint waypoint) {
        if (minecraft.player == null || minecraft.level == null) {
            return Double.MAX_VALUE;
        }
        BlockPos pos = Coordinates.convert(waypoint.position(), waypoint.dimension, dimensionProvider.getDimension());
        return pos == null ? Double.MAX_VALUE : minecraft.player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
    }
}
//?}
