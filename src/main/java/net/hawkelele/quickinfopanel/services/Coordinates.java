package net.hawkelele.quickinfopanel.services;

import joptsimple.internal.Strings;
import net.hawkelele.quickinfopanel.providers.DimensionProvider;
import net.hawkelele.quickinfopanel.providers.PositionProvider;
import net.minecraft.core.BlockPos;

import java.util.Map;

import static java.util.Map.entry;

public class Coordinates {
    private final PositionProvider positionProvider;
    private final DimensionProvider dimensionProvider;

    public Coordinates(PositionProvider positionProvider, DimensionProvider dimensionProvider) {
        this.positionProvider = positionProvider;
        this.dimensionProvider = dimensionProvider;
    }

    private static final Map<String, String> oppositeDimensions = Map.ofEntries(
            entry("minecraft:overworld", "minecraft:the_nether"),
            entry("minecraft:the_nether", "minecraft:overworld")
    );

    private static final Map<String, String> icons = Map.ofEntries(
            entry("minecraft:overworld", "\uD83C\uDF33"),
            entry("minecraft:the_nether", "\uD83D\uDD25")
    );


    public String getCurrentDimension() {
        return dimensionProvider.getDimension();
    }


    public boolean hasNoOppositeDimension() {
        return !oppositeDimensions.containsKey(getCurrentDimension());
    }


    public String getOppositeDimension() {
        return oppositeDimensions.get(getCurrentDimension());
    }

    public int[] getCurrentPosition() {
        double[] coordinates = positionProvider.getPosition();
        return new int[]{
                (int) Math.floor(coordinates[0]),
                (int) Math.floor(coordinates[1]),
                (int) Math.floor(coordinates[2])
        };
    }

    public int[] getOppositeDimensionPosition() {
        if (hasNoOppositeDimension()) {
            // Fallback to origin since it's of no use
            return new int[]{0, 0, 0};
        }

        double[] coordinates = positionProvider.getPosition();
        String oppositeDimension = getOppositeDimension();

        double scaleFactor = 0.125; // Overworld -> Nether
        if (oppositeDimension.equals("minecraft:overworld")) {
            scaleFactor = 8; // Nether -> Overworld
        }
        return new int[]{
                (int) Math.floor(coordinates[0] * scaleFactor),
                (int) Math.floor(coordinates[1]),
                (int) Math.floor(coordinates[2] * scaleFactor)
        };
    }

    public String getDimensionIcon(String dimension) {
        return icons.getOrDefault(dimension, "");
    }

    public static BlockPos convert(BlockPos pos, String from, String to) {
        if (from.equals(to)) {
            return pos;
        }
        if (!to.equals(oppositeDimensions.get(from))) {
            return null;
        }
        return to.equals("minecraft:overworld")
                ? new BlockPos(pos.getX() * 8, pos.getY(), pos.getZ() * 8)
                : new BlockPos(Math.floorDiv(pos.getX(), 8), pos.getY(), Math.floorDiv(pos.getZ(), 8));
    }

    // "x y z", or "x z" with y from origin; "~" and "~n" are relative to origin
    public static BlockPos parse(String text, BlockPos origin) {
        String[] parts = text.trim().split("\\s+");
        if (parts.length != 2 && parts.length != 3) {
            return null;
        }
        if (origin == null && (parts.length == 2 || text.contains("~"))) {
            return null;
        }
        try {
            int x = parseCoordinate(parts[0], origin != null ? origin.getX() : 0);
            if (parts.length == 2) {
                return new BlockPos(x, origin.getY(), parseCoordinate(parts[1], origin.getZ()));
            }
            int y = parseCoordinate(parts[1], origin != null ? origin.getY() : 0);
            return new BlockPos(x, y, parseCoordinate(parts[2], origin != null ? origin.getZ() : 0));
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private static int parseCoordinate(String part, int origin) {
        if (part.startsWith("~")) {
            return part.length() == 1 ? origin : origin + Integer.parseInt(part.substring(1));
        }
        return Integer.parseInt(part);
    }

    public static String toString(int[] coordinates) {
        return Strings.join(new String[]{
                String.valueOf(coordinates[0]),
                String.valueOf(coordinates[1]),
                String.valueOf(coordinates[2])
        }, " ");
    }

    public static String toShortString(int[] coordinates) {
        return Strings.join(new String[]{
                String.valueOf(coordinates[0]),
                String.valueOf(coordinates[2])
        }, " ");
    }
}
