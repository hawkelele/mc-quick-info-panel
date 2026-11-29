package net.hawkelele.quickinfopanel.commands;

//? if >=1.21.6 {
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.hawkelele.quickinfopanel.data.Waypoint;
import net.hawkelele.quickinfopanel.data.WaypointStore;
import net.hawkelele.quickinfopanel.network.SharedWaypointsClient;
import net.hawkelele.quickinfopanel.services.Coordinates;
import net.hawkelele.quickinfopanel.services.waypoints.WaypointColors;
import net.hawkelele.quickinfopanel.services.waypoints.Waypoints;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;

import java.util.Arrays;
import java.util.List;

import static net.hawkelele.quickinfopanel.commands.QipCommands.error;
import static net.hawkelele.quickinfopanel.commands.QipCommands.message;
import static net.hawkelele.quickinfopanel.commands.QipCommands.string;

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
                        .then(WaypointCommands.<S>waypointArgument().executes(ctx -> removeWaypoint(string(ctx, "waypoint"))))
                )
                .then(QipCommands.<S>literal("edit")
                        .then(WaypointCommands.<S>waypointArgument()
                                .then(QipCommands.<S>literal("name")
                                        .then(QipCommands.<S, String>argument("value", StringArgumentType.greedyString())
                                                .executes(ctx -> editWaypoint(ctx, string(ctx, "value"), WaypointCommands::rename))))
                                .then(QipCommands.<S>literal("coordinates")
                                        .then(QipCommands.<S, String>argument("value", StringArgumentType.greedyString())
                                                .executes(ctx -> editWaypoint(ctx, string(ctx, "value"), WaypointCommands::move))))
                                .then(QipCommands.<S>literal("color")
                                        .then(QipCommands.<S, String>argument("value", StringArgumentType.word())
                                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(Arrays.stream(DyeColor.values()).map(DyeColor::getName), builder))
                                                .executes(ctx -> editWaypoint(ctx, string(ctx, "value"), WaypointCommands::recolor))))
                                .then(QipCommands.<S>literal("show").executes(ctx -> editWaypoint(ctx, null, WaypointCommands::show)))
                                .then(QipCommands.<S>literal("hide").executes(ctx -> editWaypoint(ctx, null, WaypointCommands::hide)))
                        )
                );
    }

    private static <S> RequiredArgumentBuilder<S, String> waypointArgument() {
        return QipCommands.<S, String>argument("waypoint", StringArgumentType.string())
                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                        loadWaypoints().stream().map(waypoint -> StringArgumentType.escapeIfRequired(waypoint.name)), builder));
    }

    public static int addWaypoint(String name, String coordinates) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return 0;
        }

        BlockPos pos = minecraft.player.blockPosition();
        if (coordinates != null) {
            pos = parseCoordinates(coordinates);
            if (pos == null) {
                return 0;
            }
        }

        Waypoint waypoint = Waypoints.add(minecraft, name, pos);
        if (waypoint == null) {
            error("Waypoints can't be saved in this world.");
            return 0;
        }
        String added = "Added waypoint " + waypoint.name + " at " + waypoint.x + " " + waypoint.y + " " + waypoint.z;
        message(waypoint.visible ? added : added + " (hidden, " + Waypoints.VISIBLE_LIMIT + " are already shown)");
        return 1;
    }

    private static int listWaypoints() {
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
        return "- " + waypoint.name + ": " + waypoint.x + " " + waypoint.y + " " + waypoint.z + " (" + dimension + ")"
                + (!shared ? "" : waypoint.owner.isEmpty() ? " [shared]" : " [shared by " + waypoint.owner + "]") + (waypoint.visible ? "" : " [hidden]");
    }

    private static int removeWaypoint(String name) {
        Waypoint waypoint = findWaypoint(name);
        if (waypoint == null) {
            return 0;
        }
        Waypoints.remove(Minecraft.getInstance(), waypoint);
        message("Removed waypoint " + waypoint.name);
        return 1;
    }

    @FunctionalInterface
    private interface WaypointEdit {
        String apply(Waypoint waypoint, String value);
    }

    private static <S> int editWaypoint(CommandContext<S> ctx, String value, WaypointEdit edit) {
        Waypoint waypoint = findWaypoint(string(ctx, "waypoint"));
        if (waypoint == null) {
            return 0;
        }
        String done = edit.apply(waypoint, value);
        if (done == null) {
            return 0;
        }
        Waypoints.update(Minecraft.getInstance(), waypoint);
        message(done);
        return 1;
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
        waypoint.x = pos.getX();
        waypoint.y = pos.getY();
        waypoint.z = pos.getZ();
        return "Moved waypoint " + waypoint.name + " to " + waypoint.x + " " + waypoint.y + " " + waypoint.z;
    }

    private static String recolor(Waypoint waypoint, String color) {
        DyeColor dye = DyeColor.byName(color, null);
        if (dye == null) {
            error("Unknown color " + color + ".");
            return null;
        }
        waypoint.color = WaypointColors.PALETTE.get(dye.ordinal());
        return "Set the color of waypoint " + waypoint.name + " to " + dye.getName();
    }

    private static String show(Waypoint waypoint, String value) {
        if (!waypoint.visible && Waypoints.shownCount(loadWaypoints()) >= Waypoints.VISIBLE_LIMIT) {
            error("At most " + Waypoints.VISIBLE_LIMIT + " waypoints can be shown at once.");
            return null;
        }
        waypoint.visible = true;
        return "Showed waypoint " + waypoint.name;
    }

    private static String hide(Waypoint waypoint, String value) {
        waypoint.visible = false;
        return "Hid waypoint " + waypoint.name;
    }

    private static BlockPos parseCoordinates(String coordinates) {
        Minecraft minecraft = Minecraft.getInstance();
        BlockPos pos = Coordinates.parse(coordinates, minecraft.player != null ? minecraft.player.blockPosition() : null);
        if (pos == null) {
            error("Invalid coordinates, use x y z or x z (~ for relative).");
        }
        return pos;
    }

    private static List<Waypoint> loadWaypoints() {
        return WaypointStore.load(Minecraft.getInstance());
    }

    private static Waypoint findWaypoint(String name) {
        for (Waypoint waypoint : loadWaypoints()) {
            if (waypoint.name != null && waypoint.name.equalsIgnoreCase(name)) {
                return waypoint;
            }
        }
        error("No waypoint named " + name + ".");
        return null;
    }
}
//?}
