package astro.tjm.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Loads and saves the JSON config file in the Fabric config directory.
 */
public class TheJourneyMattersConfigManager {
    static final String FILE_NAME = "tjm.json";
    /** Config file name used before the mod was renamed to {@code tjm}. */
    static final String LEGACY_FILE_NAME = "overworldinfrastructure.json";

    private static final Logger LOGGER = Logger.getLogger("tjm");

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private static TheJourneyMattersConfig config;

    public static void load() {
        config = load(FabricLoader.getInstance().getConfigDir());
    }

    public static void save() {
        save(FabricLoader.getInstance().getConfigDir(), getConfig());
    }

    public static TheJourneyMattersConfig getConfig() {
        if (config == null) {
            load();
        }

        return config;
    }

    /**
     * Loads the config from {@code configDir}. Migrates the legacy file if only that exists,
     * and writes defaults if no file exists.
     */
    static TheJourneyMattersConfig load(Path configDir) {
        Path path = configDir.resolve(FILE_NAME);
        Path legacyPath = configDir.resolve(LEGACY_FILE_NAME);

        if (!Files.exists(path) && Files.exists(legacyPath)) {
            try {
                Files.move(legacyPath, path);
            } catch (IOException e) {
                e.printStackTrace();
                // Migration failed: still honour the user's old settings.
                path = legacyPath;
            }
        }

        if (Files.exists(path)) {
            try {
                return parse(Files.readString(path));
            } catch (IOException e) {
                e.printStackTrace();
                return new TheJourneyMattersConfig();
            }
        }

        TheJourneyMattersConfig defaults = new TheJourneyMattersConfig();
        save(configDir, defaults);
        return defaults;
    }

    static void save(Path configDir, TheJourneyMattersConfig config) {
        try {
            Files.createDirectories(configDir);
            Files.writeString(configDir.resolve(FILE_NAME), GSON.toJson(config));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Parses config JSON. Returns defaults for null, blank, {@code "null"} or invalid JSON,
     * and fills in a missing block list.
     */
    static TheJourneyMattersConfig parse(String json) {
        if (json == null || json.isBlank()) {
            return new TheJourneyMattersConfig();
        }

        TheJourneyMattersConfig parsed;
        try {
            parsed = GSON.fromJson(json, TheJourneyMattersConfig.class);
        } catch (JsonParseException e) {
            LOGGER.log(Level.WARNING, "Invalid TJM config JSON, using defaults: " + e.getMessage());
            return new TheJourneyMattersConfig();
        }

        if (parsed == null) {
            return new TheJourneyMattersConfig();
        }

        if (parsed.disallowedNetherBlocks == null) {
            parsed.disallowedNetherBlocks = TheJourneyMattersConfig.defaultDisallowedNetherBlocks();
        }

        return parsed;
    }
}
