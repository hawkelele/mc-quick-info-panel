package net.hawkelele.quickinfopanel.commands;

//? if >=1.21.6 {
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.hawkelele.quickinfopanel.data.Waypoint;
import net.hawkelele.quickinfopanel.data.WaypointStore;
import net.hawkelele.quickinfopanel.network.SharedWaypointsClient;
import net.hawkelele.quickinfopanel.services.waypoints.WaypointColors;
import net.hawkelele.quickinfopanel.services.waypoints.Waypoints;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;

import java.util.Arrays;
import java.util.List;
import java.util.function.BiFunction;

import static net.hawkelele.quickinfopanel.commands.QipCommands.string;
import static net.hawkelele.quickinfopanel.gui.utils.ChatUtils.error;
import static net.hawkelele.quickinfopanel.gui.utils.ChatUtils.message;

public final class WaypointCommands {
    static final String USAGE = " | /qip waypoints"
            + " | /qip waypoints add [name] [x y z | x z]"
            + " | /qip waypoints edit <waypoint> <name|coordinates|color|show|hide> [value]"
            + " | /qip waypoints remove <waypoint>";

    private WaypointCommands() {
    }

    static <S> LiteralArgumentBuilder<S> waypoints() {
        return QipCommands.<S>literal("waypoints")
                .executes(ctx -> listWaypoints())
                .then(QipCommands.<S>literal("add")
                        .executes(ctx -> addWaypoint(null, null))
                        .then(QipCommands.<S, String>argument("name", StringArgumentType.string())
                                .executes(ctx -> addWaypoint(string(ctx, "name"), null))
                                .then(QipCommands.<S, String>argument("coordinates", StringArgumentType.greedyString())
                                        .executes(ctx -> addWaypoint(string(ctx, "name"), string(ctx, "coordinates")))
                                )
                        )
                )
                .then(QipCommands.<S>literal("remove")
                        .then(WaypointCommands.<S>waypointArgument().executes(ctx -> edit(ctx, (waypoints, waypoint) -> remove(waypoints, waypoint))))
                )
                .then(QipCommands.<S>literal("edit")
                        .then(WaypointCommands.<S>waypointArgument()
                                .then(QipCommands.<S>literal("name")
                                        .then(QipCommands.<S, String>argument("value", StringArgumentType.greedyString())
                                                .executes(ctx -> edit(ctx, (waypoints, waypoint) -> rename(waypoint, string(ctx, "value"))))))
                                .then(QipCommands.<S>literal("coordinates")
                                        .then(QipCommands.<S, String>argument("value", StringArgumentType.greedyString())
                                                .executes(ctx -> edit(ctx, (waypoints, waypoint) -> move(waypoint, string(ctx, "value"))))))
                                .then(QipCommands.<S>literal("color")
                                        .then(QipCommands.<S, String>argument("value", StringArgumentType.word())
                                                .suggests((ctx, builder) -> SuggestionContext.suggest(Arrays.stream(DyeColor.values()).map(DyeColor::getName), builder))
                                                .executes(ctx -> edit(ctx, (waypoints, waypoint) -> recolor(waypoint, string(ctx, "value"))))))
                                .then(QipCommands.<S>literal("show").executes(ctx -> edit(ctx, WaypointCommands::show)))
                                .then(QipCommands.<S>literal("hide").executes(ctx -> edit(ctx, (waypoints, waypoint) -> hide(waypoint))))
                        )
                );
    }

    private static <S> RequiredArgumentBuilder<S, String> waypointArgument() {
        return QipCommands.<S, String>argument("waypoint", StringArgumentType.string())
                .suggests((ctx, builder) -> !Waypoints.enabled() ? builder.buildFuture() : SuggestionContext.suggest(
                        loadWaypoints().stream().map(waypoint -> StringArgumentType.escapeIfRequired(waypoint.name)), builder));
    }

    private static int disabled() {
        error("Waypoints are disabled. Turn them on in the mod's settings.");
        return 0;
    }

    private static int addWaypoint(String name, String coordinates) {
        if (!Waypoints.enabled()) {
            return disabled();
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return 0;
        }
        BlockPos pos = coordinates != null ? parseCoordinates(coordinates) : minecraft.player.blockPosition();
        return pos != null && Waypoints.add(minecraft, name, pos) ? 1 : 0;
    }

    private static int listWaypoints() {
        if (!Waypoints.enabled()) {
            return disabled();
        }
        List<Waypoint> own = loadWaypoints();
        List<Waypoint> shared = SharedWaypointsClient.received();
        if (own.isEmpty() && shared.isEmpty()) {
            message("No waypoints in this world.");
            return 1;
        }
        message("Waypoints (" + Waypoints.shownCount(own) + "/" + Waypoints.VISIBLE_LIMIT + " shown):");
        own.forEach(waypoint -> message(waypointLine(waypoint, false)));
        shared.forEach(waypoint -> message(waypointLine(waypoint, true)));
        return 1;
    }

    private static String waypointLine(Waypoint waypoint, boolean shared) {
        String dimension = waypoint.dimension.startsWith("minecraft:") ? waypoint.dimension.substring("minecraft:".length()) : waypoint.dimension;
        return "- " + waypoint.name + ": " + waypoint.coordinates() + " (" + dimension + ")"
                + (!shared ? "" : waypoint.owner.isEmpty() ? " [shared]" : " [shared by " + waypoint.owner + "]") + (waypoint.visible ? "" : " [hidden]");
    }

    static String usage() {
        return Waypoints.enabled() ? USAGE : "";
    }

    private static <S> int edit(CommandContext<S> ctx, BiFunction<List<Waypoint>, Waypoint, String> change) {
        if (!Waypoints.enabled()) {
            return disabled();
        }
        return Waypoints.edit(Minecraft.getInstance(), string(ctx, "waypoint"), change) ? 1 : 0;
    }

    private static String remove(List<Waypoint> waypoints, Waypoint waypoint) {
        waypoints.remove(waypoint);
        return "Removed waypoint " + waypoint.name;
    }

    private static String rename(Waypoint waypoint, String name) {
        if (name.isBlank()) {
            error("The name can't be empty.");
            return null;
        }
        String old = waypoint.name;
        waypoint.name = name.trim();
        return "Renamed waypoint " + old + " to " + waypoint.name;
    }

    private static String move(Waypoint waypoint, String coordinates) {
        BlockPos pos = parseCoordinates(coordinates);
        if (pos == null) {
            return null;
        }
        waypoint.setPosition(pos);
        return "Moved waypoint " + waypoint.name + " to " + waypoint.coordinates();
    }

    private static String recolor(Waypoint waypoint, String color) {
        String hex = WaypointColors.hex(color);
        if (hex == null) {
            error("Unknown color " + color + ", use a dye name or #RRGGBB.");
            return null;
        }
        waypoint.color = hex;
        return "Set the color of waypoint " + waypoint.name + " to " + color;
    }

    private static String show(List<Waypoint> waypoints, Waypoint waypoint) {
        if (!waypoint.visible && Waypoints.shownCount(waypoints) >= Waypoints.VISIBLE_LIMIT) {
            error("At most " + Waypoints.VISIBLE_LIMIT + " waypoints can be shown at once.");
            return null;
        }
        waypoint.visible = true;
        return "Showed waypoint " + waypoint.name;
    }

    private static String hide(Waypoint waypoint) {
        waypoint.visible = false;
        return "Hid waypoint " + waypoint.name;
    }

    private static BlockPos parseCoordinates(String coordinates) {
        Minecraft minecraft = Minecraft.getInstance();
        BlockPos pos = Waypoints.parsePosition(minecraft, coordinates);
        if (pos == null) {
            error("Invalid coordinates, use x y z or x z (~ for relative).");
        }
        return pos;
    }

    private static List<Waypoint> loadWaypoints() {
        return WaypointStore.load(Minecraft.getInstance());
    }
}
//?}
