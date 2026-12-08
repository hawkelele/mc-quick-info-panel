package net.hawkelele.quickinfopanel.registry;

import net.hawkelele.quickinfopanel.Constants;
import net.hawkelele.quickinfopanel.gui.Graphics;
import net.hawkelele.quickinfopanel.gui.layouts.RootLayout;
import net.minecraft.client.gui.GuiGraphicsExtractor;
//? if fabric {
//? if >=1.21.6 {
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
//?} else if >=1.21.4 {
/*import net.fabricmc.fabric.api.client.rendering.v1.HudLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.IdentifiedLayer;
import net.minecraft.client.gui.LayeredDraw;
*///?} else {
/*import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
*///?}
import net.hawkelele.quickinfopanel.gui.core.elements.Element;
//? if >=1.21
import net.minecraft.client.DeltaTracker;
import net.minecraft.resources.Identifier;
//?} else {
/*import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
//? if >=1.20.5 {
import net.neoforged.fml.common.EventBusSubscriber;
//?} else {
/^import net.neoforged.fml.common.Mod.EventBusSubscriber;
^///?}
import net.neoforged.neoforge.client.event.RenderGuiEvent;
*///?}

public class HudRegistry {
    //? if fabric {
    //? if >=1.21.6 {
    private static class HudPanel implements HudElement {
    //?} else if >=1.21.4 {
    /*private static class HudPanel implements LayeredDraw.Layer {
    *///?} else {
    /*private static class HudPanel implements HudRenderCallback {
    *///?}
        private Element rootElement;

        public HudPanel(Element element) {
            this.rootElement = element;
        }

        @Override
        //? if >=26.4 {
        public void extractRenderState(GuiGraphicsExtractor graphics) {
        //?} else if >=26.1 {
        /*public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        *///?} else if >=1.21.4 {
        /*public void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        *///?} else if >=1.21 {
        /*public void onHudRender(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        *///?} else {
        /*// The partial tick is a plain float before 1.21
        public void onHudRender(GuiGraphicsExtractor graphics, float tickDelta) {
        *///?}
            Graphics.register(graphics);
            rootElement.render(0, 0);
        }
    }

    public static void registerHud() {
        //? if >=1.21.6 {
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "qip"), new HudPanel(
                new RootLayout()
        ));
        //?} else if >=1.21.4 {
        /*// HudElementRegistry only exists from 1.21.6
        HudLayerRegistrationCallback.EVENT.register(layers -> layers.attachLayerBefore(IdentifiedLayer.CHAT, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "qip"), new HudPanel(
                new RootLayout()
        )));
        *///?} else {
        /*// HUD layers can only be ordered from 1.21.4, so the panel draws after the vanilla HUD
        HudRenderCallback.EVENT.register(new HudPanel(
                new RootLayout()
        ));
        *///?}
    }
    //?} else {
    /*@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
    private static class GuiRenderSubscriber {
        public static void register() {
            new GuiRenderSubscriber();
        }

        @SubscribeEvent(priority = EventPriority.LOW)
        public static void onRenderGui(RenderGuiEvent.Post event) {
            GuiGraphicsExtractor graphics = event.getGuiGraphics();
            Graphics.register(graphics);
            new RootLayout().render();
        }
    }

    public static void registerHud() {
        GuiRenderSubscriber.register();
    }
    *///?}
}
