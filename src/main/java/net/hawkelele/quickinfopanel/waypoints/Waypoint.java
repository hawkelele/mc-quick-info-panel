package net.hawkelele.quickinfopanel.waypoints;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class Waypoint {
    public String id;
    public String name;
    public int x;
    public int y;
    public int z;
    public String dimension = "minecraft:overworld";
    public String color;
    public boolean visible = true;
    public long created;

    public UUID uuid() {
        return UUID.nameUUIDFromBytes(("quickinfopanel:" + id).getBytes(StandardCharsets.UTF_8));
    }
}
