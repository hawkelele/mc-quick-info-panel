package hawkelele.quickinfopanel.data;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.data.Waypoint;
import net.hawkelele.quickinfopanel.data.WaypointStore;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

public class WaypointStoreTest {
    @Test
    void testParseList() {
        List<Waypoint> waypoints = WaypointStore.parse("""
                [{"id": "a", "name": "Home", "x": 1, "y": 2, "z": 3, "dimension": "minecraft:the_nether", "color": "#C74EBD", "visible": false, "created": 5}, null]
                """);
        Assertions.assertEquals(1, waypoints.size());
        Waypoint home = waypoints.get(0);
        Assertions.assertEquals("Home", home.name);
        Assertions.assertEquals(3, home.z);
        Assertions.assertEquals("minecraft:the_nether", home.dimension);
        Assertions.assertFalse(home.visible);
        Assertions.assertEquals(5, home.created);
    }

    @Test
    void testParseOldMarkersFile() {
        List<Waypoint> waypoints = WaypointStore.parse("""
                {"markers": [{"id": "a", "name": "Home", "x": 1, "y": 2, "z": 3, "timestamp": 42}]}
                """);
        Assertions.assertEquals(1, waypoints.size());
        Assertions.assertEquals(42, waypoints.get(0).created);
        Assertions.assertTrue(waypoints.get(0).visible);
        Assertions.assertEquals("minecraft:overworld", waypoints.get(0).dimension);
    }

    @Test
    void testRoundTrip() {
        List<Waypoint> waypoints = WaypointStore.parse("[{\"id\": \"a\", \"name\": \"Home\", \"x\": 1, \"y\": 2, \"z\": 3}]");
        waypoints.get(0).owner = "Alex";
        List<Waypoint> again = WaypointStore.parse(WaypointStore.toJson(waypoints));
        Assertions.assertEquals("Home", again.get(0).name);
        Assertions.assertNull(again.get(0).owner);
    }
}
//?}
