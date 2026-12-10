package net.hawkelele.quickinfopanel.config.tabs;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.Constants;
import net.hawkelele.quickinfopanel.config.Config;
import net.minecraft.network.chat.Component;

public class WaypointSettingsTab extends SettingsTab {
    public WaypointSettingsTab(Config config, Runnable onChange) {
        super(Component.translatable("title." + Constants.MOD_ID + ".waypoint-settings"), onChange);
        list.option(Component.translatable(SETTINGS + "converted-waypoints"), toggle(SETTINGS + "converted-waypoints.description",
                        () -> config.showConvertedWaypoints, value -> config.showConvertedWaypoints = value))
                .option(Component.translatable(SETTINGS + "shared-waypoints"), toggle(SETTINGS + "shared-waypoints.description",
                        () -> config.showSharedWaypoints, value -> config.showSharedWaypoints = value))
                .option(Component.translatable(SETTINGS + "share-lan-waypoints"), toggle(SETTINGS + "share-lan-waypoints.description",
                        () -> config.shareLanWaypoints, value -> config.shareLanWaypoints = value))
                .option(Component.translatable(SETTINGS + "safe-waypoint-edit"), toggle(SETTINGS + "safe-waypoint-edit.description",
                        () -> config.safeWaypointEditMode, value -> config.safeWaypointEditMode = value))
                .option(Component.translatable(SETTINGS + "death-marker"), toggle(SETTINGS + "death-marker.description",
                        () -> config.showDeathMarker, value -> config.showDeathMarker = value));
    }
}
//?}
