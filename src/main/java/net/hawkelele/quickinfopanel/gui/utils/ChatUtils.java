package net.hawkelele.quickinfopanel.gui.utils;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class ChatUtils {
    public static void message(String text) {
        send(Component.literal(text));
    }

    public static void error(String text) {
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
}
