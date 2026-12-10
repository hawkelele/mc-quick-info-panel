package net.hawkelele.quickinfopanel.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.hawkelele.quickinfopanel.Constants;
import net.hawkelele.quickinfopanel.config.Config;
import net.hawkelele.quickinfopanel.config.LayoutPreset;
import net.minecraft.commands.CommandBuildContext;
//? if >=26.4 {
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.arguments.StringArgument;
import net.minecraft.commands.suggestions.SerializableCustomSuggestion;
import net.minecraft.commands.suggestions.SuggestLiteralString;
import net.minecraft.commands.suggestions.SuggestionContext;

import java.util.concurrent.CompletableFuture;
//?} else {
/*import net.minecraft.commands.SharedSuggestionProvider;
*///?}

import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static net.hawkelele.quickinfopanel.gui.utils.ChatUtils.error;
import static net.hawkelele.quickinfopanel.gui.utils.ChatUtils.message;

public final class QipCommands {
    private QipCommands() {
    }

    public static <S> void register(CommandDispatcher<S> dispatcher, CommandBuildContext context) {
        LiteralArgumentBuilder<S> toggle = QipCommands.<S>literal("toggle");
        for (ToggleTarget target : ToggleTarget.values()) {
            toggle.then(QipCommands.<S>literal(target.name().toLowerCase(Locale.ROOT)).executes(ctx -> toggle(target)));
        }
        for (String key : Config.PANEL_KEYS) {
            toggle.then(QipCommands.<S>literal(key).executes(ctx -> togglePanel(key)));
        }

        LiteralArgumentBuilder<S> qip = QipCommands.<S>literal("qip")
                .then(toggle)
                .then(QipCommands.<S>literal("set")
                        .then(QipCommands.<S>literal("position")
                                .then(QipCommands.<S>argument("preset", StringArgumentType.word())
                                        .suggests(suggestions(() -> Arrays.stream(LayoutPreset.values()).map(LayoutPreset::id)))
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

    static <S> RequiredArgumentBuilder<S, String> argument(String name, StringArgumentType type) {
        //? if >=26.4 {
        return RequiredArgumentBuilder.argument(name, switch (type.getType()) {
            case SINGLE_WORD -> StringArgument.word();
            case QUOTABLE_PHRASE -> StringArgument.string();
            case GREEDY_PHRASE -> StringArgument.greedyString();
        });
        //?} else {
        /*return RequiredArgumentBuilder.argument(name, type);
        *///?}
    }

    static <S> String string(CommandContext<S> ctx, String name) {
        return StringArgumentType.getString(ctx, name);
    }

    private static int sendHelp() {
        String usage = "Usage: /qip toggle <main|secondary|axis|debug|" + String.join("|", Config.PANEL_KEYS) + "> | /qip set position <preset>";
        //? if >=1.21.6
        usage += WaypointCommands.usage();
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

    static <S> SuggestionProvider<S> suggestions(Supplier<Stream<String>> values) {
        //? if >=26.4 {
        return new SerializableCustomSuggestion() {
            @Override
            public CompletableFuture<Suggestions> generate(CommandContext<? extends SuggestionContext> ctx, SuggestionsBuilder builder) {
                return SuggestionContext.suggest(values.get(), builder);
            }

            // Only used to send server commands to clients, and these are client commands
            @Override
            public Type<? extends SerializableCustomSuggestion> type() {
                return SuggestLiteralString.TYPE;
            }
        }.toBrigadier();
        //?} else {
        /*return (ctx, builder) -> SharedSuggestionProvider.suggest(values.get(), builder);
        *///?}
    }

    private enum ToggleTarget {
        MAIN,
        SECONDARY,
        AXIS,
        DEBUG
    }
}
