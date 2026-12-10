package net.hawkelele.quickinfopanel.config.tabs;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.Constants;
import net.hawkelele.quickinfopanel.config.Config;
import net.hawkelele.quickinfopanel.config.WaypointSettingsScreen;
import net.hawkelele.quickinfopanel.config.utils.FilePicker;
import net.hawkelele.quickinfopanel.config.utils.ScreenUtils;
import net.hawkelele.quickinfopanel.gui.widgets.screen.waypoints.WaypointList;
import net.hawkelele.quickinfopanel.data.Waypoint;
import net.hawkelele.quickinfopanel.data.WaypointStore;
import net.hawkelele.quickinfopanel.gui.Graphics;
import net.hawkelele.quickinfopanel.services.waypoints.Waypoints;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import static net.hawkelele.quickinfopanel.gui.widgets.screen.waypoints.WaypointList.WAYPOINTS;

public class WaypointsTab extends GridLayoutTab implements ConfigTab {
    private static final int HEADER_HEIGHT = 24;
    private static final int FOOTER_HEIGHT = 28;
    private static final int COUNTER_WIDTH = 70;

    private final Minecraft minecraft = Minecraft.getInstance();
    private final Runnable onValidityChange;
    private static final String SETTINGS_BUTTON = "settings." + Constants.MOD_ID + ".waypoint-settings";
    private static final Identifier IMPORT_ICON = Constants.id("icon/import");
    private static final Component TITLE = Component.translatable(Constants.MOD_ID + ".configuration.waypoints");
    private final List<Waypoint> waypoints;
    private WaypointList waypointList;
    private StringWidget visibleCounter;
    private LinearLayout sorting;
    private LinearLayout actions;
    private boolean changed = false;

    public WaypointsTab(Screen screen, Config config, Runnable onChange, Runnable onValidityChange) {
        //? if <26.4
        /*super(TITLE);*/
        this.onValidityChange = onValidityChange;
        this.waypoints = WaypointStore.isAvailable(minecraft) ? WaypointStore.load(minecraft) : null;
        Font font = minecraft.font;
        if (waypoints == null) {
            layout.addChild(new StringWidget(Component.translatable(WAYPOINTS + "unavailable"), font), 0, 0);
            return;
        }
        waypointList = layout.addChild(new WaypointList(minecraft, screen, waypoints, () -> {
            changed = true;
            updateCounter();
            onValidityChange.run();
        }), 0, 0);

        sorting = layout.addChild(LinearLayout.horizontal(), 1, 0);
        Component sortText = Component.translatable(WAYPOINTS + "sort").append(": ");
        sorting.addChild(new StringWidget(font.width(sortText) + 2, 20, sortText, font));
        int sortWidth = Arrays.stream(WaypointList.Sort.values()).mapToInt(value -> font.width(sortName(value))).max().orElse(0) + 12;
        sorting.addChild(Button.builder(sortName(WaypointList.sort()), button -> {
            waypointList.nextSort();
            button.setMessage(sortName(WaypointList.sort()));
        }).size(sortWidth, 20).build());
        Button order = sorting.addChild(Button.builder(orderIcon(), button -> {
            waypointList.toggleOrder();
            button.setMessage(orderIcon());
            button.setTooltip(orderTooltip());
        }).size(20, 20).build());
        order.setTooltip(orderTooltip());
        visibleCounter = layout.addChild(new StringWidget(COUNTER_WIDTH, 20, Component.empty(), font), 2, 0);
        updateCounter();

        actions = layout.addChild(LinearLayout.horizontal().spacing(8), 3, 0);
        actions.addChild(Button.builder(Component.translatable(WAYPOINTS + "add"), button -> addWaypoint()).width(120).build());
        actions.addChild(Button.builder(Component.translatable(SETTINGS_BUTTON),
                button -> ScreenUtils.open(new WaypointSettingsScreen(screen, config, onChange))).width(120).build());
        Component importText = Component.translatable(WAYPOINTS + "import");
        SpriteIconButton importButton = actions.addChild(SpriteIconButton.builder(importText,
                        button -> FilePicker.openJson(I18n.get(WAYPOINTS + "import"), this::importFile), true)
                .width(20)
                .sprite(IMPORT_ICON, 16, 16)
                .build());
        importButton.setTooltip(Tooltip.create(importText));
    }

    @Override
    public Component title() {
        return TITLE;
    }

    @Override
    public boolean shown(Config config) {
        return config.enableWaypoints;
    }

    @Override
    public void doLayout(ScreenRectangle rectangle) {
        if (waypointList == null) {
            super.doLayout(rectangle);
            return;
        }
        int listTop = rectangle.top() + HEADER_HEIGHT;
        int listHeight = rectangle.height() - HEADER_HEIGHT - FOOTER_HEIGHT;
        Graphics.resizeList(waypointList, rectangle.width(), listHeight, listTop);
        int rowWidth = waypointList.getRowWidth();
        int rowLeft = rectangle.left() + (rectangle.width() - rowWidth) / 2;
        sorting.arrangeElements();
        sorting.setPosition(rowLeft, rectangle.top() + 2);
        visibleCounter.setPosition(rowLeft + rowWidth - COUNTER_WIDTH, rectangle.top() + 2);
        actions.arrangeElements();
        actions.setPosition(rectangle.left() + (rectangle.width() - actions.getWidth()) / 2, rectangle.bottom() - 24);
    }

    @Override
    public void tick() {
        if (waypointList != null) {
            waypointList.refreshShared();
            waypointList.refreshEditMode();
            updateCounter();
        }
    }

    @Override
    public boolean isValid() {
        return waypointList == null || waypointList.isValid();
    }

    @Override
    public void save() {
        if (waypoints != null && changed) {
            Waypoints.saveAll(minecraft, waypoints);
        }
    }

    @Override
    public void filesDropped(List<Path> files) {
        files.forEach(this::importFile);
    }

    private void importFile(Path file) {
        if (waypointList == null) {
            return;
        }
        try {
            int count = waypointList.importWaypoints(WaypointStore.read(file));
            ScreenUtils.toast(Component.translatable(WAYPOINTS + "import.done", count), Component.literal(file.getFileName().toString()));
        } catch (Exception exception) {
            Constants.LOG.error("Failed to import waypoints from {}", file, exception);
            ScreenUtils.toast(Component.translatable(WAYPOINTS + "import.failed"), Component.literal(file.getFileName().toString()));
        }
    }

    private void addWaypoint() {
        if (minecraft.player != null) {
            waypointList.add(Waypoints.create(waypoints, null, minecraft.player.blockPosition()));
        }
    }

    private void updateCounter() {
        visibleCounter.setMessage(Component.translatable(WAYPOINTS + "counter", Waypoints.shownCount(waypoints), Waypoints.VISIBLE_LIMIT));
    }

    private static Component sortName(WaypointList.Sort sort) {
        return Component.translatable(WAYPOINTS + "sort." + sort.name().toLowerCase(Locale.ROOT));
    }

    private static Component orderIcon() {
        return Component.literal(WaypointList.descending() ? "↓" : "↑");
    }

    private static Tooltip orderTooltip() {
        return Tooltip.create(Component.translatable(WAYPOINTS + (WaypointList.descending() ? "sort.descending" : "sort.ascending")));
    }
}
//?}
