package astro.tjm.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Loads and saves the JSON config file in the Fabric config directory.
 */
public class TheJourneyMattersConfigManager {
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    static final String FILE_NAME = "tjm.json";
    /** Config file name used before the mod was renamed to {@code tjm}. */
    static final String LEGACY_FILE_NAME = "overworldinfrastructure.json";

    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve(FILE_NAME);

    private static void migrateLegacyConfig() {
        Path legacy = CONFIG_PATH.resolveSibling(LEGACY_FILE_NAME);
        if (!Files.exists(CONFIG_PATH) && Files.exists(legacy)) {
            try {
                Files.move(legacy, CONFIG_PATH);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private static TheJourneyMattersConfig config;

    public static void load() {
        migrateLegacyConfig();
        if (Files.exists(CONFIG_PATH)) {
            try {
                String json = Files.readString(CONFIG_PATH);

                config = GSON.fromJson(
                        json,
                        TheJourneyMattersConfig.class
                );
            } catch (IOException e) {
                e.printStackTrace();
                config = new TheJourneyMattersConfig();
            }
        } else {
            config = new TheJourneyMattersConfig();
            save();
        }
    }

    public static void save() {
        try {
            Files.writeString(
                    CONFIG_PATH,
                    GSON.toJson(config)
            );
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static TheJourneyMattersConfig getConfig() {
        if (config == null) {
            load();
        }

        return config;
    }
}
