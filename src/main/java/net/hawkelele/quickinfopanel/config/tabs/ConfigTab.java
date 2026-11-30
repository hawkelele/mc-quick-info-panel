package net.hawkelele.quickinfopanel.config.tabs;

import java.nio.file.Path;
import java.util.List;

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
