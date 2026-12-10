package net.hawkelele.quickinfopanel.network;

//? if >=1.21.6 {
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.hawkelele.quickinfopanel.Constants;
import net.hawkelele.quickinfopanel.config.Config;
import net.hawkelele.quickinfopanel.data.Waypoint;
import net.hawkelele.quickinfopanel.data.WaypointStore;
import net.hawkelele.quickinfopanel.registry.SharingRegistry;
import net.hawkelele.quickinfopanel.services.waypoints.WaypointMarkers;
import net.hawkelele.quickinfopanel.services.waypoints.Waypoints;
import net.minecraft.client.Minecraft;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static net.hawkelele.quickinfopanel.network.SharedWaypoints.HOST;
import static net.hawkelele.quickinfopanel.network.SharedWaypoints.MAX_UPLOAD_BYTES;
import static net.hawkelele.quickinfopanel.network.SharedWaypoints.NONE;

public class SharedWaypointsClient {
    private static final List<Waypoint> RECEIVED = new ArrayList<>();
    private static Set<String> shown = new HashSet<>();
    private static String sentOwn;
    private static int version = 0;

    public static void receive(String json) {
        Minecraft minecraft = Minecraft.getInstance();
        boolean host = minecraft.getSingleplayerServer() != null;
        RECEIVED.clear();
        try {
            for (Map.Entry<String, JsonElement> entry : JsonParser.parseString(json).getAsJsonObject().entrySet()) {
                if (host && entry.getKey().equals(HOST)) {
                    continue;
                }
                for (Waypoint waypoint : SharedWaypoints.sanitize(entry.getValue().toString())) {
                    waypoint.owner = entry.getKey();
                    RECEIVED.add(waypoint);
                }
            }
        } catch (Exception exception) {
            Constants.LOG.error("Failed to read shared waypoints", exception);
        }
        shown = WaypointStore.loadShownShared(minecraft);
        RECEIVED.forEach(waypoint -> waypoint.visible = shown.contains(waypoint.key()));
        version++;
        WaypointMarkers.refresh(minecraft);
    }

    public static void sendOwn(Minecraft minecraft) {
        if (minecraft.getSingleplayerServer() != null || minecraft.getCurrentServer() == null || !minecraft.getCurrentServer().isLan()) {
            return;
        }
        String json = Config.read().enableWaypoints && Config.read().shareLanWaypoints ? WaypointStore.toJson(WaypointStore.load(minecraft)) : NONE;
        if (json.getBytes(StandardCharsets.UTF_8).length > MAX_UPLOAD_BYTES) {
            Constants.LOG.warn("Not sharing your waypoints: they're over {} bytes", MAX_UPLOAD_BYTES);
            return;
        }
        if (!json.equals(sentOwn) && (sentOwn != null || !json.equals(NONE))) {
            sentOwn = json;
            SharingRegistry.sendToServer(json);
        }
    }

    public static void clear() {
        RECEIVED.clear();
        shown.clear();
        sentOwn = null;
        version++;
    }

    public static int version() {
        return version;
    }

    public static List<Waypoint> received() {
        return Config.read().enableWaypoints && Config.read().showSharedWaypoints ? RECEIVED : List.of();
    }

    public static void setShown(Minecraft minecraft, Waypoint waypoint, boolean value) {
        waypoint.visible = value;
        if (value) {
            shown.add(waypoint.key());
        } else {
            shown.remove(waypoint.key());
        }
        WaypointStore.saveShownShared(minecraft, shown);
        WaypointMarkers.refresh(minecraft);
    }
}
//?}
