package hawkelele.quickinfopanel;

import com.google.gson.JsonParser;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;

public class Translations {
    public static final List<String> LANGUAGES = List.of("en_us", "it_it");

    public static Set<String> keys(String language) {
        return JsonParser.parseReader(new InputStreamReader(
                Translations.class.getResourceAsStream("/assets/quickinfopanel/lang/" + language + ".json"), StandardCharsets.UTF_8)
        ).getAsJsonObject().keySet();
    }

    public static void assertTranslated(String key) {
        for (String language : LANGUAGES) {
            org.junit.jupiter.api.Assertions.assertTrue(keys(language).contains(key), key + " is missing in " + language);
        }
    }
}
