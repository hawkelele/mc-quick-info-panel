package net.hawkelele.quickinfopanel.gui.widgets.screen.waypoints;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.Constants;
import net.hawkelele.quickinfopanel.config.Config;
import net.hawkelele.quickinfopanel.data.Waypoint;
import net.hawkelele.quickinfopanel.gui.Graphics;
import net.hawkelele.quickinfopanel.network.SharedWaypointsClient;
import net.hawkelele.quickinfopanel.services.Coordinates;
import net.hawkelele.quickinfopanel.services.waypoints.WaypointColors;
import net.hawkelele.quickinfopanel.services.waypoints.Waypoints;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarratableEntry;
//? if >=1.21.9
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

import static net.hawkelele.quickinfopanel.gui.widgets.screen.waypoints.WaypointList.WAYPOINTS;

public class WaypointRow extends WaypointList.Entry {
    private static final Identifier MARKER = Constants.id("textures/gui/sprites/hud/locator_bar_dot/banner.png");
    private static final String EYE = "👁";
    private static final String TRASH = "🗑";
    private static final String EDIT = "✏";
    private static final String DONE = "✔";
    private static final int INVALID_TEXT_COLOR = 0xFFFF5555;

    private final Minecraft minecraft = Minecraft.getInstance();
    private final WaypointList list;
    private final Waypoint waypoint;
    private final boolean shared;
    private final Button color;
    private final EditBox name;
    private final EditBox coordinates;
    private final Button dimension;
    private final Button visibility;
    private final Button edit;
    private final Button remove;
    private final Button copy;
    private final List<AbstractWidget> widgets = new ArrayList<>();
    private boolean editing;
    private boolean nameValid = true;
    private boolean coordinatesValid = true;

    WaypointRow(WaypointList list, Waypoint waypoint, boolean shared) {
        this.list = list;
        this.waypoint = waypoint;
        this.shared = shared;
        boolean safeMode = !shared && Config.read().safeWaypointEditMode;
        editing = !shared && !safeMode;
        color = Button.builder(Component.empty(), button -> stepColor(1)).size(20, 20).build();

        name = new EditBox(minecraft.font, 90, 20, Component.translatable(WAYPOINTS + "name"));
        name.setMaxLength(64);
        name.setValue(waypoint.name != null ? waypoint.name : "");
        name.setResponder(value -> {
            nameValid = !value.isBlank();
            if (nameValid) {
                waypoint.name = value.trim();
            }
            name.setTextColor(nameValid ? EditBox.DEFAULT_TEXT_COLOR : INVALID_TEXT_COLOR);
            list.changed();
        });

        coordinates = new EditBox(minecraft.font, 90, 20, Component.translatable(WAYPOINTS + "coordinates"));
        coordinates.setMaxLength(64);
        coordinates.setValue(waypoint.x + " " + waypoint.y + " " + waypoint.z);
        coordinates.setTooltip(Tooltip.create(Component.translatable(WAYPOINTS + "coordinates.hint")));
        coordinates.setResponder(value -> {
            BlockPos pos = Coordinates.parse(value, minecraft.player != null ? minecraft.player.blockPosition() : null);
            coordinatesValid = pos != null;
            if (coordinatesValid) {
                waypoint.x = pos.getX();
                waypoint.y = pos.getY();
                waypoint.z = pos.getZ();
            }
            coordinates.setTextColor(coordinatesValid ? EditBox.DEFAULT_TEXT_COLOR : INVALID_TEXT_COLOR);
            list.changed();
        });

        dimension = Button.builder(Component.empty(), button -> {
            List<String> dimensions = list.dimensions();
            waypoint.dimension = dimensions.get((dimensions.indexOf(waypoint.dimension) + 1) % dimensions.size());
            changed();
        }).size(20, 20).build();

        visibility = Button.builder(Component.empty(), button -> {
            if (shared) {
                SharedWaypointsClient.setShown(minecraft, waypoint, !waypoint.visible);
            } else {
                waypoint.visible = !waypoint.visible;
            }
            changed();
        }).size(20, 20).build();

        edit = Button.builder(Component.empty(), button -> {
            editing = !editing;
            updateLabels();
        }).size(20, 20).build();

        remove = Button.builder(Component.literal(TRASH), button -> list.remove(this))
                .size(20, 20)
                .tooltip(Tooltip.create(Component.translatable(WAYPOINTS + "remove")))
                .build();

        // Never drawn: it only catches clicks on the plain text coordinates
        copy = Button.builder(Component.translatable(WAYPOINTS + "copy"),
                button -> minecraft.keyboardHandler.setClipboard(coordinatesText())).build();

        widgets.addAll(List.of(visibility, color, name, coordinates, dimension));
        if (safeMode) {
            widgets.add(edit);
        }
        if (!shared) {
            widgets.add(remove);
        }
        updateLabels();
    }

    Waypoint waypoint() {
        return waypoint;
    }

    boolean isShared() {
        return shared;
    }

    boolean isValid() {
        return nameValid && coordinatesValid;
    }

    void focusName() {
        editing = true;
        updateLabels();
        setFocused(name);
        name.moveCursorToEnd(false);
        name.setHighlightPos(0);
    }

    //? if >=1.21.9 {
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 1 && editing && color.isMouseOver(event.x(), event.y())) {
            return stepColorBack();
        }
        return super.mouseClicked(event, doubleClick);
    }
    //?} else {
    /*@Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 1 && editing && color.isMouseOver(mouseX, mouseY)) {
            return stepColorBack();
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
    *///?}

    private boolean stepColorBack() {
        color.playDownSound(minecraft.getSoundManager());
        stepColor(-1);
        return true;
    }

    private String coordinatesText() {
        return waypoint.x + " " + waypoint.y + " " + waypoint.z;
    }

    private void stepColor(int step) {
        waypoint.color = WaypointColors.step(waypoint.color, step);
        changed();
    }

    private void changed() {
        updateLabels();
        list.changed();
    }

    private void updateLabels() {
        visibility.setMessage(waypoint.visible
                ? Component.literal(EYE)
                : Component.literal(EYE).withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.STRIKETHROUGH));
        DyeColor dye = WaypointColors.dye(waypoint.color);
        color.setTooltip(Tooltip.create(dye != null
                ? Component.translatable("color.minecraft." + dye.getName())
                : Component.translatable(WAYPOINTS + (waypoint.color != null ? "color.custom" : "color.auto"))));
        dimension.setTooltip(Tooltip.create(Component.literal(waypoint.dimension)));
        visibility.setTooltip(Tooltip.create(waypoint.visible
                ? Component.translatable(WAYPOINTS + "visible")
                : Component.translatable(WAYPOINTS + "hidden", Waypoints.VISIBLE_LIMIT)));
        edit.setMessage(Component.literal(editing ? DONE : EDIT));
        edit.setTooltip(Tooltip.create(Component.translatable(WAYPOINTS + (editing ? "done" : "edit"))));
    }

    @Override
    protected void draw(GuiGraphicsExtractor graphics, int x, int y, int width, int mouseX, int mouseY, float partialTick) {
        list.focusIfPending(this);
        visibility.active = waypoint.visible || Waypoints.shownCount(list.waypoints()) < Waypoints.VISIBLE_LIMIT;
        clearSelectionUnlessFocused(name);
        clearSelectionUnlessFocused(coordinates);
        edit.active = !editing || isValid();
        remove.active = editing;
        // Sized like an own row's buttons, so shared rows line up with them too
        int buttons = Config.read().safeWaypointEditMode ? 5 : 4;
        int fixedWidth = buttons * 20 + (buttons + 1) * 4;
        coordinates.setWidth((width - fixedWidth) / 2);
        name.setWidth(width - fixedWidth - coordinates.getWidth());
        int left = x;
        for (AbstractWidget widget : widgets) {
            widget.setX(left);
            widget.setY(y);
            left += widget.getWidth() + 4;
        }
        copy.setRectangle(coordinates.getWidth(), coordinates.getHeight(), coordinates.getX(), coordinates.getY());
        for (AbstractWidget widget : children()) {
            if (widget != copy) {
                Graphics.renderWidget(graphics, widget, mouseX, mouseY, partialTick);
            }
        }
        if (!editing) {
            text(graphics, waypoint.name, name);
            text(graphics, coordinatesText(), coordinates);
            if (name.isMouseOver(mouseX, mouseY)) {
                graphics.setTooltipForNextFrame(minecraft.font, Component.literal(waypoint.name), mouseX, mouseY);
            } else if (coordinates.isMouseOver(mouseX, mouseY)) {
                graphics.setTooltipForNextFrame(minecraft.font, Component.translatable(WAYPOINTS + "copy"), mouseX, mouseY);
            }
        }

        Graphics.blitTinted(graphics, MARKER, color.getX() + 6, color.getY() + 6, 8, WaypointColors.argb(waypoint));
        Graphics.item(graphics, dimensionIcon(waypoint.dimension), dimension.getX() + 2, dimension.getY() + 2);
    }

    private void clearSelectionUnlessFocused(EditBox box) {
        if (list.getFocused() != this || getFocused() != box) {
            box.setHighlightPos(box.getCursorPosition());
        }
    }

    // Aligned with where the edit box text would be
    private void text(GuiGraphicsExtractor graphics, String text, EditBox slot) {
        int maxWidth = slot.getWidth() - 8;
        String shown = minecraft.font.width(text) <= maxWidth ? text
                : minecraft.font.plainSubstrByWidth(text, maxWidth - minecraft.font.width("...")) + "...";
        Graphics.text(graphics, minecraft.font, Component.literal(shown), slot.getX() + 4, slot.getY() + 6, EditBox.DEFAULT_TEXT_COLOR);
    }

    @Override
    public List<AbstractWidget> children() {
        if (editing) {
            return widgets;
        }
        List<AbstractWidget> shown = new ArrayList<>(List.of(visibility, copy));
        shown.addAll(widgets.subList(widgets.indexOf(dimension) + 1, widgets.size()));
        return shown;
    }

    @Override
    public List<? extends NarratableEntry> narratables() {
        return children();
    }

    private static ItemStack dimensionIcon(String dimension) {
        return new ItemStack(switch (dimension) {
            case "minecraft:overworld" -> Items.GRASS_BLOCK;
            case "minecraft:the_nether" -> Items.NETHERRACK;
            case "minecraft:the_end" -> Items.END_STONE;
            default -> Items.ENDER_PEARL;
        });
    }
}
//?}
