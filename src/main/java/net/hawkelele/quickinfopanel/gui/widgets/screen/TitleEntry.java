package net.hawkelele.quickinfopanel.gui.widgets.screen;

import net.hawkelele.quickinfopanel.gui.Graphics;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;

import java.util.List;

public class TitleEntry extends ListEntry {
    private final Component title;
    private final int top;

    public TitleEntry(Component title, int top) {
        this.title = title.copy().withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD);
        this.top = top;
    }

    @Override
    protected void draw(GuiGraphicsExtractor graphics, int x, int y, int width, int mouseX, int mouseY, float partialTick) {
        Font font = Minecraft.getInstance().font;
        Graphics.text(graphics, font, title, x + (width - font.width(title)) / 2, y + top, 0xFFFFFFFF);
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
