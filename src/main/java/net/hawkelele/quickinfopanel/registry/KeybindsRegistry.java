package net.hawkelele.quickinfopanel.registry;

import net.hawkelele.quickinfopanel.Platform;
//? if >=1.21.6
import net.hawkelele.quickinfopanel.input.AddWaypointKeybind;
import net.hawkelele.quickinfopanel.input.Keybind;
import net.hawkelele.quickinfopanel.input.ToggleLayoutDebugKeybind;
import net.hawkelele.quickinfopanel.input.ToggleModKeybind;
import net.hawkelele.quickinfopanel.input.ToggleSecondaryPanelKeybind;
//? if fabric {
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//? if >=26.1 {
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//?} else {
/*import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
*///?}
//?} else {
/*import net.hawkelele.quickinfopanel.Constants;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
//? if >=1.20.5 {
import net.neoforged.fml.common.EventBusSubscriber;
//?} else {
/^import net.neoforged.fml.common.Mod.EventBusSubscriber;
^///?}
//? if >=1.20.5 {
import net.neoforged.neoforge.client.event.ClientTickEvent;
//?} else {
/^import net.neoforged.neoforge.event.TickEvent;
^///?}
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.HashSet;
*///?}

import java.util.Set;
import java.util.LinkedHashSet;

//? if neoforge && >=1.21.4 {
/*@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
*///?} else if neoforge {
/*// NeoForge only picks the bus from the event type from 21.4, so key mappings name the mod bus
@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
*///?}
public class KeybindsRegistry {
    public static final Set<Keybind> KEYBINDS = buildKeybinds();

    private static Set<Keybind> buildKeybinds() {
        Set<Keybind> keybinds = new LinkedHashSet<>();
        keybinds.add(new ToggleModKeybind());
        keybinds.add(new ToggleSecondaryPanelKeybind());
        //? if >=1.21.6
        keybinds.add(new AddWaypointKeybind());
        if (Platform.isDevelopmentEnvironment()) {
            keybinds.add(new ToggleLayoutDebugKeybind());
        }
        return Set.copyOf(keybinds);
    }

    public static void registerKeybinds() {
        for (Keybind keybind : KEYBINDS) {
            keybind.register();
        }
    }

    //? if fabric {
    public static void registerKeybind(Keybind keybind) {
        //? if >=26.1 {
        KeyMappingHelper.registerKeyMapping(keybind.getKeyMapping());
        //?} else {
        /*KeyBindingHelper.registerKeyBinding(keybind.getKeyMapping());
        *///?}
        ClientTickEvents.END_CLIENT_TICK.register((client) -> {
            while (keybind.getKeyMapping().consumeClick()) {
                keybind.getHandler().accept(client);
            }
        });
    }
    //?} else {
    /*private static final Set<Keybind> REGISTERED = new HashSet<>();
    private static boolean tickListenerRegistered = false;

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        REGISTERED.forEach(keybind -> event.register(keybind.getKeyMapping()));
    }

    //? if >=1.20.5 {
    public static void onClientTick(ClientTickEvent.Post event) {
    //?} else {
    /^public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
    ^///?}
        REGISTERED.forEach(keybind -> {
            while (keybind.getKeyMapping().consumeClick()) {
                keybind.getHandler().accept(Minecraft.getInstance());
            }
        });
    }

    public static void registerKeybind(Keybind keybind) {
        REGISTERED.add(keybind);
        if (!tickListenerRegistered) {
            NeoForge.EVENT_BUS.addListener(KeybindsRegistry::onClientTick);
            tickListenerRegistered = true;
        }
    }
    *///?}
}
