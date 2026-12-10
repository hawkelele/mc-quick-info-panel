package net.hawkelele.quickinfopanel.gui.widgets.screen.waypoints;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.Constants;
import net.hawkelele.quickinfopanel.config.Config;
import net.hawkelele.quickinfopanel.gui.widgets.screen.ListEntry;
import net.hawkelele.quickinfopanel.gui.widgets.screen.TitleEntry;
import net.hawkelele.quickinfopanel.data.Waypoint;
import net.hawkelele.quickinfopanel.network.SharedWaypointsClient;
import net.hawkelele.quickinfopanel.services.waypoints.Waypoints;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class WaypointList extends ContainerObjectSelectionList<ListEntry> {
    public static final String WAYPOINTS = "waypoints." + Constants.MOD_ID + ".";
    public static final int ROW_WIDTH = 400;

    private static Sort sort = Sort.CREATED;
    private static boolean descending = false;

    private final List<Waypoint> waypoints;
    private final List<String> dimensions;
    private final Runnable onChange;
    private final Screen screen;
    private final Map<TitleEntry, List<WaypointRow>> sharedSections = new LinkedHashMap<>();
    private int sharedVersion = -1;
    private boolean sharedShown;
    private boolean safeEditMode = Config.read().safeWaypointEditMode;
    private WaypointRow pendingFocus;

    public enum Sort {
        CREATED,
        NAME,
        DISTANCE
    }

    public WaypointList(Minecraft minecraft, Screen screen, List<Waypoint> waypoints, Runnable onChange) {
        super(minecraft, 0, 0, 0, 24);
        this.screen = screen;
        this.waypoints = waypoints;
        this.onChange = onChange;
        this.dimensions = loadedDimensions(minecraft);
        waypoints.forEach(waypoint -> addDimension(waypoint.dimension));
        refreshShared();
        showRows(waypoints.stream().map(waypoint -> new WaypointRow(this, waypoint, false)).toList());
    }

    public static Sort sort() {
        return sort;
    }

    public static boolean descending() {
        return descending;
    }

    public void nextSort() {
        Sort[] values = Sort.values();
        sort = values[(sort.ordinal() + 1) % values.length];
        showRows(ownRows());
    }

    public void toggleOrder() {
        descending = !descending;
        showRows(ownRows());
    }

    public void refreshShared() {
        boolean shown = Config.read().showSharedWaypoints;
        if (sharedVersion == SharedWaypointsClient.version() && sharedShown == shown) {
            return;
        }
        sharedVersion = SharedWaypointsClient.version();
        sharedShown = shown;
        sharedSections.clear();
        String owner = null;
        List<WaypointRow> section = null;
        for (Waypoint waypoint : SharedWaypointsClient.received()) {
            if (!waypoint.owner.equals(owner)) {
                owner = waypoint.owner;
                section = new ArrayList<>();
                sharedSections.put(new TitleEntry(sharedTitle(owner), 6), section);
            }
            section.add(new WaypointRow(this, waypoint, true));
        }
        showRows(ownRows());
    }

    public void refreshEditMode() {
        boolean safeEditMode = Config.read().safeWaypointEditMode;
        if (safeEditMode == this.safeEditMode) {
            return;
        }
        this.safeEditMode = safeEditMode;
        showRows(ownRows().stream().map(row -> new WaypointRow(this, row.waypoint(), false)).toList());
    }

    public boolean isValid() {
        return ownRows().stream().allMatch(WaypointRow::isValid);
    }

    public void add(Waypoint waypoint) {
        waypoints.add(waypoint);
        addDimension(waypoint.dimension);
        WaypointRow row = new WaypointRow(this, waypoint, false);
        List<WaypointRow> rows = ownRows();
        rows.add(row);
        showRows(rows);
        centerScrollOn(row);
        // Focused on the next frame, after the Add button's click has taken focus
        pendingFocus = row;
        onChange.run();
    }

    public int importWaypoints(List<Waypoint> imported) {
        List<WaypointRow> rows = ownRows();
        for (Waypoint waypoint : Waypoints.importInto(waypoints, imported)) {
            addDimension(waypoint.dimension);
            rows.add(new WaypointRow(this, waypoint, false));
        }
        showRows(rows);
        onChange.run();
        return imported.size();
    }

    @Override
    public int getRowWidth() {
        return Math.min(ROW_WIDTH, getWidth() - 20);
    }

    List<Waypoint> waypoints() {
        return waypoints;
    }

    List<String> dimensions() {
        return dimensions;
    }

    void changed() {
        onChange.run();
    }

    void remove(WaypointRow row) {
        setFocused(null);
        removeEntry(row);
        waypoints.remove(row.waypoint());
        onChange.run();
    }

    void focusIfPending(WaypointRow row) {
        if (pendingFocus == row) {
            pendingFocus = null;
            screen.setFocused(this);
            setFocused(row);
            row.focusName();
        }
    }

    private List<WaypointRow> ownRows() {
        List<WaypointRow> rows = new ArrayList<>();
        children().forEach(entry -> {
            if (entry instanceof WaypointRow row && !row.isShared()) {
                rows.add(row);
            }
        });
        return rows;
    }

    // Each section is sorted on its own, so shared waypoints stay under their owner
    private void showRows(List<WaypointRow> rows) {
        List<ListEntry> entries = new ArrayList<>(sorted(rows));
        sharedSections.forEach((title, section) -> {
            entries.add(title);
            entries.addAll(sorted(section));
        });
        replaceEntries(entries);
    }

    private List<WaypointRow> sorted(List<WaypointRow> rows) {
        Comparator<WaypointRow> comparator = switch (sort) {
            case CREATED -> Comparator.comparingLong(row -> row.waypoint().created);
            case NAME -> Comparator.comparing(row -> row.waypoint().name, String.CASE_INSENSITIVE_ORDER);
            case DISTANCE -> Comparator.comparingDouble(row -> Waypoints.distanceSquared(minecraft, row.waypoint()));
        };
        List<WaypointRow> sorted = new ArrayList<>(rows);
        sorted.sort(descending ? comparator.reversed() : comparator);
        return sorted;
    }

    private Component sharedTitle(String owner) {
        if (!owner.isEmpty()) {
            return Component.translatable(WAYPOINTS + "shared.by", owner);
        }
        boolean lan = minecraft.getCurrentServer() != null && minecraft.getCurrentServer().isLan();
        return Component.translatable(WAYPOINTS + (lan ? "shared.host" : "shared"));
    }

    private void addDimension(String dimension) {
        if (!dimensions.contains(dimension)) {
            dimensions.add(dimension);
        }
    }

    private static List<String> loadedDimensions(Minecraft minecraft) {
        List<String> dimensions = new ArrayList<>();
        if (minecraft.getConnection() != null) {
            //? if >=1.21.11 {
            minecraft.getConnection().levels().forEach(key -> dimensions.add(key.identifier().toString()));
            //?} else {
            /*minecraft.getConnection().levels().forEach(key -> dimensions.add(key.location().toString()));
            *///?}
        }
        dimensions.sort(null);
        return dimensions;
    }

}
//?}
