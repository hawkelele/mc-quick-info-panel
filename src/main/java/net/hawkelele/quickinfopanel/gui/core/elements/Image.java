package net.hawkelele.quickinfopanel.gui.core.elements;

import net.hawkelele.quickinfopanel.Constants;
import net.hawkelele.quickinfopanel.gui.Graphics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class Image extends Element {
    Font font = Minecraft.getInstance().font;

    protected int width = font.lineHeight;
    protected int height = font.lineHeight;

    protected String path;

    public Image(String path) {
        this.path = path;
    }

    @Override
    int getWidth() {
        return width;
    }

    @Override
    int getHeight() {
        return height;
    }

    @Override
    public void render(int x, int y) {
        GuiGraphicsExtractor context = Graphics.get();
        Graphics.blitTinted(context, Constants.id(path), x, y, width, height, width, height, 0xFFFFFFFF);
        renderDebugBounds(x, y, 0xFF4488FF);
    }
}
