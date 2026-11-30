package net.hawkelele.quickinfopanel.config.tabs;

import net.hawkelele.quickinfopanel.Constants;
import net.hawkelele.quickinfopanel.config.Config;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.BooleanSupplier;

public class PanelsTab extends SettingsTab {
    private static final List<String> MAIN_PANEL = List.of("coordinates", "compass", "clock");
    private static final List<String> SECONDARY_PANEL = List.of("opposite", "biome", "weather");

    public PanelsTab(Config config, Runnable onChange) {
        super(Component.translatable(Constants.MOD_ID + ".configuration.panels"), onChange);
        list.section(Component.translatable(SETTINGS + "section.main-panel"));
        MAIN_PANEL.forEach(key -> addPanel(config, key, () -> config.displayMainPanel));
        list.section(Component.translatable(SETTINGS + "section.secondary-panel"));
        SECONDARY_PANEL.forEach(key -> addPanel(config, key, () -> config.displayMainPanel && config.displaySecondaryPanel));
    }

    private void addPanel(Config config, String key, BooleanSupplier shown) {
        list.option(Component.translatable(Constants.MOD_ID + ".configuration.panels." + key),
                enabledWhen(toggle(SETTINGS + "panels." + (key.equals("clock") ? "time" : key) + ".description",
                        () -> config.panels.getOrDefault(key, true), value -> config.panels.put(key, value)), shown));
    }
}
