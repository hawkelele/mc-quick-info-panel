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
//?} else if >=1.21.6 {
/*import com.electronwill.nightconfig.core.CommentedConfig;
import com.google.gson.Gson;
import net.hawkelele.quickinfopanel.config.Config;
import net.hawkelele.quickinfopanel.config.ConfigStore;
import net.neoforged.fml.config.IConfigSpec;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public class ConfigStoreTest {
    @Test
    void testEverySettingIsSaved() throws ReflectiveOperationException {
        loadEmptyConfig();

        Config config = new Config();
        for (Field field : Config.class.getFields()) {
            if (field.getType() == boolean.class && !Modifier.isStatic(field.getModifiers())) {
                field.setBoolean(config, !field.getBoolean(config));
            }
        }
        config.layout = "top-left";
        config.panels.replaceAll((key, value) -> false);

        // ConfigStore.save without writing the file
        Field backing = ConfigStore.class.getDeclaredField("BACKING");
        backing.setAccessible(true);
        Method fromConfig = backing.getType().getDeclaredMethod("fromConfig", Config.class);
        fromConfig.setAccessible(true);
        fromConfig.invoke(backing.get(null), config);

        Gson gson = new Gson();
        Assertions.assertEquals(gson.toJsonTree(config), gson.toJsonTree(ConfigStore.snapshot()));
    }

    private static void loadEmptyConfig() throws ReflectiveOperationException {
        CommentedConfig values = CommentedConfig.inMemory();
        ConfigStore.spec().correct(values);
        Constructor<?> loadedConfig = Class.forName("net.neoforged.fml.config.LoadedConfig").getDeclaredConstructors()[0];
        loadedConfig.setAccessible(true);
        ConfigStore.spec().acceptConfig((IConfigSpec.ILoadedConfig) loadedConfig.newInstance(values, null, null));
    }
}
*///?}
