package net.hawkelele.quickinfopanel.gui.widgets.screen;

import net.hawkelele.quickinfopanel.gui.Graphics;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;

import java.util.List;

public class SettingsList extends ContainerObjectSelectionList<SettingsList.Entry> {
    private static final int ROW_WIDTH = 280;

    public SettingsList(Minecraft minecraft) {
        super(minecraft, 0, 0, 0, 24);
    }

    @Override
    public int getRowWidth() {
        return ROW_WIDTH;
    }

    public SettingsList section(Component title) {
        addEntry(new Section(title));
        return this;
    }

    public SettingsList option(Component label, AbstractWidget control) {
        addEntry(new Option(label, control));
        return this;
    }

    public abstract class Entry extends ListEntry<Entry> {
    }

    private class Section extends Entry {
        private final Component title;

        Section(Component title) {
            this.title = title.copy().withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD);
        }

        @Override
        protected void draw(GuiGraphicsExtractor graphics, int x, int y, int width, int mouseX, int mouseY, float partialTick) {
            Graphics.text(graphics, minecraft.font, title, x + (width - minecraft.font.width(title)) / 2, y + 10, 0xFFFFFFFF);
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

    private class Option extends Entry {
        private final Component label;
        private final AbstractWidget control;

        Option(Component label, AbstractWidget control) {
            this.label = label;
            this.control = control;
        }

        @Override
        protected void draw(GuiGraphicsExtractor graphics, int x, int y, int width, int mouseX, int mouseY, float partialTick) {
            Graphics.text(graphics, minecraft.font, label, x, y + (control.getHeight() - minecraft.font.lineHeight) / 2 + 1, control.active ? 0xFFFFFFFF : 0xFF808080);
            control.setX(x + width - control.getWidth());
            control.setY(y);
            Graphics.renderWidget(graphics, control, mouseX, mouseY, partialTick);
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return List.of(control);
        }

        @Override
        public List<? extends NarratableEntry> narratables() {
            return List.of(control);
        }
    }
}
