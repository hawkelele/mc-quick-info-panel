package net.hawkelele.quickinfopanel.gui.widgets.screen.waypoints;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.gui.Graphics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

class PlainCell {
    private static final String ELLIPSIS = "...";

    private final Minecraft minecraft = Minecraft.getInstance();
    private final EditBox slot;
    private final Supplier<String> text;
    private final Component tooltip;
    private final Button click;

    PlainCell(EditBox slot, Supplier<String> text, Component tooltip, Runnable onClick) {
        this.slot = slot;
        this.text = text;
        this.tooltip = tooltip;
        this.click = onClick != null ? Button.builder(tooltip, button -> onClick.run()).build() : null;
    }

    // Never drawn: it only catches clicks on the text
    Button clickArea() {
        return click;
    }

    void draw(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (click != null) {
            click.setRectangle(slot.getWidth(), slot.getHeight(), slot.getX(), slot.getY());
        }
        String full = text.get();
        int maxWidth = slot.getWidth() - 8;
        String shown = minecraft.font.width(full) <= maxWidth ? full
                : minecraft.font.plainSubstrByWidth(full, maxWidth - minecraft.font.width(ELLIPSIS)) + ELLIPSIS;
        // Aligned with where the edit box text would be
        Graphics.text(graphics, minecraft.font, Component.literal(shown), slot.getX() + 4, slot.getY() + 6, EditBox.DEFAULT_TEXT_COLOR);
        if (slot.isMouseOver(mouseX, mouseY)) {
            graphics.setTooltipForNextFrame(minecraft.font, tooltip != null ? tooltip : Component.literal(full), mouseX, mouseY);
        }
    }
}
//?}
