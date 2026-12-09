package hawkelele.quickinfopanel.config;

//? if fabric {
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.hawkelele.quickinfopanel.config.Config;
import net.hawkelele.quickinfopanel.config.ConfigStore;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class ConfigStoreTest {
    @Test
    void testParseKeepsSavedValues() {
        Config config = parse("/config/saved.json");
        Assertions.assertTrue(config.displayMainPanel);
        Assertions.assertFalse(config.displaySecondaryPanel);
        Assertions.assertEquals("bottom-right", config.layout);
        Assertions.assertTrue(config.showCompassAxis);
        Assertions.assertFalse(config.debugBounds);
        Assertions.assertFalse(config.panels.get("compass"));
        Assertions.assertTrue(config.panels.get("biome"));
        Assertions.assertFalse(config.panels.get("weather"));
    }

    @Test
    void testParseUsesDefaultsForMissingSettings() {
        Gson gson = new Gson();
        JsonObject parsed = gson.toJsonTree(parse("/config/partial.json")).getAsJsonObject();
        JsonObject defaults = gson.toJsonTree(new Config()).getAsJsonObject();
        Assertions.assertFalse(parsed.get("showDeathMarker").getAsBoolean());
        Assertions.assertEquals("top-left", parsed.remove("layout").getAsString());
        defaults.remove("layout");
        Assertions.assertEquals(defaults, parsed);
    }

    private static Config parse(String path) {
        return ConfigStore.parse(new InputStreamReader(ConfigStoreTest.class.getResourceAsStream(path), StandardCharsets.UTF_8));
    }
}
//?}
