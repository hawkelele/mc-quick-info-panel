package hawkelele.quickinfopanel.config;

import hawkelele.quickinfopanel.Translations;
import net.hawkelele.quickinfopanel.config.LayoutPreset;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.List;

public class LayoutPresetTest {
    // Saved in the config file, so they can't change
    private static final List<String> IDS = List.of("default", "top-left", "top-right", "bottom-left", "bottom-right");

    @Test
    void testFromIdFindsEverySavedId() {
        IDS.forEach(id -> Assertions.assertEquals(id, LayoutPreset.fromId(id).id()));
    }

    @Test
    void testFromIdFallsBackToDefault() {
        Assertions.assertEquals(LayoutPreset.DEFAULT, LayoutPreset.fromId("middle"));
    }

    @Test
    void testEveryPresetIsTranslated() {
        for (LayoutPreset preset : LayoutPreset.values()) {
            Translations.assertTranslated(((TranslatableContents) preset.getTranslatedName().getContents()).getKey());
        }
    }
}
