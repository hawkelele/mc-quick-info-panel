package hawkelele.quickinfopanel.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.ParseResults;
import net.hawkelele.quickinfopanel.commands.QipCommands;
import net.hawkelele.quickinfopanel.config.Config;
import net.minecraft.commands.SharedSuggestionProvider;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

public class QipCommandsTest {
    @Test
    void testCommandsParse() {
        CommandDispatcher<SharedSuggestionProvider> dispatcher = new CommandDispatcher<>();
        QipCommands.register(dispatcher, null);
        List<String> commands = new ArrayList<>(List.of("qip", "qip toggle main", "qip toggle secondary", "qip toggle axis", "qip toggle debug",
                "qip set position default", "qip set position bottom-right"));
        Config.PANEL_KEYS.forEach(key -> commands.add("qip toggle " + key));
        for (String command : commands) {
            ParseResults<SharedSuggestionProvider> results = dispatcher.parse(command, null);
            Assertions.assertFalse(results.getReader().canRead(), "Unknown part in: " + command);
            Assertions.assertNotNull(results.getContext().getCommand(), "Not runnable: " + command);
        }
    }

    @Test
    void testUnknownCommandDoesNotParse() {
        CommandDispatcher<SharedSuggestionProvider> dispatcher = new CommandDispatcher<>();
        QipCommands.register(dispatcher, null);
        Assertions.assertTrue(dispatcher.parse("qip toggle everything", null).getReader().canRead());
    }
}
