package net.hawkelele.quickinfopanel.config.tabs;

import java.nio.file.Path;
import java.util.List;

// What a tab can hook into on the settings screen, so the screen doesn't need to know each tab
public interface ConfigTab {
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
