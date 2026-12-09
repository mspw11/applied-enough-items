package com.astra.aei.sort;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModInfo;

/**
 * Ranks mod ids the way JEI groups ingredients by default: {@code minecraft}
 * first, then every other mod ordered by its display name.
 * <p>
 * The upstream mod fell back to {@code modId.hashCode()} for anything outside a
 * hard-coded priority list, which made the mod order effectively random and
 * differ between game sessions. Sorting by display name is what JEI does, and
 * it is stable across runs.
 */
public final class ModNameOrder {

    private static final String MINECRAFT = "minecraft";

    /** Lazily built, then reused for the rest of the session. */
    private static Map<String, Integer> ranks;

    /**
     * @return the mod's position in the JEI mod order, or
     *         {@link Integer#MAX_VALUE} if the mod is unknown
     */
    public static int getRank(String modId) {
        return ranks().getOrDefault(modId, Integer.MAX_VALUE);
    }

    /**
     * The mod order, built on first use and cached afterwards.
     * <p>
     * Synchronized because the first call can come from the render thread while
     * another screen is still initializing; every later call is a plain map read.
     *
     * @return mod id to rank, empty if called before mod loading finished
     */
    public static synchronized Map<String, Integer> ranks() {
        if (ranks == null) {
            ranks = build();
        }
        return ranks;
    }

    private static Map<String, Integer> build() {
        var modList = ModList.get();
        if (modList == null) {
            // Called before mod loading finished; treat every mod as equal.
            return Map.of();
        }

        List<IModInfo> mods = new ArrayList<>(modList.getMods());
        mods.sort(Comparator
                // `false` sorts before `true`, so minecraft ends up first.
                .comparing((IModInfo info) -> !MINECRAFT.equals(info.getModId()))
                .thenComparing(IModInfo::getDisplayName, String.CASE_INSENSITIVE_ORDER)
                // Two mods may share a display name; mod id keeps it deterministic.
                .thenComparing(IModInfo::getModId));

        Map<String, Integer> result = new HashMap<>(mods.size() * 2);
        for (int i = 0; i < mods.size(); i++) {
            result.put(mods.get(i).getModId(), i);
        }
        return result;
    }

    private ModNameOrder() {
    }
}
