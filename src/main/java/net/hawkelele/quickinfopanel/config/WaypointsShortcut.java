package net.hawkelele.quickinfopanel.config;

//? if >=1.21.6 {
import net.hawkelele.quickinfopanel.Constants;
import net.hawkelele.quickinfopanel.config.utils.ScreenUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;

import java.util.Comparator;
import java.util.List;

public class WaypointsShortcut {
    private static final Identifier ICON = Constants.id("pause_menu/waypoints");
    private static final int SPACING = 4;

    // Joins the pause menu's icon row where there is one, otherwise sits left of Options
    public static AbstractWidget create(Screen screen, List<? extends GuiEventListener> widgets) {
        if (!(screen instanceof PauseScreen) || Minecraft.getInstance().level == null) {
            return null;
        }

        Component title = Component.translatable(Constants.MOD_ID + ".configuration.waypoints");
        SpriteIconButton button = SpriteIconButton.builder(title, pressed -> open(screen), true)
                .width(20)
                .sprite(ICON, 16, 16)
                .build();
        button.setTooltip(Tooltip.create(title));

        List<AbstractWidget> icons = widgets.stream()
                .filter(widget -> widget instanceof SpriteIconButton)
                .map(widget -> (AbstractWidget) widget)
                .toList();
        if (!icons.isEmpty()) {
            AbstractWidget last = icons.stream().max(Comparator.comparingInt(AbstractWidget::getX)).get();
            int shift = (button.getWidth() + SPACING) / 2;
            icons.forEach(icon -> icon.setX(icon.getX() - shift));
            button.setPosition(last.getX() + last.getWidth() + SPACING, last.getY());
            return button;
        }

        for (GuiEventListener widget : widgets) {
            if (widget instanceof Button options && isOptions(options)) {
                button.setPosition(options.getX() - button.getWidth() - SPACING, options.getY());
                return button;
            }
        }
        return null;
    }

    private static boolean isOptions(Button button) {
        return button.getMessage().getContents() instanceof TranslatableContents contents && contents.getKey().equals("menu.options");
    }

    private static void open(Screen parent) {
        ScreenUtils.open(QuickInfoPanelConfigScreen.waypoints(parent));
    }
}
//?}
