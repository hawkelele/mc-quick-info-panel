package net.hawkelele.quickinfopanel.config.tabs;

import net.hawkelele.quickinfopanel.config.Config;
import net.minecraft.client.gui.components.tabs.Tab;
import net.minecraft.network.chat.Component;

import java.nio.file.Path;
import java.util.List;

public interface ConfigTab extends Tab {
    Component title();

    default boolean shown(Config config) {
        return true;
    }

    default void tick() {
    }

    default void save() {
    }

    default boolean isValid() {
        return true;
    }

    default void filesDropped(List<Path> files) {
    }
}
