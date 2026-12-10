package net.hawkelele.quickinfopanel.gui.widgets.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;

// A list row that draws itself at its own position, whatever the version calls the render method
public abstract class ListEntry extends ContainerObjectSelectionList.Entry<ListEntry> {
    //? if >=26.4 {
    @Override
    public void extractContent(GuiGraphicsExtractor graphics, boolean hovered) {
        draw(graphics, getContentX(), getContentY(), getContentWidth(), graphics.mouseX(), graphics.mouseY(), 0);
    }
    //?} else if >=26.1 {
    /*@Override
    public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
        draw(graphics, getContentX(), getContentY(), getContentWidth(), mouseX, mouseY, partialTick);
    }
    *///?} else if >=1.21.9 {
    /*@Override
    public void renderContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick) {
        draw(graphics, getContentX(), getContentY(), getContentWidth(), mouseX, mouseY, partialTick);
    }
    *///?} else {
    /*@Override
    public void render(GuiGraphicsExtractor graphics, int index, int top, int left, int width, int height, int mouseX, int mouseY, boolean hovered, float partialTick) {
        draw(graphics, left, top, width, mouseX, mouseY, partialTick);
    }
    *///?}

    protected abstract void draw(GuiGraphicsExtractor graphics, int x, int y, int width, int mouseX, int mouseY, float partialTick);
}
