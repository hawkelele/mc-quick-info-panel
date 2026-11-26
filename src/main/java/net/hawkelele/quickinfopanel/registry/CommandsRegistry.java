package net.hawkelele.quickinfopanel.registry;

import com.mojang.brigadier.CommandDispatcher;
import net.hawkelele.quickinfopanel.commands.QipCommands;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.SharedSuggestionProvider;
//? if fabric {
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
//?} else {
/*import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.HashSet;
*///?}

import java.util.Set;

public class CommandsRegistry {
    @FunctionalInterface
    public interface CommandRegistration {
        <S extends SharedSuggestionProvider> void register(CommandDispatcher<S> dispatcher, CommandBuildContext buildContext);
    }

    public static final Set<CommandRegistration> COMMANDS = Set.of(
            QipCommands::register
    );

    public static void registerCommands() {
        for (CommandRegistration command : COMMANDS) {
            registerCommand(command);
        }
    }

    //? if fabric {
    private static void registerCommand(CommandRegistration command) {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> command.register(dispatcher, buildContext));
    }
    //?} else {
    /*private static final Set<CommandRegistration> REGISTERED = new HashSet<>();
    private static boolean listenerRegistered = false;

    private static void registerCommand(CommandRegistration command) {
        REGISTERED.add(command);
        if (!listenerRegistered) {
            NeoForge.EVENT_BUS.addListener(CommandsRegistry::onRegisterCommands);
            listenerRegistered = true;
        }
    }

    private static void onRegisterCommands(RegisterClientCommandsEvent event) {
        REGISTERED.forEach(command -> command.register(event.getDispatcher(), event.getBuildContext()));
    }
    *///?}
}
