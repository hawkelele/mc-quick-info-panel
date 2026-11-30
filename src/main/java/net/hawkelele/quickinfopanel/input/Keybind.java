package net.hawkelele.quickinfopanel.input;

import net.hawkelele.quickinfopanel.handlers.IClientEventHandler;
import net.hawkelele.quickinfopanel.registry.KeybindsRegistry;
import net.minecraft.client.KeyMapping;

public interface Keybind {
    KeyMapping getKeyMapping();
    IClientEventHandler getHandler();

    default void register() {
        KeybindsRegistry.registerKeybind(this);
    }
}
