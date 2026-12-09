package hawkelele.quickinfopanel.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import net.hawkelele.quickinfopanel.commands.QipCommands;
import net.hawkelele.quickinfopanel.config.Config;
import net.minecraft.commands.suggestions.SuggestionContext;
//? if >=26.4 {
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.commands.suggestions.AskServer;
import net.minecraft.commands.suggestions.CustomSuggestion;
//?}
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

public class QipCommandsTest {
    @Test
    void testCommandsParse() {
        CommandDispatcher<SuggestionContext> dispatcher = new CommandDispatcher<>();
        QipCommands.register(dispatcher, null);
        List<String> commands = new ArrayList<>(List.of("qip", "qip toggle main", "qip toggle secondary", "qip toggle axis", "qip toggle debug",
                "qip set position default", "qip set position bottom-right"));
        Config.PANEL_KEYS.forEach(key -> commands.add("qip toggle " + key));
        for (String command : commands) {
            ParseResults<SuggestionContext> results = dispatcher.parse(command, null);
            Assertions.assertFalse(results.getReader().canRead(), "Unknown part in: " + command);
            Assertions.assertNotNull(results.getContext().getCommand(), "Not runnable: " + command);
        }
    }

    @Test
    void testUnknownCommandDoesNotParse() {
        CommandDispatcher<SuggestionContext> dispatcher = new CommandDispatcher<>();
        QipCommands.register(dispatcher, null);
        Assertions.assertTrue(dispatcher.parse("qip toggle everything", null).getReader().canRead());
    }

    //? if >=26.4 {
    @Test
    void testArgumentsAndSuggestionsAreWrapped() {
        CommandDispatcher<SuggestionContext> dispatcher = new CommandDispatcher<>();
        QipCommands.register(dispatcher, null);
        Assertions.assertTrue(checkArguments(dispatcher.getRoot()) > 0);
    }

    private static int checkArguments(CommandNode<SuggestionContext> node) {
        int checked = 0;
        if (node instanceof ArgumentCommandNode<SuggestionContext, ?> argument) {
            Assertions.assertDoesNotThrow(() -> SerializableArgument.unwrapOrThrow(argument.getType()), argument.getName());
            if (argument.getCustomSuggestions() != null) {
                CustomSuggestion suggestion = CustomSuggestion.unwrapOrThrow(argument.getCustomSuggestions());
                // NeoForge runs AskServer suggestions with a source that isn't a SuggestionContext, which throws
                Assertions.assertNotSame(AskServer.TYPE, suggestion.serializable().type());
            }
            checked++;
        }
        for (CommandNode<SuggestionContext> child : node.getChildren()) {
            checked += checkArguments(child);
        }
        return checked;
    }
    //?}
}
