package net.hawkelele.quickinfopanel.registry;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.network.SharedWaypointsClient;
import net.hawkelele.quickinfopanel.network.SharedWaypointsPayload;
import net.hawkelele.quickinfopanel.network.SharedWaypointsServer;
import net.minecraft.server.level.ServerPlayer;
//? if fabric {
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
//?} else {
/*import net.hawkelele.quickinfopanel.Constants;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
//? if >=1.21.9 {
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
//?} else {
/^import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
^///?}
*///?}

public class SharingRegistry {
    //? if fabric {
    public static void registerSharing() {
        //? if >=26.1 {
        PayloadTypeRegistry.clientboundPlay().register(SharedWaypointsPayload.TYPE, SharedWaypointsPayload.CODEC);
        PayloadTypeRegistry.serverboundPlay().register(SharedWaypointsPayload.TYPE, SharedWaypointsPayload.CODEC);
        //?} else {
        /*PayloadTypeRegistry.playS2C().register(SharedWaypointsPayload.TYPE, SharedWaypointsPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(SharedWaypointsPayload.TYPE, SharedWaypointsPayload.CODEC);
        *///?}
        ServerPlayNetworking.registerGlobalReceiver(SharedWaypointsPayload.TYPE, (payload, context) -> SharedWaypointsServer.receiveFromGuest(context.player(), payload.json()));
        ServerTickEvents.END_SERVER_TICK.register(SharedWaypointsServer::tick);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> SharedWaypointsServer.join(server, handler.getPlayer()));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> SharedWaypointsServer.leave(handler.getPlayer()));
    }

    public static void registerSharingClient() {
        ClientPlayNetworking.registerGlobalReceiver(SharedWaypointsPayload.TYPE, (payload, context) -> SharedWaypointsClient.receive(payload.json()));
        ClientPlayConnectionEvents.JOIN.register((handler, sender, minecraft) -> SharedWaypointsClient.sendOwn(minecraft));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, minecraft) -> SharedWaypointsClient.clear());
    }

    public static void send(ServerPlayer player, String json) {
        if (ServerPlayNetworking.canSend(player, SharedWaypointsPayload.TYPE)) {
            ServerPlayNetworking.send(player, new SharedWaypointsPayload(json));
        }
    }

    public static void sendToServer(String json) {
        if (ClientPlayNetworking.canSend(SharedWaypointsPayload.TYPE)) {
            ClientPlayNetworking.send(new SharedWaypointsPayload(json));
        }
    }
    //?} else {
    /*public static void registerSharing() {
    }

    public static void registerSharingClient() {
    }

    public static void send(ServerPlayer player, String json) {
        if (player.connection.hasChannel(SharedWaypointsPayload.TYPE)) {
            PacketDistributor.sendToPlayer(player, new SharedWaypointsPayload(json));
        }
    }

    public static void sendToServer(String json) {
        if (Minecraft.getInstance().getConnection() != null && Minecraft.getInstance().getConnection().hasChannel(SharedWaypointsPayload.TYPE)) {
            //? if >=1.21.9 {
            ClientPacketDistributor.sendToServer(new SharedWaypointsPayload(json));
            //?} else {
            /^PacketDistributor.sendToServer(new SharedWaypointsPayload(json));
            ^///?}
        }
    }

    @EventBusSubscriber(modid = Constants.MOD_ID)
    private static class PayloadSubscriber {
        @SubscribeEvent
        public static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
            PayloadRegistrar registrar = event.registrar("1").optional();
            IPayloadHandler<SharedWaypointsPayload> handler = (payload, context) -> context.enqueueWork(() -> {
                if (context.player() instanceof ServerPlayer player) {
                    SharedWaypointsServer.receiveFromGuest(player, payload.json());
                } else {
                    SharedWaypointsClient.receive(payload.json());
                }
            });
            //? if >=1.21.9 {
            registrar.playBidirectional(SharedWaypointsPayload.TYPE, SharedWaypointsPayload.CODEC, handler, handler);
            //?} else {
            /^// This jar also runs on 1.21.8, where NeoForge needs the client handler passed separately
            try {
                PayloadRegistrar.class.getMethod("playBidirectional", CustomPacketPayload.Type.class, StreamCodec.class, IPayloadHandler.class, IPayloadHandler.class)
                        .invoke(registrar, SharedWaypointsPayload.TYPE, SharedWaypointsPayload.CODEC, handler, handler);
            } catch (NoSuchMethodException exception) {
                registrar.playBidirectional(SharedWaypointsPayload.TYPE, SharedWaypointsPayload.CODEC, handler);
            } catch (ReflectiveOperationException exception) {
                throw new IllegalStateException(exception);
            }
            ^///?}
        }
    }

    @EventBusSubscriber(modid = Constants.MOD_ID)
    private static class ServerSubscriber {
        @SubscribeEvent
        public static void onServerTick(ServerTickEvent.Post event) {
            SharedWaypointsServer.tick(event.getServer());
        }

        @SubscribeEvent
        public static void onLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
            if (event.getEntity() instanceof ServerPlayer player) {
                SharedWaypointsServer.join(ServerLifecycleHooks.getCurrentServer(), player);
            }
        }

        @SubscribeEvent
        public static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
            if (event.getEntity() instanceof ServerPlayer player) {
                SharedWaypointsServer.leave(player);
            }
        }
    }

    @EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
    private static class ClientSubscriber {
        @SubscribeEvent
        public static void onLoggingIn(ClientPlayerNetworkEvent.LoggingIn event) {
            SharedWaypointsClient.sendOwn(Minecraft.getInstance());
        }

        @SubscribeEvent
        public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
            SharedWaypointsClient.clear();
        }
    }
    *///?}
}
//?}
