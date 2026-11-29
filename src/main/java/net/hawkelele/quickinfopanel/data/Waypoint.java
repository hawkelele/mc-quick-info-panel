package net.hawkelele.quickinfopanel.data;

//? if >=1.21.6 {
import net.minecraft.core.BlockPos;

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
    public transient String owner;

    public BlockPos position() {
        return new BlockPos(x, y, z);
    }

    public UUID uuid() {
        String key = owner == null || owner.isEmpty() ? id : owner + "/" + id;
        return UUID.nameUUIDFromBytes(("quickinfopanel:" + key).getBytes(StandardCharsets.UTF_8));
    }
}
//?}
