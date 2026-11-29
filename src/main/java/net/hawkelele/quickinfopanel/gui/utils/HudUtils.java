package net.hawkelele.quickinfopanel.gui.utils;

//? if fabric && >=1.21.9
import net.hawkelele.quickinfopanel.registry.HudRegistry;
//? if neoforge && <1.20.5
/*import net.neoforged.neoforge.client.gui.overlay.ExtendedGui;*/
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

public class HudUtils {
    private static final int HOTBAR_HEIGHT = 22;
    private static final int HOTBAR_HALF_WIDTH = 91;
    private static final int STATUS_BASE = 39;
    // Where vanilla draws the held item's name, which the HUD shouldn't cover either
    private static final int HELD_ITEM_NAME = 59;
    private static final int HELD_ITEM_NAME_NO_BARS = 45;
    private static final int GAP = 2;

    public static int bottomHudHeight() {
        Minecraft minecraft = Minecraft.getInstance();
        int measured = measuredHeight(minecraft);
        int height = measured >= 0 ? measured : calculatedHeight(minecraft);
        boolean bars = minecraft.gameMode != null && minecraft.gameMode.canHurtPlayer();
        return Math.max(height, bars ? HELD_ITEM_NAME : HELD_ITEM_NAME_NO_BARS);
    }

    // The status bar stack height as the loader tracks it, including other mods' bars; -1 when it doesn't
    private static int measuredHeight(Minecraft minecraft) {
        //? if neoforge && >=26.2 {
        /*return Math.max(minecraft.gui.hud.leftHeight, minecraft.gui.hud.rightHeight);
        *///?} else if neoforge && >=1.20.5 {
        /*return Math.max(minecraft.gui.leftHeight, minecraft.gui.rightHeight);
        *///?} else if neoforge {
        /*return minecraft.gui instanceof ExtendedGui gui ? Math.max(gui.leftHeight, gui.rightHeight) : -1;
        *///?} else if >=1.21.9 {
        return HudRegistry.statusBarHeight();
        //?} else {
        /*return -1;
        *///?}
    }

    // Same arithmetic vanilla uses to stack hearts, armor, food, air and mount health above the hotbar
    private static int calculatedHeight(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.gameMode == null || player.isSpectator()) {
            return 0;
        }
        if (!minecraft.gameMode.canHurtPlayer()) {
            return HOTBAR_HEIGHT;
        }

        float maxHealth = Math.max(player.getMaxHealth(), player.getHealth());
        int absorption = Mth.ceil(player.getAbsorptionAmount());
        int healthRows = Mth.ceil((maxHealth + absorption) / 2.0F / 10.0F);
        int rowHeight = Math.max(10 - (healthRows - 2), 3);
        int left = STATUS_BASE + healthRows * rowHeight + (rowHeight != 10 ? 10 - rowHeight : 0);
        if (player.getArmorValue() > 0) {
            left += 10;
        }

        int right = STATUS_BASE;
        if (player.getVehicle() instanceof LivingEntity mount && mount.showVehicleHealth()) {
            int mountHearts = Math.min((int) (mount.getMaxHealth() + 0.5F) / 2, 30);
            right += (mountHearts + 9) / 10 * 10;
        } else {
            right += 10;
        }
        if (player.isEyeInFluid(FluidTags.WATER) || player.getAirSupply() < player.getMaxAirSupply()) {
            right += 10;
        }
        return Math.max(left, right);
    }

    public static int screenWidth() {
        return Minecraft.getInstance().getWindow().getGuiScaledWidth();
    }

    public static int screenHeight() {
        return Minecraft.getInstance().getWindow().getGuiScaledHeight();
    }

    public static int aboveHud(int height) {
        return screenHeight() - bottomHudHeight() - GAP - height;
    }

    public static boolean overlapsHud(int x, int width) {
        int center = screenWidth() / 2;
        return x < center + HOTBAR_HALF_WIDTH && x + width > center - HOTBAR_HALF_WIDTH;
    }
}
