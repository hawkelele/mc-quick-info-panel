package net.hawkelele.quickinfopanel.services.waypoints;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.services.Coordinates;
import net.minecraft.core.BlockPos;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class DeathMarker {
    public static final UUID ID = UUID.nameUUIDFromBytes("quickinfopanel:death".getBytes(StandardCharsets.UTF_8));
    private static final int REACH_DISTANCE = 4;
    private static final int COLOR = 0xFFFFFF;

    public static boolean reached(BlockPos player, BlockPos death) {
        return player.distSqr(death) <= REACH_DISTANCE * REACH_DISTANCE;
    }

    public static WaypointMarkers.Marker marker(BlockPos death, String deathDimension, String currentDimension) {
        BlockPos pos = Coordinates.convert(death, deathDimension, currentDimension);
        if (pos == null) {
            return null;
        }
        int alpha = deathDimension.equals(currentDimension) ? 0xFF : WaypointMarkers.CONVERTED_ALPHA;
        return new WaypointMarkers.Marker(ID, pos, (alpha << 24) | COLOR, true);
    }

    public static String key(String dimension, BlockPos pos) {
        return dimension + " " + pos.getX() + " " + pos.getY() + " " + pos.getZ();
    }
}
//?}
