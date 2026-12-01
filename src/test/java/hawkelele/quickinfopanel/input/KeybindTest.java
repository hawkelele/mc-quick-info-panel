package hawkelele.quickinfopanel.input;

import hawkelele.quickinfopanel.Translations;
import net.hawkelele.quickinfopanel.input.Keybind;
import net.hawkelele.quickinfopanel.input.ToggleLayoutDebugKeybind;
import net.hawkelele.quickinfopanel.input.ToggleModKeybind;
import net.hawkelele.quickinfopanel.input.ToggleSecondaryPanelKeybind;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class KeybindTest {
    // Saved in options.txt, so renaming one drops the player's binding
    @Test
    void testNamesStayTheSame() {
        assertName("key.quickinfopanel.toggle", new ToggleModKeybind());
        assertName("key.quickinfopanel.togglealtinfo", new ToggleSecondaryPanelKeybind());
        assertName("key.quickinfopanel.debug", new ToggleLayoutDebugKeybind());
    }

    @Test
    void testKeybindsAreTranslated() {
        Translations.assertTranslated("key.category.quickinfopanel.name");
        Translations.assertTranslated(new ToggleModKeybind().getKeyMapping().getName());
        Translations.assertTranslated(new ToggleSecondaryPanelKeybind().getKeyMapping().getName());
        Translations.assertTranslated(new ToggleLayoutDebugKeybind().getKeyMapping().getName());
    }

    private static void assertName(String name, Keybind keybind) {
        Assertions.assertEquals(name, keybind.getKeyMapping().getName());
    }
}
