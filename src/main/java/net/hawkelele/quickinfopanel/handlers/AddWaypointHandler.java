package net.hawkelele.quickinfopanel.handlers;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.commands.WaypointCommands;
import net.minecraft.client.Minecraft;

public class AddWaypointHandler implements IClientEventHandler {
    @Override
    public void accept(Minecraft minecraft) {
        WaypointCommands.addWaypoint(null, null);
    }
}
//?}
