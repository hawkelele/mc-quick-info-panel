package net.hawkelele.quickinfopanel.data;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.services.Coordinates;
import net.minecraft.core.BlockPos;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

public class Waypoint {
    public String id;
    public String name;
    public int x;
    public int y;
    public int z;
    public String dimension = Coordinates.OVERWORLD;
    public String color;
    public boolean visible = true;
    public long created;
    public transient String owner;

    public BlockPos position() {
        return new BlockPos(x, y, z);
    }

    public void setPosition(BlockPos pos) {
        x = pos.getX();
        y = pos.getY();
        z = pos.getZ();
    }

    public String coordinates() {
        return x + " " + y + " " + z;
    }

    public String key() {
        return owner == null || owner.isEmpty() ? id : owner + "/" + id;
    }

    public UUID uuid() {
        return UUID.nameUUIDFromBytes(("quickinfopanel:" + key()).getBytes(StandardCharsets.UTF_8));
    }
}
//?}
