package net.hawkelele.quickinfopanel.config.tabs;

import net.hawkelele.quickinfopanel.Constants;
import net.hawkelele.quickinfopanel.Platform;
import net.hawkelele.quickinfopanel.config.Config;
import net.hawkelele.quickinfopanel.config.LayoutPreset;
import net.hawkelele.quickinfopanel.config.utils.ScreenUtils;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class GeneralTab extends SettingsTab {
    private static final String POSITION = "position." + Constants.MOD_ID + ".";

    private final Config config;

    public GeneralTab(Screen screen, Config config, Runnable onChange) {
        super(Component.translatable("modmenu." + Constants.MOD_ID + ".categories.general"), onChange);
        this.config = config;
        list.section(Component.translatable(SETTINGS + "section.display"))
                .option(Component.translatable(SETTINGS + "enable"), toggle(SETTINGS + "enable.description",
                        () -> config.displayMainPanel, value -> config.displayMainPanel = value))
                .option(Component.translatable(SETTINGS + "enable-alt-info"), enabledWhen(toggle(SETTINGS + "enable-alt-info.description",
                        () -> config.displaySecondaryPanel, value -> config.displaySecondaryPanel = value), this::mainPanelShown))
                .option(Component.translatable(POSITION + "label"), enabledWhen(positionButton(), this::mainPanelShown))
                .option(Component.translatable(SETTINGS + "compass-axis"), enabledWhen(toggle(SETTINGS + "compass-axis.description",
                                () -> config.showCompassAxis, value -> config.showCompassAxis = value),
                        () -> mainPanelShown() && config.panels.getOrDefault("compass", true)));
        //? if >=1.21.6 {

        list.section(Component.translatable(SETTINGS + "section.waypoints"))
                .option(Component.translatable(SETTINGS + "waypoints"), enabledWhen(toggle(SETTINGS + "waypoints.description",
                        () -> config.enableWaypoints, value -> config.enableWaypoints = value), this::mainPanelShown))
                .option(Component.translatable(SETTINGS + "converted-waypoints"), enabledWhen(toggle(SETTINGS + "converted-waypoints.description",
                                () -> config.showConvertedWaypoints, value -> config.showConvertedWaypoints = value),
                        () -> mainPanelShown() && config.enableWaypoints))
                .option(Component.translatable(SETTINGS + "shared-waypoints"), enabledWhen(toggle(SETTINGS + "shared-waypoints.description",
                                () -> config.showSharedWaypoints, value -> config.showSharedWaypoints = value),
                        () -> mainPanelShown() && config.enableWaypoints))
                .option(Component.translatable(SETTINGS + "share-lan-waypoints"), toggle(SETTINGS + "share-lan-waypoints.description",
                        () -> config.shareLanWaypoints, value -> config.shareLanWaypoints = value))
                .option(Component.translatable(SETTINGS + "safe-waypoint-edit"), toggle(SETTINGS + "safe-waypoint-edit.description",
                        () -> config.safeWaypointEditMode, value -> config.safeWaypointEditMode = value));
        //?}
        list.section(Component.translatable(SETTINGS + "section.controls"))
                .option(Component.translatable(SETTINGS + "keybinds"), Button.builder(Component.translatable("controls.keybinds"),
                                button -> ScreenUtils.openModKeybinds(screen))
                        .width(VALUE_WIDTH * 2)
                        .build());
        if (Platform.isDevelopmentEnvironment()) {
            list.section(Component.translatable(SETTINGS + "section.developer"))
                    .option(Component.translatable(SETTINGS + "debug"), toggle(SETTINGS + "debug.description",
                            () -> config.debugBounds, value -> config.debugBounds = value));
        }
    }

    private boolean mainPanelShown() {
        return config.displayMainPanel;
    }

    private Button positionButton() {
        return Button.builder(LayoutPreset.fromId(config.layout).getTranslatedName(), button -> {
                    LayoutPreset[] values = LayoutPreset.values();
                    LayoutPreset next = values[(LayoutPreset.fromId(config.layout).ordinal() + 1) % values.length];
                    config.layout = next.id();
                    button.setMessage(next.getTranslatedName());
                    onChange.run();
                })
                .width(VALUE_WIDTH * 2)
                .tooltip(Tooltip.create(Component.translatable(POSITION + "description")
                        .append("\n")
                        .append(Component.translatable(POSITION + "warning"))))
                .build();
    }
}
