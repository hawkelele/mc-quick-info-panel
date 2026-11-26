package net.hawkelele.quickinfopanel.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.hawkelele.quickinfopanel.Constants;
import net.hawkelele.quickinfopanel.config.Config;
import net.hawkelele.quickinfopanel.config.LayoutPreset;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
//? if >=1.21.6 {
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.hawkelele.quickinfopanel.waypoints.Waypoint;
import net.hawkelele.quickinfopanel.waypoints.Waypoints;
import net.minecraft.core.BlockPos;
//?}

import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

public final class QipCommands {
    private QipCommands() {
    }

    public static <S extends SharedSuggestionProvider> void register(CommandDispatcher<S> dispatcher, CommandBuildContext context) {
        LiteralArgumentBuilder<S> toggle = LiteralArgumentBuilder.<S>literal("toggle")
                .then(LiteralArgumentBuilder.<S>literal("main").executes(ctx -> toggle(ToggleTarget.MAIN)))
                .then(LiteralArgumentBuilder.<S>literal("secondary").executes(ctx -> toggle(ToggleTarget.SECONDARY)))
                .then(LiteralArgumentBuilder.<S>literal("axis").executes(ctx -> toggle(ToggleTarget.AXIS)))
                .then(LiteralArgumentBuilder.<S>literal("debug").executes(ctx -> toggle(ToggleTarget.DEBUG)));

        if (Config.isSingleElementHidingEnabled()) {
            for (String key : Config.PANEL_KEYS) {
                toggle.then(LiteralArgumentBuilder.<S>literal(key).executes(ctx -> togglePanel(key)));
            }
        }

        LiteralArgumentBuilder<S> qip = LiteralArgumentBuilder.<S>literal("qip")
                .then(toggle)
                .then(LiteralArgumentBuilder.<S>literal("set")
                        .then(LiteralArgumentBuilder.<S>literal("position")
                                .then(RequiredArgumentBuilder.<S, String>argument("preset", StringArgumentType.word())
                                        .suggests(QipCommands::suggestPresets)
                                        .executes(ctx -> setLayout(StringArgumentType.getString(ctx, "preset")))
                                )
                        )
                )
                .executes(ctx -> sendHelp());

        //? if >=1.21.6 {
        qip.then(LiteralArgumentBuilder.<S>literal("waypoints")
                .then(LiteralArgumentBuilder.<S>literal("add")
                        .executes(ctx -> addWaypoint(null, null))
                        .then(RequiredArgumentBuilder.<S, String>argument("name", StringArgumentType.string())
                                .executes(ctx -> addWaypoint(StringArgumentType.getString(ctx, "name"), null))
                                .then(RequiredArgumentBuilder.<S, Integer>argument("x", IntegerArgumentType.integer())
                                        .then(RequiredArgumentBuilder.<S, Integer>argument("yOrZ", IntegerArgumentType.integer())
                                                .executes(ctx -> addWaypoint(StringArgumentType.getString(ctx, "name"), coordinates(ctx, false)))
                                                .then(RequiredArgumentBuilder.<S, Integer>argument("z", IntegerArgumentType.integer())
                                                        .executes(ctx -> addWaypoint(StringArgumentType.getString(ctx, "name"), coordinates(ctx, true)))
                                                )
                                        )
                                )
                        )
                )
        );
        //?}

        dispatcher.register(qip);
    }

    private static int sendHelp() {
        String toggleTargets = Config.isSingleElementHidingEnabled()
                ? "main|secondary|axis|debug|coordinates|compass|clock|opposite|biome|weather"
                : "main|secondary|axis|debug";
        String usage = "Usage: /qip toggle <" + toggleTargets + "> | /qip set position <preset>";
        //? if >=1.21.6 {
        usage += " | /qip waypoints add [name] [x [y] z]";
        //?}
        message(usage);
        return 1;
    }

    private static int toggle(ToggleTarget target) {
        try {
            Config.write(config -> {
                switch (target) {
                    case MAIN -> config.displayMainPanel = !config.displayMainPanel;
                    case SECONDARY -> config.displaySecondaryPanel = !config.displaySecondaryPanel;
                    case AXIS -> config.showCompassAxis = !config.showCompassAxis;
                    case DEBUG -> config.debugBounds = !config.debugBounds;
                }
                return config;
            });
            message("Toggled " + target.name().toLowerCase(Locale.ROOT));
        } catch (IOException e) {
            Constants.LOG.error("Failed to save config", e);
            error("Failed to save config.");
        }
        return 1;
    }

    private static int togglePanel(String key) {
        try {
            Config.write(config -> {
                config.panels.put(key, !config.panels.getOrDefault(key, true));
                return config;
            });
            message("Toggled panel " + key);
        } catch (IOException e) {
            Constants.LOG.error("Failed to save config", e);
            error("Failed to save config.");
        }
        return 1;
    }

    private static int setLayout(String preset) {
        LayoutPreset layoutPreset = LayoutPreset.fromId(preset);
        try {
            Config.write(config -> {
                config.layout = layoutPreset.id();
                return config;
            });
            message("Set position to " + layoutPreset.id());
        } catch (IOException e) {
            Constants.LOG.error("Failed to save config", e);
            error("Failed to save config.");
        }
        return 1;
    }

    //? if >=1.21.6 {
    private static int addWaypoint(String name, BlockPos pos) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return 0;
        }

        Waypoint waypoint = Waypoints.add(minecraft, name, pos != null ? pos : minecraft.player.blockPosition());
        if (waypoint == null) {
            error("Waypoints can't be saved in this world.");
            return 0;
        }
        message("Added waypoint " + waypoint.name + " at " + waypoint.x + " " + waypoint.y + " " + waypoint.z);
        return 1;
    }

    private static <S> BlockPos coordinates(CommandContext<S> ctx, boolean hasY) {
        int x = IntegerArgumentType.getInteger(ctx, "x");
        if (hasY) {
            return new BlockPos(x, IntegerArgumentType.getInteger(ctx, "yOrZ"), IntegerArgumentType.getInteger(ctx, "z"));
        }
        int y = Minecraft.getInstance().player != null ? Minecraft.getInstance().player.blockPosition().getY() : 64;
        return new BlockPos(x, y, IntegerArgumentType.getInteger(ctx, "yOrZ"));
    }
    //?}

    private static void message(String text) {
        send(Component.literal(text));
    }

    private static void error(String text) {
        send(Component.literal(text).withStyle(ChatFormatting.RED));
    }

    private static void send(Component component) {
        if (Minecraft.getInstance().player != null) {
            //? if >=26.1 {
            Minecraft.getInstance().player.sendSystemMessage(component);
            //?} else {
            /*Minecraft.getInstance().player.displayClientMessage(component, false);
            *///?}
        }
    }

    private static <S> CompletableFuture<Suggestions> suggestPresets(CommandContext<S> ctx, SuggestionsBuilder builder) throws CommandSyntaxException {
        return SharedSuggestionProvider.suggest(Arrays.stream(LayoutPreset.values()).map(LayoutPreset::id), builder);
    }

    private enum ToggleTarget {
        MAIN,
        SECONDARY,
        AXIS,
        DEBUG
    }
}
