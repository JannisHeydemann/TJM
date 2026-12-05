package astro.tjm.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TheJourneyMattersConfigManagerTest {
    @TempDir
    Path dir;

    private Path newFile() {
        return dir.resolve(TheJourneyMattersConfigManager.FILE_NAME);
    }

    private Path legacyFile() {
        return dir.resolve(TheJourneyMattersConfigManager.LEGACY_FILE_NAME);
    }

    @Test
    void defaults() {
        TheJourneyMattersConfig config = new TheJourneyMattersConfig();
        assertEquals(127, config.maxBuildHeight);
        assertEquals(
                List.of("minecraft:ice", "minecraft:packed_ice", "minecraft:frosted_ice", "minecraft:blue_ice"),
                config.disallowedNetherBlocks
        );
    }

    @Test
    void parseReadsValues() {
        TheJourneyMattersConfig config = TheJourneyMattersConfigManager.parse(
                "{\"maxBuildHeight\": 100, \"disallowedNetherBlocks\": [\"minecraft:water\"]}");
        assertEquals(100, config.maxBuildHeight);
        assertEquals(List.of("minecraft:water"), config.disallowedNetherBlocks);
    }

    @Test
    void parseFillsMissingFields() {
        TheJourneyMattersConfig config = TheJourneyMattersConfigManager.parse("{}");
        assertEquals(127, config.maxBuildHeight);
        assertEquals(TheJourneyMattersConfig.defaultDisallowedNetherBlocks(), config.disallowedNetherBlocks);

        config = TheJourneyMattersConfigManager.parse("{\"maxBuildHeight\": 64}");
        assertEquals(64, config.maxBuildHeight);
        assertEquals(TheJourneyMattersConfig.defaultDisallowedNetherBlocks(), config.disallowedNetherBlocks);
    }

    @Test
    void parseFillsNullBlockList() {
        TheJourneyMattersConfig config = TheJourneyMattersConfigManager.parse("{\"disallowedNetherBlocks\": null}");
        assertEquals(TheJourneyMattersConfig.defaultDisallowedNetherBlocks(), config.disallowedNetherBlocks);
    }

    @Test
    void parseKeepsEmptyBlockList() {
        TheJourneyMattersConfig config = TheJourneyMattersConfigManager.parse("{\"disallowedNetherBlocks\": []}");
        assertTrue(config.disallowedNetherBlocks.isEmpty());
    }

    @Test
    void parseReturnsDefaultsForBadInput() {
        for (String json : new String[]{null, "", "   ", "null", "{not json", "[1, 2]", "{\"maxBuildHeight\": \"high\"}"}) {
            TheJourneyMattersConfig config = TheJourneyMattersConfigManager.parse(json);
            assertNotNull(config, String.valueOf(json));
            assertEquals(127, config.maxBuildHeight, String.valueOf(json));
            assertEquals(TheJourneyMattersConfig.defaultDisallowedNetherBlocks(), config.disallowedNetherBlocks, String.valueOf(json));
        }
    }

    @Test
    void loadWritesDefaultsWhenNoFileExists() throws IOException {
        TheJourneyMattersConfig config = TheJourneyMattersConfigManager.load(dir);

        assertEquals(127, config.maxBuildHeight);
        assertTrue(Files.exists(newFile()));
        TheJourneyMattersConfig written = TheJourneyMattersConfigManager.parse(Files.readString(newFile()));
        assertEquals(config.maxBuildHeight, written.maxBuildHeight);
        assertEquals(config.disallowedNetherBlocks, written.disallowedNetherBlocks);
        assertFalse(Files.exists(legacyFile()));
    }

    @Test
    void saveLoadRoundTrip() {
        TheJourneyMattersConfig config = new TheJourneyMattersConfig();
        config.maxBuildHeight = 90;
        config.disallowedNetherBlocks = List.of("minecraft:water", "othermod:thing");

        TheJourneyMattersConfigManager.save(dir, config);
        TheJourneyMattersConfig loaded = TheJourneyMattersConfigManager.load(dir);

        assertEquals(90, loaded.maxBuildHeight);
        assertEquals(List.of("minecraft:water", "othermod:thing"), loaded.disallowedNetherBlocks);
    }

    @Test
    void legacyFileIsMigrated() throws IOException {
        Files.writeString(legacyFile(), "{\"maxBuildHeight\": 55, \"disallowedNetherBlocks\": [\"minecraft:water\"]}");

        TheJourneyMattersConfig loaded = TheJourneyMattersConfigManager.load(dir);

        assertEquals(55, loaded.maxBuildHeight);
        assertEquals(List.of("minecraft:water"), loaded.disallowedNetherBlocks);
        assertTrue(Files.exists(newFile()));
        assertFalse(Files.exists(legacyFile()));
    }

    @Test
    void newFileWinsOverLegacyFile() throws IOException {
        Files.writeString(newFile(), "{\"maxBuildHeight\": 10}");
        Files.writeString(legacyFile(), "{\"maxBuildHeight\": 20}");

        TheJourneyMattersConfig loaded = TheJourneyMattersConfigManager.load(dir);

        assertEquals(10, loaded.maxBuildHeight);
        assertTrue(Files.exists(legacyFile()), "legacy file must be left untouched");
    }
}
