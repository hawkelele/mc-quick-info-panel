package hawkelele.quickinfopanel.network;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.data.Waypoint;
import net.hawkelele.quickinfopanel.network.SharedWaypoints;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

public class SharedWaypointsTest {
    @Test
    void testSanitizeCleansNames() {
        List<Waypoint> waypoints = SharedWaypoints.sanitize("[{\"name\": \"§cRed §lname\"}, {\"name\": \"" + "a".repeat(100) + "\"}, {}]");
        Assertions.assertEquals(3, waypoints.size());
        Assertions.assertEquals("Red name", waypoints.get(0).name);
        Assertions.assertEquals(64, waypoints.get(1).name.length());
        Assertions.assertEquals("", waypoints.get(2).name);
        Assertions.assertEquals("minecraft:overworld", waypoints.get(2).dimension);
    }

    @Test
    void testSanitizeCapsCount() {
        String json = "[" + String.join(",", java.util.Collections.nCopies(250, "{\"name\": \"x\"}")) + "]";
        Assertions.assertEquals(200, SharedWaypoints.sanitize(json).size());
    }

    @Test
    void testSanitizeIgnoresBrokenJson() {
        Assertions.assertTrue(SharedWaypoints.sanitize("not json").isEmpty());
    }
}
//?}
