package astro.tjm.rules;

import astro.tjm.config.TheJourneyMattersConfig;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NetherRulesTest {
    private static final List<String> DEFAULT_ICE = TheJourneyMattersConfig.defaultDisallowedNetherBlocks();

    @Test
    void normalizeTrimsAndLowercases() {
        assertEquals("minecraft:ice", NetherRules.normalizeId("  Minecraft:ICE  "));
    }

    @Test
    void normalizeAddsDefaultNamespace() {
        assertEquals("minecraft:packed_ice", NetherRules.normalizeId("Packed_Ice"));
    }

    @Test
    void normalizeKeepsOtherNamespaces() {
        assertEquals("othermod:ice", NetherRules.normalizeId("OtherMod:Ice"));
    }

    @Test
    void normalizeReturnsNullForNullOrBlank() {
        assertNull(NetherRules.normalizeId(null));
        assertNull(NetherRules.normalizeId(""));
        assertNull(NetherRules.normalizeId("   \t"));
    }

    @Test
    void defaultIceListIsDisallowed() {
        for (String id : DEFAULT_ICE) {
            assertTrue(NetherRules.isDisallowed(DEFAULT_ICE, id), id);
        }
        assertEquals(4, DEFAULT_ICE.size());
    }

    @Test
    void otherBlocksAreAllowedByDefault() {
        assertFalse(NetherRules.isDisallowed(DEFAULT_ICE, "minecraft:stone"));
        assertFalse(NetherRules.isDisallowed(DEFAULT_ICE, "minecraft:snow_block"));
    }

    @Test
    void entryWithoutNamespaceMatchesMinecraftBlock() {
        assertTrue(NetherRules.isDisallowed(List.of("ice"), "minecraft:ice"));
        assertTrue(NetherRules.isDisallowed(List.of("minecraft:ice"), "ice"));
    }

    @Test
    void matchingIsCaseInsensitive() {
        assertTrue(NetherRules.isDisallowed(List.of("MINECRAFT:Blue_Ice"), "minecraft:blue_ice"));
    }

    @Test
    void sameNameInAnotherNamespaceIsNotDisallowed() {
        assertFalse(NetherRules.isDisallowed(DEFAULT_ICE, "othermod:ice"));
        assertFalse(NetherRules.isDisallowed(List.of("othermod:ice"), "minecraft:ice"));
    }

    @Test
    void nullAndBlankInputsAreSafe() {
        assertFalse(NetherRules.isDisallowed(null, "minecraft:ice"));
        assertFalse(NetherRules.isDisallowed(DEFAULT_ICE, null));
        assertFalse(NetherRules.isDisallowed(DEFAULT_ICE, "  "));
        assertFalse(NetherRules.isDisallowed(Arrays.asList(null, "", "  "), ""));
        assertFalse(NetherRules.isDisallowed(Arrays.asList(null, "", "  "), "minecraft:ice"));
        assertTrue(NetherRules.isDisallowed(Arrays.asList(null, "ice"), "minecraft:ice"));
    }

    @Test
    void buildHeightBoundary() {
        int max = new TheJourneyMattersConfig().maxBuildHeight;
        assertEquals(127, max);
        assertFalse(NetherRules.exceedsBuildHeight(126, max));
        assertTrue(NetherRules.exceedsBuildHeight(127, max));
        assertTrue(NetherRules.exceedsBuildHeight(200, max));
        assertFalse(NetherRules.exceedsBuildHeight(0, max));
    }
}
