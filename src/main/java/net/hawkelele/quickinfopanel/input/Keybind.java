package net.hawkelele.quickinfopanel.input;

import net.hawkelele.quickinfopanel.handlers.IClientEventHandler;
import net.hawkelele.quickinfopanel.registry.KeybindsRegistry;
import net.hawkelele.quickinfopanel.Constants;
import net.minecraft.client.KeyMapping;

public interface Keybind {
    //? if >=1.21.9 {
    KeyMapping.Category CATEGORY = new KeyMapping.Category(Constants.id("name"));
    //?} else {
    /*// Key mapping categories are plain translation keys before 1.21.9
    String CATEGORY = "key.category." + Constants.MOD_ID + ".name";
    *///?}

    KeyMapping getKeyMapping();
    IClientEventHandler getHandler();

    default void register() {
        KeybindsRegistry.registerKeybind(this);
    }
}
