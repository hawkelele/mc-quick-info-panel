package net.hawkelele.quickinfopanel.config;

import net.hawkelele.quickinfopanel.Constants;
import net.hawkelele.quickinfopanel.Platform;
//? if fabric {
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
//?} else {
/*import net.neoforged.neoforge.common.ModConfigSpec;
//? if >=1.21
import net.neoforged.neoforge.common.TranslatableEnum;

import org.apache.commons.lang3.tuple.Pair;
*///?}

public class ConfigStore {
    //? if fabric {
    private static final String PATH = "config/quickinfopanel.json";
    private static Config latestConfig;

    public static Config read() {
        if (latestConfig != null) {
            return latestConfig;
        }

        Config config;
        try {
            Path filepath = Paths.get(PATH);
            if (!Files.exists(filepath)) {
                Files.createFile(filepath);
            }

            try (FileReader reader = new FileReader(PATH)) {
                Gson gson = new GsonBuilder().setPrettyPrinting().create();
                config = gson.fromJson(reader, Config.class);
                if (config == null) {
                    config = new Config();
                    try (FileWriter writer = new FileWriter(PATH)) {
                        gson.toJson(config, writer);
                    }
                }
            }
        } catch (IOException exception) {
            Constants.LOG.error("Failed to read config", exception);
            config = new Config();
        }

        latestConfig = config;
        return config;
    }

    public static void save(Config config) throws IOException {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try (FileWriter writer = new FileWriter(PATH)) {
            gson.toJson(config, writer);
        }

        latestConfig = config;
    }
    //?} else {
    /*private static final ModConfigSpec SPEC;
    private static final NeoForgeConfig BACKING;

    static {
        Pair<NeoForgeConfig, ModConfigSpec> pair = new ModConfigSpec.Builder().configure(NeoForgeConfig::new);
        BACKING = pair.getLeft();
        SPEC = pair.getRight();
    }

    public static Config read() {
        return snapshot();
    }

    public static void save(Config config) {
        BACKING.fromConfig(config);
        SPEC.save();
    }

    public static ModConfigSpec spec() {
        return SPEC;
    }

    public static Config snapshot() {
        return BACKING.toConfig();
    }

    private static class NeoForgeConfig {
        private final ModConfigSpec.ConfigValue<Boolean> displayMainPanel;
        private final ModConfigSpec.ConfigValue<Boolean> displaySecondaryPanel;
        private final ModConfigSpec.EnumValue<NeoForgeLayoutPreset> layout;
        private final ModConfigSpec.ConfigValue<Boolean> showCompassAxis;
        private final ModConfigSpec.ConfigValue<Boolean> enableWaypoints;
        private final ModConfigSpec.ConfigValue<Boolean> showConvertedWaypoints;
        private final ModConfigSpec.ConfigValue<Boolean> showSharedWaypoints;
        private final ModConfigSpec.ConfigValue<Boolean> shareLanWaypoints;
        private final ModConfigSpec.ConfigValue<Boolean> safeWaypointEditMode;
        private final ModConfigSpec.ConfigValue<Boolean> debugBounds;
        private final ModConfigSpec.ConfigValue<Boolean> coordinates;
        private final ModConfigSpec.ConfigValue<Boolean> compass;
        private final ModConfigSpec.ConfigValue<Boolean> clock;
        private final ModConfigSpec.ConfigValue<Boolean> opposite;
        private final ModConfigSpec.ConfigValue<Boolean> biome;
        private final ModConfigSpec.ConfigValue<Boolean> weather;

        private NeoForgeConfig(ModConfigSpec.Builder builder) {
            displayMainPanel = builder.comment("Display the main panel")
                    .translation("settings." + Constants.MOD_ID + ".enable")
                    .define("displayMainPanel", true);
            displaySecondaryPanel = builder.comment("Display the secondary panel")
                    .translation("settings." + Constants.MOD_ID + ".enable-alt-info")
                    .define("displaySecondaryPanel", true);
            layout = builder.comment("Selected layout. Bottom anchored layouts can overlap with the HUD if the window is too small or GUI scaling is too large.")
                    .translation("position." + Constants.MOD_ID + ".label")
                    .defineEnum("layout", NeoForgeLayoutPreset.DEFAULT);
            showCompassAxis = builder.comment("Show which axis you face next to the compass letter, e.g. N (Z-)")
                    .translation("settings." + Constants.MOD_ID + ".compass-axis")
                    .define("showCompassAxis", false);
            enableWaypoints = builder.comment("Show your waypoints on a compass line")
                    .translation("settings." + Constants.MOD_ID + ".waypoints")
                    .define("enableWaypoints", true);
            showConvertedWaypoints = builder.comment("Show Overworld waypoints in the Nether and Nether waypoints in the Overworld, at converted coordinates")
                    .translation("settings." + Constants.MOD_ID + ".converted-waypoints")
                    .define("showConvertedWaypoints", true);
            showSharedWaypoints = builder.comment("Show the waypoints shared by the server or LAN host in the Waypoints tab")
                    .translation("settings." + Constants.MOD_ID + ".shared-waypoints")
                    .define("showSharedWaypoints", true);
            shareLanWaypoints = builder.comment("Share this world's waypoints with players who join it over LAN")
                    .translation("settings." + Constants.MOD_ID + ".share-lan-waypoints")
                    .define("shareLanWaypoints", false);
            safeWaypointEditMode = builder.comment("Require pressing the edit button before changing a waypoint in the Waypoints tab")
                    .translation("settings." + Constants.MOD_ID + ".safe-waypoint-edit")
                    .define("safeWaypointEditMode", false);

            if (Config.isSingleElementHidingEnabled()) {
                builder.push("panels");
                coordinates = builder.comment("Display the coordinates")
                        .translation("settings." + Constants.MOD_ID + ".panels.coordinates")
                        .define("coordinates", true);
                compass = builder.comment("Display the compass")
                        .translation("settings." + Constants.MOD_ID + ".panels.compass")
                        .define("compass", true);
                clock = builder.comment("Display the current time")
                        .translation("settings." + Constants.MOD_ID + ".panels.time")
                        .define("clock", true);
                opposite = builder.comment("Display opposite coordinates")
                        .translation("settings." + Constants.MOD_ID + ".panels.opposite")
                        .define("opposite", true);
                biome = builder.comment("Display the current biome")
                        .translation("settings." + Constants.MOD_ID + ".panels.biome")
                        .define("biome", true);
                weather = builder.comment("Display the weather")
                        .translation("settings." + Constants.MOD_ID + ".panels.weather")
                        .define("weather", true);
                builder.pop();
            } else {
                coordinates = null;
                compass = null;
                clock = null;
                opposite = null;
                biome = null;
                weather = null;
            }

            if (Platform.isDevelopmentEnvironment()) {
                debugBounds = builder.comment("Render debug bounds")
                        .translation("settings." + Constants.MOD_ID + ".debug")
                        .define("debugBounds", false);
            } else {
                debugBounds = builder.define("debugBounds", false);
            }
        }

        private Config toConfig() {
            Config config = new Config();
            config.displayMainPanel = displayMainPanel.get();
            config.displaySecondaryPanel = displaySecondaryPanel.get();
            config.layout = layout.get().preset.id();
            config.showCompassAxis = showCompassAxis.get();
            config.enableWaypoints = enableWaypoints.get();
            config.showConvertedWaypoints = showConvertedWaypoints.get();
            config.showSharedWaypoints = showSharedWaypoints.get();
            config.shareLanWaypoints = shareLanWaypoints.get();
            config.safeWaypointEditMode = safeWaypointEditMode.get();
            config.debugBounds = debugBounds.get();
            if (Config.isSingleElementHidingEnabled()) {
                config.panels.put("coordinates", coordinates.get());
                config.panels.put("compass", compass.get());
                config.panels.put("clock", clock.get());
                config.panels.put("opposite", opposite.get());
                config.panels.put("biome", biome.get());
                config.panels.put("weather", weather.get());
            }
            return config;
        }

        private void fromConfig(Config config) {
            displayMainPanel.set(config.displayMainPanel);
            displaySecondaryPanel.set(config.displaySecondaryPanel);
            layout.set(NeoForgeLayoutPreset.fromPreset(LayoutPreset.fromId(config.layout)));
            showCompassAxis.set(config.showCompassAxis);
            enableWaypoints.set(config.enableWaypoints);
            showConvertedWaypoints.set(config.showConvertedWaypoints);
            showSharedWaypoints.set(config.showSharedWaypoints);
            shareLanWaypoints.set(config.shareLanWaypoints);
            safeWaypointEditMode.set(config.safeWaypointEditMode);
            debugBounds.set(config.debugBounds);
            if (Config.isSingleElementHidingEnabled()) {
                coordinates.set(config.panels.getOrDefault("coordinates", true));
                compass.set(config.panels.getOrDefault("compass", true));
                clock.set(config.panels.getOrDefault("clock", true));
                opposite.set(config.panels.getOrDefault("opposite", true));
                biome.set(config.panels.getOrDefault("biome", true));
                weather.set(config.panels.getOrDefault("weather", true));
            }
        }
    }

    //? if >=1.21 {
    private enum NeoForgeLayoutPreset implements TranslatableEnum {
    //?} else {
    /^private enum NeoForgeLayoutPreset {
    ^///?}
        DEFAULT(LayoutPreset.DEFAULT),
        TOP_LEFT(LayoutPreset.TOP_LEFT),
        TOP_RIGHT(LayoutPreset.TOP_RIGHT),
        BOTTOM_LEFT(LayoutPreset.BOTTOM_LEFT),
        BOTTOM_RIGHT(LayoutPreset.BOTTOM_RIGHT);

        private final LayoutPreset preset;

        NeoForgeLayoutPreset(LayoutPreset preset) {
            this.preset = preset;
        }

        static NeoForgeLayoutPreset fromPreset(LayoutPreset preset) {
            for (NeoForgeLayoutPreset value : values()) {
                if (value.preset == preset) {
                    return value;
                }
            }
            return DEFAULT;
        }

        //? if >=1.21
        @Override
        public net.minecraft.network.chat.Component getTranslatedName() {
            return preset.getTranslatedName();
        }
    }
    *///?}
}
