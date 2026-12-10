package net.hawkelele.quickinfopanel.services.waypoints;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.config.Config;
import net.hawkelele.quickinfopanel.data.Waypoint;
import net.hawkelele.quickinfopanel.data.WaypointStore;
import net.hawkelele.quickinfopanel.network.SharedWaypointsClient;
import net.hawkelele.quickinfopanel.network.SharedWaypointsServer;
import net.hawkelele.quickinfopanel.providers.client.PlayerDimensionProvider;
import net.hawkelele.quickinfopanel.services.Coordinates;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.BiFunction;

import static net.hawkelele.quickinfopanel.gui.utils.ChatUtils.error;
import static net.hawkelele.quickinfopanel.gui.utils.ChatUtils.message;

public class Waypoints {
    public static final int VISIBLE_LIMIT = 16;

    private static final PlayerDimensionProvider dimensionProvider = new PlayerDimensionProvider();

    public static boolean add(Minecraft minecraft, String name, BlockPos pos) {
        if (minecraft.level == null || !WaypointStore.isAvailable(minecraft)) {
            error("Waypoints can't be saved in this world.");
            return false;
        }

        List<Waypoint> waypoints = WaypointStore.load(minecraft);
        Waypoint waypoint = create(waypoints, name, pos);
        waypoints.add(waypoint);
        saveAll(minecraft, waypoints);
        String added = "Added waypoint " + waypoint.name + " at " + waypoint.coordinates();
        message(waypoint.visible ? added : added + " (hidden, " + VISIBLE_LIMIT + " are already shown)");
        return true;
    }

    // Returns false after telling the player why nothing changed
    public static boolean edit(Minecraft minecraft, String name, BiFunction<List<Waypoint>, Waypoint, String> change) {
        List<Waypoint> waypoints = WaypointStore.load(minecraft);
        Waypoint waypoint = waypoints.stream().filter(existing -> name.equalsIgnoreCase(existing.name)).findFirst().orElse(null);
        if (waypoint == null) {
            error("No waypoint named " + name + ".");
            return false;
        }
        String done = change.apply(waypoints, waypoint);
        if (done == null) {
            return false;
        }
        saveAll(minecraft, waypoints);
        message(done);
        return true;
    }

    public static List<Waypoint> importInto(List<Waypoint> waypoints, List<Waypoint> imported) {
        List<Waypoint> added = new ArrayList<>();
        for (Waypoint waypoint : imported) {
            fillDefaults(waypoints, waypoint);
            waypoint.name = uniqueName(waypoints, waypoint.name);
            waypoints.add(waypoint);
            added.add(waypoint);
        }
        return added;
    }

    public static Waypoint create(List<Waypoint> waypoints, String name, BlockPos pos) {
        Waypoint waypoint = new Waypoint();
        waypoint.name = name;
        waypoint.setPosition(pos);
        waypoint.dimension = currentDimension();
        fillDefaults(waypoints, waypoint);
        return waypoint;
    }

    // Before the waypoint is added to the list, so it doesn't count itself
    public static void fillDefaults(List<Waypoint> waypoints, Waypoint waypoint) {
        if (waypoint.id == null || waypoints.stream().anyMatch(existing -> existing.id.equals(waypoint.id))) {
            waypoint.id = UUID.randomUUID().toString();
        }
        if (waypoint.name == null || waypoint.name.isBlank()) {
            waypoint.name = "Waypoint " + (waypoints.size() + 1);
        }
        if (waypoint.dimension == null) {
            waypoint.dimension = Coordinates.OVERWORLD;
        }
        if (waypoint.created == 0) {
            waypoint.created = System.currentTimeMillis();
        }
        waypoint.color = WaypointColors.hex(waypoint.color);
        if (waypoint.color == null) {
            waypoint.color = WaypointColors.forIndex(waypoints.size());
        }
        waypoint.visible = waypoint.visible && shownCount(waypoints) < VISIBLE_LIMIT;
    }

    public static BlockPos parsePosition(Minecraft minecraft, String text) {
        return Coordinates.parse(text, minecraft.player != null ? minecraft.player.blockPosition() : null);
    }

    public static boolean enabled() {
        return Config.read().enableWaypoints;
    }

    public static String currentDimension() {
        return dimensionProvider.getDimension();
    }

    public static void saveAll(Minecraft minecraft, List<Waypoint> waypoints) {
        WaypointStore.save(minecraft, waypoints);
        changed(minecraft);
    }

    public static void changed(Minecraft minecraft) {
        WaypointMarkers.refresh(minecraft);
        SharedWaypointsClient.sendOwn(minecraft);
        SharedWaypointsServer.checkNow();
    }

    public static long shownCount(List<Waypoint> waypoints) {
        return visibleCount(waypoints) + visibleCount(SharedWaypointsClient.received());
    }

    public static long visibleCount(List<Waypoint> waypoints) {
        return waypoints.stream().filter(waypoint -> waypoint.visible).count();
    }

    public static double distanceSquared(Minecraft minecraft, Waypoint waypoint) {
        if (minecraft.player == null || minecraft.level == null) {
            return Double.MAX_VALUE;
        }
        BlockPos pos = Coordinates.convert(waypoint.position(), waypoint.dimension, currentDimension());
        return pos == null ? Double.MAX_VALUE : minecraft.player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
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
