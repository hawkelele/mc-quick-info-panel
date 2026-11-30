package net.hawkelele.quickinfopanel.registry;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.config.Config;
import net.hawkelele.quickinfopanel.services.waypoints.WaypointMarkers;
import net.hawkelele.quickinfopanel.services.waypoints.Waypoints;
import net.minecraft.client.Minecraft;
//? if fabric {
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
//?} else {
/*import net.hawkelele.quickinfopanel.Constants;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
*///?}

public class WaypointsRegistry {
    public static void registerConfigListener() {
        Config.onChange(() -> {
            // NeoForge loads the config before the game exists
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft != null) {
                minecraft.execute(() -> Waypoints.changed(minecraft));
            }
        });
    }

    //? if fabric {
    public static void registerWaypointsRefreshCallback() {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, minecraft) -> WaypointMarkers.refresh(minecraft));
        ClientTickEvents.END_CLIENT_TICK.register(WaypointMarkers::tick);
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
    }

    // The subscriber above registers itself
    public static void registerWaypointsRefreshCallback() {
    }
    *///?}
}
//?}
