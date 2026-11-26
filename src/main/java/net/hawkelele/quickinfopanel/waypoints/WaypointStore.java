package net.hawkelele.quickinfopanel.waypoints;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.hawkelele.quickinfopanel.Constants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class WaypointStore {
    private static final String PATH = "config/quickinfopanel/waypoints";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static List<Waypoint> load(Minecraft minecraft) {
        Path file = file(minecraft);
        if (file == null || !Files.exists(file)) {
            return new ArrayList<>();
        }

        try (Reader reader = Files.newBufferedReader(file)) {
            Waypoint[] read = GSON.fromJson(reader, Waypoint[].class);
            List<Waypoint> waypoints = read != null ? new ArrayList<>(Arrays.asList(read)) : new ArrayList<>();
            waypoints.removeIf(waypoint -> waypoint == null);

            boolean missingIds = false;
            for (Waypoint waypoint : waypoints) {
                if (waypoint.id == null || waypoint.id.isBlank()) {
                    waypoint.id = UUID.randomUUID().toString();
                    missingIds = true;
                }
            }
            waypoints.sort(Comparator.comparingLong(waypoint -> waypoint.created));
            if (missingIds) {
                save(minecraft, waypoints);
            }
            return waypoints;
        } catch (Exception exception) {
            Constants.LOG.error("Failed to read waypoints from {}", file, exception);
            return new ArrayList<>();
        }
    }

    public static void save(Minecraft minecraft, List<Waypoint> waypoints) {
        Path file = file(minecraft);
        if (file == null) {
            return;
        }

        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file)) {
                GSON.toJson(waypoints, writer);
            }
        } catch (IOException exception) {
            Constants.LOG.error("Failed to save waypoints to {}", file, exception);
        }
    }

    public static boolean isAvailable(Minecraft minecraft) {
        return file(minecraft) != null;
    }

    private static Path file(Minecraft minecraft) {
        IntegratedServer singleplayer = minecraft.getSingleplayerServer();
        if (singleplayer != null) {
            Path world = singleplayer.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
            return Paths.get(PATH, "singleplayer", fileName(world.getFileName().toString()));
        }

        ServerData server = minecraft.getCurrentServer();
        if (server == null || server.isRealm()) {
            return null;
        }
        if (server.isLan()) {
            String key = server.name != null && !server.name.isBlank() ? server.name : server.ip;
            return Paths.get(PATH, "lan", fileName(key));
        }
        return Paths.get(PATH, "multiplayer", fileName(server.ip));
    }

    private static String fileName(String key) {
        return key.replaceAll("[\\\\/:*?\"<>|]", "_") + ".json";
    }
}
