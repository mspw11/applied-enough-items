package com.astra.aei.sort;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.material.Fluid;

/**
 * Maps every fluid to its registration order, which is how JEI orders fluids
 * inside a single mod.
 * <p>
 * The upstream mod read the registry through JEI's internal platform helper.
 * Using the vanilla registry directly does the same thing without depending on
 * JEI internals that are free to move between versions.
 */
public final class FluidRegistrationOrder {

    /** Fluid to registration index. Absent means "not registered". */
    private static final Map<Fluid, Integer> RANKS = new HashMap<>();

    /** Set once the map has been built successfully. */
    private static boolean initialized;

    /**
     * Builds the rank map from the fluid registry.
     * <p>
     * Unlike the creative tabs this needs no level: the registry is frozen
     * before the client joins a world. Safe to call repeatedly.
     */
    public static void init() {
        if (initialized) {
            return;
        }

        // Source fluids only: a flowing fluid is the same entry to the player and
        // would otherwise take up half of the list.
        List<Fluid> fluids = BuiltInRegistries.FLUID.stream()
                .filter(fluid -> fluid.isSource(fluid.defaultFluidState()))
                .toList();

        for (int i = 0; i < fluids.size(); i++) {
            RANKS.put(fluids.get(i), i);
        }

        initialized = true;
    }

    /**
     * @return the fluid's registration index, or {@link Integer#MAX_VALUE} if
     *         the fluid is not registered
     */
    public static int getRank(Fluid fluid) {
        if (!initialized) {
            init();
        }
        return RANKS.getOrDefault(fluid, Integer.MAX_VALUE);
    }

    private FluidRegistrationOrder() {
    }
}
