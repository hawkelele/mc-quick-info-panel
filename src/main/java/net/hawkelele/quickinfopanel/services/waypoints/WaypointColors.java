package net.hawkelele.quickinfopanel.services.waypoints;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.data.Waypoint;
import net.minecraft.world.item.DyeColor;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class WaypointColors {
    public static final List<String> PALETTE = Arrays.stream(DyeColor.values())
            .map(dye -> String.format("#%06X", diffuseColor(dye)))
            .toList();

    public static String forIndex(int index) {
        return PALETTE.get(index % PALETTE.size());
    }

    public static String step(String color, int step) {
        int index = dyeIndex(color);
        return PALETTE.get(index < 0 ? (step > 0 ? 0 : PALETTE.size() - 1) : Math.floorMod(index + step, PALETTE.size()));
    }

    public static DyeColor dye(String color) {
        int index = dyeIndex(color);
        return index >= 0 ? DyeColor.values()[index] : null;
    }

    public static String hex(String color) {
        if (color == null) {
            return null;
        }
        if (color.matches("#?[0-9A-Fa-f]{6}")) {
            return (color.startsWith("#") ? color : "#" + color).toUpperCase(Locale.ROOT);
        }
        DyeColor dye = DyeColor.byName(color.toLowerCase(Locale.ROOT), null);
        return dye != null ? PALETTE.get(dye.ordinal()) : null;
    }

    // Waypoints without a color get a stable one from their id
    public static int argb(Waypoint waypoint) {
        String hex = hex(waypoint.color);
        if (hex != null) {
            return 0xFF000000 | Integer.parseInt(hex.substring(1), 16);
        }
        return 0xFF000000 | (waypoint.uuid().hashCode() & 0xFFFFFF);
    }

    private static int dyeIndex(String color) {
        return color != null ? PALETTE.indexOf(color.toUpperCase(Locale.ROOT)) : -1;
    }

    private static int diffuseColor(DyeColor dye) {
        return dye.getTextureDiffuseColor() & 0xFFFFFF;
    }
}
//?}
