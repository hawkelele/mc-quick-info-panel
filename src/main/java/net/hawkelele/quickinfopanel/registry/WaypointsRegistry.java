package net.hawkelele.quickinfopanel.registry;

//? if fabric {
//? if >=26.1 {
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents;
//?} else if >=1.21.6 {
/*import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientWorldEvents;
*///?}
//? if >=1.21.6 {
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.hawkelele.quickinfopanel.waypoints.Waypoints;
//?}
//?} else {
/*import net.hawkelele.quickinfopanel.Constants;
import net.hawkelele.quickinfopanel.waypoints.Waypoints;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
//? if >=1.20.5 {
import net.neoforged.fml.common.EventBusSubscriber;
//?} else {
/^import net.neoforged.fml.common.Mod.EventBusSubscriber;
^///?}
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
*///?}

public class WaypointsRegistry {
    //? if fabric {
    public static void registerWaypointsRefreshCallback() {
        //? if >=1.21.6 {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, minecraft) -> Waypoints.refresh(minecraft));
        //?}
        //? if >=26.1 {
        ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.register((minecraft, level) -> Waypoints.refresh(minecraft));
        //?} else if >=1.21.6 {
        /*ClientWorldEvents.AFTER_CLIENT_WORLD_CHANGE.register((minecraft, level) -> Waypoints.refresh(minecraft));
        *///?}
    }
    //?} else {
    /*@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
    private static class WaypointsRefreshSubscriber {
        public static void register() {
            new WaypointsRefreshSubscriber();
        }

        @SubscribeEvent
        public static void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
            Waypoints.refresh(Minecraft.getInstance());
        }

        @SubscribeEvent
        public static void onClone(ClientPlayerNetworkEvent.Clone event) {
            Waypoints.refresh(Minecraft.getInstance());
        }
    }

    public static void registerWaypointsRefreshCallback() {
        WaypointsRefreshSubscriber.register();
    }
    *///?}
}
