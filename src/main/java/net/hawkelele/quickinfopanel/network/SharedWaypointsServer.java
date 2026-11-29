package net.hawkelele.quickinfopanel.network;

//? if >=1.21.6 {
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.hawkelele.quickinfopanel.Constants;
import net.hawkelele.quickinfopanel.config.Config;
import net.hawkelele.quickinfopanel.data.Waypoint;
import net.hawkelele.quickinfopanel.data.WaypointStore;
import net.hawkelele.quickinfopanel.registry.SharingRegistry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.server.level.ServerPlayer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static net.hawkelele.quickinfopanel.network.SharedWaypoints.HOST;
import static net.hawkelele.quickinfopanel.network.SharedWaypoints.MAX_LENGTH;
import static net.hawkelele.quickinfopanel.network.SharedWaypoints.NONE;

public class SharedWaypointsServer {
    private static final Path SERVER_FILE = Paths.get("config/quickinfopanel/server_waypoints.json");
    private static final int CHECK_TICKS = 20;

    private static int ticks = 0;
    private static boolean checkNow = false;
    private static boolean changed = false;
    private static Path checkedFile;
    private static long checkedTime = -1;
    private static String fileJson = NONE;

    private static final Map<String, String> GUESTS = new LinkedHashMap<>();

    public static void tick(MinecraftServer server) {
        if (++ticks < CHECK_TICKS && !checkNow) {
            return;
        }
        ticks = 0;
        if (!server.isPublished() && !GUESTS.isEmpty()) {
            GUESTS.clear();
        }
        Path file = source(server);
        long time = modifiedTime(file);
        if (checkNow || !Objects.equals(file, checkedFile) || time != checkedTime) {
            checkNow = false;
            checkedFile = file;
            checkedTime = time;
            String current = read(file);
            if (!current.equals(fileJson)) {
                fileJson = current;
                changed = true;
            }
        }
        if (changed) {
            changed = false;
            Map<String, JsonElement> owners = owners();
            server.getPlayerList().getPlayers().forEach(player -> send(player, owners));
        }
    }

    public static void join(MinecraftServer server, ServerPlayer player) {
        String current = read(source(server));
        if (!current.equals(fileJson)) {
            fileJson = current;
            changed = true;
        }
        // The joining player isn't in the player list yet when this runs
        send(player, owners());
    }

    public static void leave(ServerPlayer player) {
        if (GUESTS.remove(player.getName().getString()) != null) {
            changed = true;
        }
    }

    public static void receiveFromGuest(ServerPlayer player, String json) {
        MinecraftServer server = player.level().getServer();
        if (server == null || server.isDedicatedServer() || !server.isPublished()) {
            return;
        }
        if (json.equals(NONE)) {
            GUESTS.remove(player.getName().getString());
        } else {
            GUESTS.put(player.getName().getString(), json);
        }
        changed = true;
    }

    public static void checkNow() {
        checkNow = true;
    }

    private static Map<String, JsonElement> owners() {
        Map<String, JsonElement> owners = new LinkedHashMap<>();
        addOwner(owners, HOST, fileJson);
        GUESTS.forEach((name, json) -> addOwner(owners, name, json));
        return owners;
    }

    private static void addOwner(Map<String, JsonElement> owners, String owner, String json) {
        List<Waypoint> waypoints = SharedWaypoints.sanitize(json);
        if (!waypoints.isEmpty()) {
            owners.put(owner, JsonParser.parseString(WaypointStore.toJson(waypoints)));
        }
    }

    private static void send(ServerPlayer player, Map<String, JsonElement> owners) {
        JsonObject json = new JsonObject();
        owners.forEach((owner, waypoints) -> {
            if (!owner.equals(player.getName().getString())) {
                json.add(owner, waypoints);
            }
        });
        String text = json.toString();
        if (text.length() > MAX_LENGTH) {
            Constants.LOG.warn("Not sharing waypoints with {}: they're over {} characters", player.getName().getString(), MAX_LENGTH);
            return;
        }
        SharingRegistry.send(player, text);
    }

    private static Path source(MinecraftServer server) {
        return server.isDedicatedServer() ? SERVER_FILE
                : server.isPublished() && Config.read().shareLanWaypoints ? WaypointStore.worldFile(server.getWorldPath(LevelResource.ROOT)) : null;
    }

    private static long modifiedTime(Path file) {
        try {
            return file != null && Files.exists(file) ? Files.getLastModifiedTime(file).toMillis() : -1;
        } catch (IOException exception) {
            return -1;
        }
    }

    private static String read(Path file) {
        if (file == null || !Files.exists(file)) {
            return NONE;
        }
        try {
            String json = Files.readString(file);
            if (json.length() > MAX_LENGTH) {
                Constants.LOG.warn("Not sharing {}: it's over {} characters", file, MAX_LENGTH);
                return NONE;
            }
            return json;
        } catch (IOException exception) {
            Constants.LOG.error("Failed to read shared waypoints from {}", file, exception);
            return fileJson;
        }
    }
}
//?}
