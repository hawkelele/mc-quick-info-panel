package net.hawkelele.quickinfopanel.config.utils;

import net.hawkelele.quickinfopanel.Constants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21 {
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
//?} else {
/*import net.minecraft.client.gui.screens.controls.KeyBindsScreen;
*///?}
import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.Objects;

public class ScreenUtils {
    private static final int KEYBIND_ROW_HEIGHT = 20;

    public static void open(Screen screen) {
        //? if >=1.21.9 {
        Minecraft.getInstance().setScreenAndShow(screen);
        //?} else {
        /*Minecraft.getInstance().setScreen(screen);
        *///?}
    }

    public static void toast(Component title, Component message) {
        //? if >=26.2 {
        SystemToast.add(Minecraft.getInstance().gui.toastManager(), SystemToast.SystemToastId.PACK_LOAD_FAILURE, title, message);
        //?} else if >=1.21.2 {
        /*SystemToast.add(Minecraft.getInstance().getToastManager(), SystemToast.SystemToastId.PACK_LOAD_FAILURE, title, message);
        *///?} else {
        /*SystemToast.add(Minecraft.getInstance().getToasts(), SystemToast.SystemToastId.PACK_LOAD_FAILURE, title, message);
        *///?}
    }

    public static void openModKeybinds(Screen parent) {
        Options options = Minecraft.getInstance().options;
        open(new KeyBindsScreen(parent, options) {
            @Override
            protected void init() {
                super.init();
                scrollToModKeybinds(this, options);
            }
        });
    }

    // Vanilla lists key mappings sorted, with a header row each time the category changes
    private static void scrollToModKeybinds(Screen screen, Options options) {
        KeyMapping[] mappings = options.keyMappings.clone();
        Arrays.sort(mappings);
        int row = 0;
        Object category = null;
        for (KeyMapping mapping : mappings) {
            if (!Objects.equals(mapping.getCategory(), category)) {
                category = mapping.getCategory();
                if (category.equals(Constants.KEYMAPPING_CATEGORY)) {
                    break;
                }
                row++;
            }
            row++;
        }
        for (GuiEventListener child : screen.children()) {
            if (child instanceof AbstractSelectionList<?> list) {
                list.setScrollAmount(row * KEYBIND_ROW_HEIGHT);
            }
        }
    }
}
