package net.hawkelele.quickinfopanel.gui.widgets.screen.waypoints;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.Constants;
import net.hawkelele.quickinfopanel.config.Config;
import net.hawkelele.quickinfopanel.gui.widgets.screen.ListEntry;
import net.hawkelele.quickinfopanel.data.Waypoint;
import net.hawkelele.quickinfopanel.gui.Graphics;
import net.hawkelele.quickinfopanel.network.SharedWaypointsClient;
import net.hawkelele.quickinfopanel.services.waypoints.WaypointImporter;
import net.hawkelele.quickinfopanel.services.waypoints.Waypoints;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class WaypointList extends ContainerObjectSelectionList<WaypointList.Entry> {
    static final String WAYPOINTS = "waypoints." + Constants.MOD_ID + ".";
    public static final int ROW_WIDTH = 400;

    private static Sort sort = Sort.CREATED;
    private static boolean descending = false;

    private final List<Waypoint> waypoints;
    private final List<String> dimensions;
    private final Runnable onChange;
    private final Screen screen;
    private final List<Entry> sharedEntries = new ArrayList<>();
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
        waypoints.forEach(waypoint -> addEntry(new WaypointRow(this, waypoint, false)));
        refreshShared();
        sort(sort, descending);
    }

    public static Sort sort() {
        return sort;
    }

    public static boolean descending() {
        return descending;
    }

    public void sort(Sort sort, boolean descending) {
        WaypointList.sort = sort;
        WaypointList.descending = descending;
        Comparator<WaypointRow> comparator = switch (sort) {
            case CREATED -> Comparator.comparingLong(row -> row.waypoint().created);
            case NAME -> Comparator.comparing(row -> row.waypoint().name, String.CASE_INSENSITIVE_ORDER);
            case DISTANCE -> Comparator.comparingDouble(row -> Waypoints.distanceSquared(minecraft, row.waypoint()));
        };
        List<WaypointRow> rows = ownRows();
        rows.sort(descending ? comparator.reversed() : comparator);
        showRows(rows);
    }

    // Rebuilds the shared section when the server sent new waypoints or the option changed
    public void refreshShared() {
        boolean shown = Config.read().showSharedWaypoints;
        if (sharedVersion == SharedWaypointsClient.version() && sharedShown == shown) {
            return;
        }
        sharedVersion = SharedWaypointsClient.version();
        sharedShown = shown;
        sharedEntries.clear();
        String owner = null;
        for (Waypoint waypoint : SharedWaypointsClient.received()) {
            if (!waypoint.owner.equals(owner)) {
                owner = waypoint.owner;
                sharedEntries.add(new Header(sharedTitle(owner)));
            }
            sharedEntries.add(new WaypointRow(this, waypoint, true));
        }
        showRows(ownRows());
    }

    public void refreshEditMode() {
        boolean safeEditMode = Config.read().safeWaypointEditMode;
        if (safeEditMode == this.safeEditMode) {
            return;
        }
        this.safeEditMode = safeEditMode;
        showRows(new ArrayList<>(ownRows().stream().map(row -> new WaypointRow(this, row.waypoint(), false)).toList()));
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
        for (Waypoint waypoint : WaypointImporter.addTo(waypoints, imported)) {
            addDimension(waypoint.dimension);
            addEntry(new WaypointRow(this, waypoint, false));
        }
        sort(sort, descending);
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

    private void showRows(List<WaypointRow> rows) {
        List<Entry> entries = new ArrayList<>(rows);
        entries.addAll(sharedEntries);
        replaceEntries(entries);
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

    public abstract static class Entry extends ListEntry<Entry> {
    }

    private static class Header extends Entry {
        private final Component title;

        Header(Component title) {
            this.title = title.copy().withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD);
        }

        @Override
        protected void draw(GuiGraphicsExtractor graphics, int x, int y, int width, int mouseX, int mouseY, float partialTick) {
            int textWidth = Minecraft.getInstance().font.width(title);
            Graphics.text(graphics, Minecraft.getInstance().font, title, x + (width - textWidth) / 2, y + 6, 0xFFFFFFFF);
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return List.of();
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return List.of();
        }
    }
}
//?}
