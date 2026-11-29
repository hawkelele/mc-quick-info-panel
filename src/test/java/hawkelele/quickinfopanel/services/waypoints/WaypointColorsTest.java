package hawkelele.quickinfopanel.services.waypoints;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.services.waypoints.WaypointColors;
import net.minecraft.world.item.DyeColor;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class WaypointColorsTest {
    @Test
    void testHex() {
        Assertions.assertEquals("#C74EBD", WaypointColors.hex("#c74ebd"));
        Assertions.assertEquals("#C74EBD", WaypointColors.hex("C74EBD"));
        Assertions.assertEquals(WaypointColors.PALETTE.get(DyeColor.RED.ordinal()), WaypointColors.hex("red"));
        Assertions.assertEquals(WaypointColors.PALETTE.get(DyeColor.RED.ordinal()), WaypointColors.hex("RED"));
        Assertions.assertNull(WaypointColors.hex("not a color"));
        Assertions.assertNull(WaypointColors.hex("#12345"));
        Assertions.assertNull(WaypointColors.hex(null));
    }

    @Test
    void testStep() {
        String first = WaypointColors.PALETTE.get(0);
        String last = WaypointColors.PALETTE.get(WaypointColors.PALETTE.size() - 1);
        Assertions.assertEquals(WaypointColors.PALETTE.get(1), WaypointColors.step(first, 1));
        Assertions.assertEquals(last, WaypointColors.step(first, -1));
        Assertions.assertEquals(first, WaypointColors.step(last, 1));
        Assertions.assertEquals(first, WaypointColors.step(null, 1));
        Assertions.assertEquals(last, WaypointColors.step("#123456", -1));
    }

    @Test
    void testDye() {
        Assertions.assertEquals(DyeColor.BLUE, WaypointColors.dye(WaypointColors.PALETTE.get(DyeColor.BLUE.ordinal())));
        Assertions.assertEquals(DyeColor.BLUE, WaypointColors.dye(WaypointColors.PALETTE.get(DyeColor.BLUE.ordinal()).toLowerCase()));
        Assertions.assertNull(WaypointColors.dye("#123456"));
        Assertions.assertNull(WaypointColors.dye(null));
    }

    @Test
    void testForIndex() {
        Assertions.assertEquals(WaypointColors.PALETTE.get(0), WaypointColors.forIndex(0));
        Assertions.assertEquals(WaypointColors.PALETTE.get(0), WaypointColors.forIndex(WaypointColors.PALETTE.size()));
    }
}
//?}
