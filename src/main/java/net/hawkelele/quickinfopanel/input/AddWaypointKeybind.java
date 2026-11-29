package net.hawkelele.quickinfopanel.input;

//? if >=1.21.6 {
import com.mojang.blaze3d.platform.InputConstants;
import net.hawkelele.quickinfopanel.Constants;
import net.hawkelele.quickinfopanel.handlers.AddWaypointHandler;
import net.hawkelele.quickinfopanel.handlers.IClientEventHandler;
import net.minecraft.client.KeyMapping;

public class AddWaypointKeybind implements Keybind {
    private final KeyMapping keyMapping = new KeyMapping(
            "key." + Constants.MOD_ID + ".add_waypoint",
            InputConstants.UNKNOWN.getValue(),
            Constants.KEYMAPPING_CATEGORY
    );

    @Override
    public KeyMapping getKeyMapping() {
        return keyMapping;
    }

    @Override
    public IClientEventHandler getHandler() {
        return new AddWaypointHandler();
    }
}
//?}
