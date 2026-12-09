package net.hawkelele.quickinfopanel.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
//? if >=26.4 {
import net.minecraft.client.gui.GuiPipeline;
//?} else if >=1.21.6 {
/*import net.minecraft.client.renderer.RenderPipelines;
*///?} else if >=1.21.2 {
/*import net.minecraft.client.renderer.RenderType;
*///?} else {
/*import com.mojang.blaze3d.systems.RenderSystem;
*///?}

public class Graphics {
    private static GuiGraphicsExtractor graphics;

    public static void register(GuiGraphicsExtractor graphics) {
        Graphics.graphics = graphics;
    }

    public static GuiGraphicsExtractor get() throws RuntimeException {
        if (graphics == null) {
            throw new RuntimeException("Couldn't get graphics extractor before initialization");
        }

        return Graphics.graphics;
    }

    public static void text(GuiGraphicsExtractor graphics, Font font, Component text, int x, int y, int color) {
        //? if >=26.1 {
        graphics.text(font, text, x, y, color);
        //?} else {
        /*graphics.drawString(font, text, x, y, color);
        *///?}
    }

    public static void item(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y) {
        //? if >=26.1 {
        graphics.item(stack, x, y);
        //?} else {
        /*graphics.renderItem(stack, x, y);
        *///?}
    }

    public static void renderWidget(GuiGraphicsExtractor graphics, AbstractWidget widget, int mouseX, int mouseY, float partialTick) {
        //? if >=26.4 {
        widget.extractRenderState(graphics);
        //?} else if >=26.1 {
        /*widget.extractRenderState(graphics, mouseX, mouseY, partialTick);
        *///?} else {
        /*widget.render(graphics, mouseX, mouseY, partialTick);
        *///?}
    }

    public static void resizeList(AbstractSelectionList<?> list, int width, int height, int top) {
        //? if >=1.20.5 {
        list.updateSizeAndPosition(width, height, top);
        //?} else {
        /*list.setRectangle(width, height, 0, top);
        *///?}
    }

    public static void blitTinted(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, int size, int color) {
        blitTinted(graphics, texture, x, y, size, size, size, size, color);
    }

    public static void blitTinted(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, int width, int height, int textureWidth, int textureHeight, int color) {
        //? if >=26.4 {
        graphics.blit(GuiPipeline.TEXTURED, texture, x, y, 0, 0, width, height, textureWidth, textureHeight, color);
        //?} else if >=1.21.6 {
        /*graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0, 0, width, height, textureWidth, textureHeight, color);
        *///?} else if >=1.21.2 {
        /*graphics.blit(RenderType::guiTextured, texture, x, y, 0, 0, width, height, textureWidth, textureHeight, color);
        *///?} else {
        /*RenderSystem.enableBlend();
        RenderSystem.setShaderColor((color >> 16 & 0xFF) / 255f, (color >> 8 & 0xFF) / 255f, (color & 0xFF) / 255f, (color >>> 24) / 255f);
        graphics.blit(texture, x, y, 0, 0, width, height, textureWidth, textureHeight);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.disableBlend();
        *///?}
    }
}
