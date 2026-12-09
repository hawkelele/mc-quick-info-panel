package net.hawkelele.quickinfopanel.data;

//? if >=1.21.6 {
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.hawkelele.quickinfopanel.Constants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class WaypointStore {
    private static final String PATH = "config/quickinfopanel/waypoints";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Gson COMPACT_GSON = new Gson();

    public static List<Waypoint> load(Minecraft minecraft) {
        Path file = file(minecraft);
        if (file == null || !Files.exists(file)) {
            return new ArrayList<>();
        }

        try {
            List<Waypoint> waypoints = read(file);
            waypoints.sort(Comparator.comparingLong(waypoint -> waypoint.created));
            return waypoints;
        } catch (Exception exception) {
            Constants.LOG.error("Failed to read waypoints from {}", file, exception);
            return new ArrayList<>();
        }
    }

    public static List<Waypoint> read(Path file) throws IOException {
        try (Reader reader = Files.newBufferedReader(file)) {
            return read(reader);
        }
    }

    public static String toJson(List<Waypoint> waypoints) {
        return COMPACT_GSON.toJson(waypoints);
    }

    public static List<Waypoint> parse(String json) {
        return read(new StringReader(json));
    }

    private static List<Waypoint> read(Reader reader) {
        JsonElement json = JsonParser.parseReader(reader);
        // Old test files wrap the list in an object under "markers"
        if (json.isJsonObject()) {
            json = json.getAsJsonObject().get("markers");
            if (json != null && json.isJsonArray()) {
                for (JsonElement marker : json.getAsJsonArray()) {
                    if (marker.isJsonObject() && !marker.getAsJsonObject().has("created") && marker.getAsJsonObject().has("timestamp")) {
                        marker.getAsJsonObject().add("created", marker.getAsJsonObject().get("timestamp"));
                    }
                }
            }
        }
        Waypoint[] read = json != null ? GSON.fromJson(json, Waypoint[].class) : null;
        List<Waypoint> waypoints = read != null ? new ArrayList<>(Arrays.asList(read)) : new ArrayList<>();
        waypoints.removeIf(waypoint -> waypoint == null);
        // Hand-written files can leave ids out; taken from the content so they stay the same on every read
        waypoints.stream().filter(waypoint -> waypoint.id == null || waypoint.id.isBlank()).forEach(waypoint -> waypoint.id =
                UUID.nameUUIDFromBytes((waypoint.name + " " + waypoint.coordinates() + " " + waypoint.dimension).getBytes(StandardCharsets.UTF_8)).toString());
        return waypoints;
    }

    public static void save(Minecraft minecraft, List<Waypoint> waypoints) {
        Path file = file(minecraft);
        if (file == null) {
            return;
        }

        write(file, waypoints);
    }

    public static boolean isAvailable(Minecraft minecraft) {
        return file(minecraft) != null;
    }

    private static Path file(Minecraft minecraft) {
        // Never passed on as a MinecraftServer: the type check would load IntegratedServer, which a dedicated server can't
        if (minecraft.getSingleplayerServer() != null) {
            return worldFile(minecraft.getSingleplayerServer().getWorldPath(LevelResource.ROOT));
        }

        ServerData server = minecraft.getCurrentServer();
        if (server == null) {
            return null;
        }
        // Realms connect through a different address each session, so they're keyed by the realm's name
        if (server.isRealm()) {
            return server.name != null && !server.name.isBlank() ? Paths.get(PATH, "realms", fileName(server.name)) : null;
        }
        if (server.isLan()) {
            String key = server.name != null && !server.name.isBlank() ? server.name : server.ip;
            return Paths.get(PATH, "lan", fileName(key));
        }
        return Paths.get(PATH, "multiplayer", fileName(server.ip));
    }

    public static Path worldFile(Path world) {
        Path normalized = world.toAbsolutePath().normalize();
        return Paths.get(PATH, "singleplayer", fileName(normalized.getFileName().toString()));
    }

    public static Set<String> loadShownShared(Minecraft minecraft) {
        Path file = sharedFile(minecraft);
        if (file == null || !Files.exists(file)) {
            return new HashSet<>();
        }
        try (Reader reader = Files.newBufferedReader(file)) {
            String[] ids = GSON.fromJson(reader, String[].class);
            return ids != null ? new HashSet<>(Arrays.asList(ids)) : new HashSet<>();
        } catch (Exception exception) {
            Constants.LOG.error("Failed to read shown shared waypoints from {}", file, exception);
            return new HashSet<>();
        }
    }

    public static void saveShownShared(Minecraft minecraft, Set<String> ids) {
        Path file = sharedFile(minecraft);
        if (file == null) {
            return;
        }
        write(file, ids);
    }

    public static String loadDismissedDeath(Minecraft minecraft) {
        Path file = sidecarFile(minecraft, ".death.json");
        if (file == null || !Files.exists(file)) {
            return null;
        }
        try (Reader reader = Files.newBufferedReader(file)) {
            return GSON.fromJson(reader, String.class);
        } catch (Exception exception) {
            Constants.LOG.error("Failed to read the dismissed death marker from {}", file, exception);
            return null;
        }
    }

    public static void saveDismissedDeath(Minecraft minecraft, String key) {
        Path file = sidecarFile(minecraft, ".death.json");
        if (file != null) {
            write(file, key);
        }
    }

    private static void write(Path file, Object value) {
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file)) {
                GSON.toJson(value, writer);
            }
        } catch (IOException exception) {
            Constants.LOG.error("Failed to save {}", file, exception);
        }
    }

    private static Path sharedFile(Minecraft minecraft) {
        return sidecarFile(minecraft, ".shared.json");
    }

    private static Path sidecarFile(Minecraft minecraft, String suffix) {
        Path file = file(minecraft);
        return file != null ? file.resolveSibling(file.getFileName().toString().replace(".json", suffix)) : null;
    }

    private static String fileName(String key) {
        return key.replaceAll("[\\\\/:*?\"<>|]", "_") + ".json";
    }
}
//?}
