package net.hawkelele.quickinfopanel.network;

//? if >=1.21.6 {
import io.netty.buffer.ByteBuf;
import net.hawkelele.quickinfopanel.Constants;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record SharedWaypointsPayload(String json) implements CustomPacketPayload {
    public static final Type<SharedWaypointsPayload> TYPE = new Type<>(Constants.id("shared_waypoints"));
    public static final StreamCodec<ByteBuf, SharedWaypointsPayload> CODEC =
            ByteBufCodecs.stringUtf8(SharedWaypoints.MAX_LENGTH).map(SharedWaypointsPayload::new, SharedWaypointsPayload::json);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
//?}
