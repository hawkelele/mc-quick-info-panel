package net.hawkelele.quickinfopanel.registry;

import com.mojang.brigadier.CommandDispatcher;
import net.hawkelele.quickinfopanel.commands.QipCommands;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
//? if fabric {
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
//?} else {
/*import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.HashSet;
*///?}

import java.util.Set;

public class CommandsRegistry {
    @FunctionalInterface
    public interface CommandRegistration {
        void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext buildContext, Commands.CommandSelection selection);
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
        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) -> command.register(dispatcher, buildContext, selection));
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

    private static void onRegisterCommands(RegisterCommandsEvent event) {
        REGISTERED.forEach(command -> command.register(event.getDispatcher(), event.getBuildContext(), event.getCommandSelection()));
    }
    *///?}
}
