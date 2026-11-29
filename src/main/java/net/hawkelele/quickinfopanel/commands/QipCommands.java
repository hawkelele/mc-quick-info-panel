package net.hawkelele.quickinfopanel.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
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

import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public final class QipCommands {
    private QipCommands() {
    }

    public static <S extends SharedSuggestionProvider> void register(CommandDispatcher<S> dispatcher, CommandBuildContext context) {
        LiteralArgumentBuilder<S> toggle = QipCommands.<S>literal("toggle");
        for (ToggleTarget target : ToggleTarget.values()) {
            toggle.then(QipCommands.<S>literal(target.name().toLowerCase(Locale.ROOT)).executes(ctx -> toggle(target)));
        }
        if (Config.isSingleElementHidingEnabled()) {
            for (String key : Config.PANEL_KEYS) {
                toggle.then(QipCommands.<S>literal(key).executes(ctx -> togglePanel(key)));
            }
        }

        LiteralArgumentBuilder<S> qip = QipCommands.<S>literal("qip")
                .then(toggle)
                .then(QipCommands.<S>literal("set")
                        .then(QipCommands.<S>literal("position")
                                .then(QipCommands.<S, String>argument("preset", StringArgumentType.word())
                                        .suggests(QipCommands::suggestPresets)
                                        .executes(ctx -> setLayout(string(ctx, "preset")))
                                )
                        )
                )
                .executes(ctx -> sendHelp());
        //? if >=1.21.6
        qip.then(WaypointCommands.<S>waypoints());

        dispatcher.register(qip);
    }

    static <S> LiteralArgumentBuilder<S> literal(String name) {
        return LiteralArgumentBuilder.literal(name);
    }

    static <S, T> RequiredArgumentBuilder<S, T> argument(String name, ArgumentType<T> type) {
        return RequiredArgumentBuilder.argument(name, type);
    }

    static <S> String string(CommandContext<S> ctx, String name) {
        return StringArgumentType.getString(ctx, name);
    }

    private static int sendHelp() {
        String toggleTargets = Config.isSingleElementHidingEnabled()
                ? "main|secondary|axis|debug|coordinates|compass|clock|opposite|biome|weather"
                : "main|secondary|axis|debug";
        String usage = "Usage: /qip toggle <" + toggleTargets + "> | /qip set position <preset>";
        //? if >=1.21.6
        usage += WaypointCommands.USAGE;
        message(usage);
        return 1;
    }

    private static int toggle(ToggleTarget target) {
        return writeConfig(config -> {
            switch (target) {
                case MAIN -> config.displayMainPanel = !config.displayMainPanel;
                case SECONDARY -> config.displaySecondaryPanel = !config.displaySecondaryPanel;
                case AXIS -> config.showCompassAxis = !config.showCompassAxis;
                case DEBUG -> config.debugBounds = !config.debugBounds;
            }
        }, "Toggled " + target.name().toLowerCase(Locale.ROOT));
    }

    private static int togglePanel(String key) {
        return writeConfig(config -> config.panels.put(key, !config.panels.getOrDefault(key, true)), "Toggled panel " + key);
    }

    private static int setLayout(String preset) {
        LayoutPreset layoutPreset = LayoutPreset.fromId(preset);
        return writeConfig(config -> config.layout = layoutPreset.id(), "Set position to " + layoutPreset.id());
    }

    private static int writeConfig(Consumer<Config> change, String done) {
        try {
            Config.write(config -> {
                change.accept(config);
                return config;
            });
            message(done);
        } catch (IOException e) {
            Constants.LOG.error("Failed to save config", e);
            error("Failed to save config.");
        }
        return 1;
    }

    static void message(String text) {
        send(Component.literal(text));
    }

    static void error(String text) {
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
