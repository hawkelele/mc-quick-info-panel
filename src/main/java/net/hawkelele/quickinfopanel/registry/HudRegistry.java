package net.hawkelele.quickinfopanel.registry;

import net.hawkelele.quickinfopanel.Constants;
import net.hawkelele.quickinfopanel.gui.Graphics;
import net.hawkelele.quickinfopanel.gui.layouts.RootLayout;
import net.minecraft.client.gui.GuiGraphicsExtractor;
//? if fabric {
//? if >=1.21.6 {
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
//? if >=1.21.9
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudStatusBarHeightRegistry;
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
import net.neoforged.bus.api.SubscribeEvent;
//? if >=1.20.5 {
import net.neoforged.fml.common.EventBusSubscriber;
//?} else {
/^import net.neoforged.fml.common.Mod.EventBusSubscriber;
^///?}
//? if >=1.20.5 {
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
//?} else {
/^import net.neoforged.neoforge.client.event.RegisterGuiOverlaysEvent;
import net.neoforged.neoforge.client.gui.overlay.VanillaGuiOverlay;
^///?}
*///?}
//? if >=26.4 {
import net.hawkelele.quickinfopanel.config.Config;
import net.minecraft.client.Minecraft;

import java.util.function.Consumer;
//?}

public class HudRegistry {
    //? if >=26.4 {
    // From 26.4 the hotbar covers the arrows under the locator bar markers, so the markers draw after it
    private static Consumer<GuiGraphicsExtractor> locatorMarkers;

    private static void deferLocatorMarkers(GuiGraphicsExtractor graphics, Consumer<GuiGraphicsExtractor> markers) {
        Minecraft minecraft = Minecraft.getInstance();
        // Spectators have no hotbar to draw after
        if (!Config.read().enableWaypoints || minecraft.player == null || minecraft.player.isSpectator()) {
            markers.accept(graphics);
            return;
        }
        locatorMarkers = markers;
    }

    private static void drawLocatorMarkers(GuiGraphicsExtractor graphics) {
        if (locatorMarkers == null) return;
        Consumer<GuiGraphicsExtractor> markers = locatorMarkers;
        locatorMarkers = null;
        markers.accept(graphics);
    }
    //?}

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

    //? if >=1.21.9 {
    // Empty elements above every status bar, so Fabric reports the height of everything stacked below them
    private static final Identifier LEFT_STATUS_BARS = Constants.id("left_status_bars");
    private static final Identifier RIGHT_STATUS_BARS = Constants.id("right_status_bars");

    public static int statusBarHeight() {
        try {
            return Math.max(HudStatusBarHeightRegistry.getHeight(LEFT_STATUS_BARS), HudStatusBarHeightRegistry.getHeight(RIGHT_STATUS_BARS));
        } catch (IllegalStateException | IllegalArgumentException exception) {
            return -1;
        }
    }
    //?}

    public static void registerHud() {
        //? if >=26.4 {
        HudElementRegistry.replaceElement(VanillaHudElements.INFO_BAR_FOREGROUND, markers ->
                graphics -> deferLocatorMarkers(graphics, markers::extractRenderState));
        HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, Constants.id("locator_markers"), HudRegistry::drawLocatorMarkers);
        //?}
        //? if >=1.21.9 {
        //? if >=26.4 {
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, LEFT_STATUS_BARS, graphics -> {});
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, RIGHT_STATUS_BARS, graphics -> {});
        //?} else {
        /*HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, LEFT_STATUS_BARS, (graphics, deltaTracker) -> {});
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, RIGHT_STATUS_BARS, (graphics, deltaTracker) -> {});
        *///?}
        HudStatusBarHeightRegistry.addLeft(LEFT_STATUS_BARS, player -> 0);
        HudStatusBarHeightRegistry.addRight(RIGHT_STATUS_BARS, player -> 0);
        //?}
        //? if >=1.21.6 {
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Constants.id("qip"), new HudPanel(
                new RootLayout()
        ));
        //?} else if >=1.21.4 {
        /*// HudElementRegistry only exists from 1.21.6
        HudLayerRegistrationCallback.EVENT.register(layers -> layers.attachLayerBefore(IdentifiedLayer.CHAT, Constants.id("qip"), new HudPanel(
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
    /*//? if >=1.21.4 {
    @EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
    //?} else {
    /^// NeoForge only picks the bus from the event type from 21.4, so the HUD layers name the mod bus
    @EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    ^///?}
    private static class GuiRenderSubscriber {
        public static void register() {
            new GuiRenderSubscriber();
        }

        //? if >=1.20.5 {
        @SubscribeEvent
        public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
            //? if >=26.4 {
            event.wrapLayer(VanillaGuiLayers.CONTEXTUAL_INFO_BAR, markers ->
                    graphics -> deferLocatorMarkers(graphics, markers::render));
            event.registerAbove(VanillaGuiLayers.HOTBAR, Constants.id("locator_markers"), HudRegistry::drawLocatorMarkers);
            event.registerBelow(VanillaGuiLayers.CHAT, Constants.id("qip"), GuiRenderSubscriber::render);
            //?} else {
            /^event.registerBelow(VanillaGuiLayers.CHAT, Constants.id("qip"), (graphics, deltaTracker) -> render(graphics));
            ^///?}
        }
        //?} else {
        /^@SubscribeEvent
        public static void onRegisterGuiOverlays(RegisterGuiOverlaysEvent event) {
            event.registerBelow(VanillaGuiOverlay.CHAT_PANEL.id(), Constants.id("qip"), (gui, graphics, partialTick, width, height) -> render(graphics));
        }
        ^///?}

        private static void render(GuiGraphicsExtractor graphics) {
            Graphics.register(graphics);
            new RootLayout().render();
        }
    }

    public static void registerHud() {
        GuiRenderSubscriber.register();
    }
    *///?}
}
