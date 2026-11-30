package net.hawkelele.quickinfopanel.gui.widgets.screen;

import net.hawkelele.quickinfopanel.gui.Graphics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;

import java.util.List;

public class SettingsList extends ContainerObjectSelectionList<ListEntry> {
    private static final int ROW_WIDTH = 280;

    public SettingsList(Minecraft minecraft) {
        super(minecraft, 0, 0, 0, 24);
    }

    @Override
    public int getRowWidth() {
        return ROW_WIDTH;
    }

    public SettingsList section(Component title) {
        addEntry(new TitleEntry(title, 10));
        return this;
    }

    public SettingsList option(Component label, AbstractWidget control) {
        addEntry(new Option(label, control));
        return this;
    }

    private class Option extends ListEntry {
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
