package astro.tjm.rules;

import java.util.Collection;
import java.util.Locale;

/**
 * Pure helpers for the Nether build rules. Intentionally free of Minecraft imports
 * so they can be unit tested without a game environment.
 */
public final class NetherRules {
    private static final String DEFAULT_NAMESPACE = "minecraft";

    private NetherRules() {
    }

    /**
     * Normalizes a block id: trims, lowercases and prepends {@code minecraft:} when no namespace is given.
     *
     * @return the normalized id, or {@code null} if {@code id} is null or blank
     */
    public static String normalizeId(String id) {
        if (id == null) {
            return null;
        }

        String trimmed = id.trim().toLowerCase(Locale.ROOT);
        if (trimmed.isEmpty()) {
            return null;
        }

        return trimmed.indexOf(':') < 0 ? DEFAULT_NAMESPACE + ":" + trimmed : trimmed;
    }

    /**
     * Whether {@code blockId} is in the {@code disallowed} collection, comparing normalized ids.
     * Null or blank entries and a null collection never match.
     */
    public static boolean isDisallowed(Collection<String> disallowed, String blockId) {
        String normalized = normalizeId(blockId);
        if (disallowed == null || normalized == null) {
            return false;
        }

        for (String entry : disallowed) {
            if (normalized.equals(normalizeId(entry))) {
                return true;
            }
        }

        return false;
    }

    /**
     * Whether a block at height {@code y} is at or above the allowed maximum.
     */
    public static boolean exceedsBuildHeight(int y, int max) {
        return y >= max;
    }
}
