package net.hawkelele.quickinfopanel.gui.widgets.screen;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.Constants;
import net.hawkelele.quickinfopanel.config.QuickInfoPanelConfigScreen;
import net.hawkelele.quickinfopanel.config.utils.ScreenUtils;
import net.hawkelele.quickinfopanel.services.waypoints.Waypoints;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
//? if <26.2 {
/*import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.contents.TranslatableContents;

import java.util.List;
*///?}

public class WaypointsShortcut {
    private static final Identifier ICON = Constants.id("pause_menu/waypoints");

    public static AbstractWidget create(Screen screen) {
        if (Minecraft.getInstance().level == null || !Waypoints.enabled()) {
            return null;
        }
        Component title = Component.translatable(Constants.MOD_ID + ".configuration.waypoints");
        SpriteIconButton button = SpriteIconButton.builder(title, pressed -> ScreenUtils.open(QuickInfoPanelConfigScreen.waypoints(screen)), true)
                .width(20)
                .sprite(ICON, 16, 16)
                .build();
        button.setTooltip(Tooltip.create(title));
        return button;
    }

    //? if <26.2 {
    /*public static boolean placeBesideOptions(AbstractWidget button, List<? extends GuiEventListener> widgets) {
        for (GuiEventListener widget : widgets) {
            if (widget instanceof Button options && options.getMessage().getContents() instanceof TranslatableContents contents
                    && contents.getKey().equals("menu.options")) {
                button.setPosition(options.getX() - button.getWidth() - 4, options.getY());
                return true;
            }
        }
        return false;
    }
    *///?}
}
//?}
