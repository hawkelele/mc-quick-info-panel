package net.hawkelele.quickinfopanel.registry;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.config.WaypointsShortcut;
import net.hawkelele.quickinfopanel.services.waypoints.WaypointMarkers;
import net.minecraft.client.gui.components.AbstractWidget;
//? if fabric {
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;

import java.util.List;
//?} else {
/*import net.hawkelele.quickinfopanel.Constants;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
*///?}

public class WaypointsRegistry {
    //? if fabric {
    public static void registerWaypointsRefreshCallback() {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, minecraft) -> WaypointMarkers.refresh(minecraft));
        ClientTickEvents.END_CLIENT_TICK.register(WaypointMarkers::tick);
    }

    public static void registerWaypointsShortcut() {
        ScreenEvents.AFTER_INIT.register((minecraft, screen, width, height) -> {
            //? if >=26.1 {
            List<AbstractWidget> widgets = Screens.getWidgets(screen);
            //?} else {
            /*List<AbstractWidget> widgets = Screens.getButtons(screen);
            *///?}
            AbstractWidget shortcut = WaypointsShortcut.create(screen, widgets);
            if (shortcut != null) {
                widgets.add(shortcut);
            }
        });
    }
    //?} else {
    /*@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
    private static class WaypointsSubscriber {
        @SubscribeEvent
        public static void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
            WaypointMarkers.refresh(Minecraft.getInstance());
        }

        @SubscribeEvent
        public static void onClone(ClientPlayerNetworkEvent.Clone event) {
            WaypointMarkers.refresh(Minecraft.getInstance());
        }

        @SubscribeEvent
        public static void onClientTick(ClientTickEvent.Post event) {
            WaypointMarkers.tick(Minecraft.getInstance());
        }

        @SubscribeEvent
        public static void onScreenInit(ScreenEvent.Init.Post event) {
            AbstractWidget shortcut = WaypointsShortcut.create(event.getScreen(), event.getListenersList());
            if (shortcut != null) {
                event.addListener(shortcut);
            }
        }
    }

    // The subscriber above registers itself
    public static void registerWaypointsRefreshCallback() {
    }

    public static void registerWaypointsShortcut() {
    }
    *///?}
}
//?}
