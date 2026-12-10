package hawkelele.quickinfopanel.services.waypoints;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.services.Coordinates;
import net.hawkelele.quickinfopanel.services.waypoints.DeathMarker;
import net.hawkelele.quickinfopanel.services.waypoints.WaypointMarkers;
import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class DeathMarkerTest {
    private static final String END = "minecraft:the_end";

    @Test
    void testReached() {
        Assertions.assertTrue(DeathMarker.reached(new BlockPos(0, 0, 0), new BlockPos(4, 0, 0)));
        Assertions.assertTrue(DeathMarker.reached(new BlockPos(0, 0, 0), new BlockPos(2, 2, 2)));
        Assertions.assertFalse(DeathMarker.reached(new BlockPos(0, 0, 0), new BlockPos(4, 1, 0)));
    }

    @Test
    void testMarkerInDeathDimension() {
        WaypointMarkers.Marker marker = DeathMarker.marker(new BlockPos(10, 64, 10), Coordinates.OVERWORLD, Coordinates.OVERWORLD);
        Assertions.assertNotNull(marker);
        Assertions.assertEquals(new BlockPos(10, 64, 10), marker.pos());
        Assertions.assertEquals(0xFFFFFFFF, marker.color());
        Assertions.assertTrue(marker.death());
        Assertions.assertEquals(DeathMarker.ID, marker.id());
    }

    @Test
    void testMarkerConvertedAndFaded() {
        WaypointMarkers.Marker marker = DeathMarker.marker(new BlockPos(80, 64, 16), Coordinates.OVERWORLD, Coordinates.NETHER);
        Assertions.assertNotNull(marker);
        Assertions.assertEquals(new BlockPos(10, 64, 2), marker.pos());
        Assertions.assertEquals(0x50FFFFFF, marker.color());
        Assertions.assertTrue(marker.death());
    }

    @Test
    void testNoMarkerOutsideOverworldAndNether() {
        Assertions.assertNull(DeathMarker.marker(new BlockPos(10, 64, 10), END, Coordinates.OVERWORLD));
        Assertions.assertNull(DeathMarker.marker(new BlockPos(10, 64, 10), Coordinates.OVERWORLD, END));
    }

    @Test
    void testKey() {
        Assertions.assertEquals("minecraft:overworld 1 -2 3", DeathMarker.key(Coordinates.OVERWORLD, new BlockPos(1, -2, 3)));
    }
}
//?}
