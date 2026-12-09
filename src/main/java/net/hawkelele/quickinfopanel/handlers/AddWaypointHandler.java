package net.hawkelele.quickinfopanel.handlers;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.services.waypoints.Waypoints;
import net.minecraft.client.Minecraft;

public class AddWaypointHandler implements IClientEventHandler {
    @Override
    public void accept(Minecraft minecraft) {
        if (minecraft.player != null && Waypoints.enabled()) {
            Waypoints.add(minecraft, null, minecraft.player.blockPosition());
        }
    }
}
//?}
