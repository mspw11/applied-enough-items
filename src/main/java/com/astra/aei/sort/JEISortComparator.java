package com.astra.aei.sort;

import java.util.Comparator;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;

/**
 * Reproduces the ordering of JEI's ingredient list for AE2 keys.
 * <p>
 * Each stage only breaks ties left by the previous one, in the order JEI
 * applies them: mod, ingredient type, then the position inside the creative
 * inventory (items) or the fluid registry (fluids). JEI 19 has no lookup
 * history stage in its sorter, so neither do we.
 * <p>
 * Every stage is an O(1) lookup into a map that is built once per session, so
 * the chain can be evaluated on every comparison without caching a sorted list.
 */
public final class JEISortComparator {

    /**
     * JEI's ingredient order, ascending.
     * <p>
     * The trailing {@link NameOrder#ASC} is a safety net for keys the stages
     * above cannot separate: subtype variants sharing one creative-tab slot
     * (potions, enchanted books), and anything that never shows up in a
     * creative tab at all. Without it their order would follow hash-map
     * iteration and jump around between refreshes.
     */
    public static final Comparator<AEKey> JEI_ASC = Comparator
            .comparingInt((AEKey key) -> ModNameOrder.getRank(key.getModId()))
            .thenComparingInt(JEISortComparator::getTypeRank)
            .thenComparingInt(JEISortComparator::getCreativeTabRank)
            .thenComparingInt(JEISortComparator::getFluidRank)
            .thenComparing(NameOrder.ASC);

    /** {@link #JEI_ASC} reversed: same grouping, read from the bottom up. */
    public static final Comparator<AEKey> JEI_DESC = JEI_ASC.reversed();

    /**
     * Name order. Unlike AE2's own {@code KeySorters.NAME_ASC} - which compares
     * raw UTF-16 code units and therefore scrambles Chinese names - this is
     * locale aware, see {@link NameOrder}.
     */
    public static final Comparator<AEKey> NAME_ASC = NameOrder.ASC;

    /** {@link #NAME_ASC} reversed. */
    public static final Comparator<AEKey> NAME_DESC = NameOrder.DESC;

    /**
     * AE2's mod grouping, with a name order inside each mod.
     * <p>
     * AE2's own {@code KeySorters.MOD_ASC} compares nothing but the mod id, so
     * every item of one mod comes out in whatever order the underlying map
     * iterates in. Adding {@link #NAME_ASC} as a tie-breaker makes that stable
     * and readable.
     */
    public static final Comparator<AEKey> MOD_ASC = Comparator
            .comparing(AEKey::getModId, String.CASE_INSENSITIVE_ORDER)
            .thenComparing(NAME_ASC);

    /** {@link #MOD_ASC} reversed. */
    public static final Comparator<AEKey> MOD_DESC = MOD_ASC.reversed();

    /**
     * Items before fluids, so a terminal reads like a JEI list with the item
     * columns first. Key types beyond those two (added by add-ons) sort last
     * rather than throwing.
     */
    private static int getTypeRank(AEKey key) {
        if (key instanceof AEItemKey) {
            return 0;
        }
        if (key instanceof AEFluidKey) {
            return 1;
        }
        return 2;
    }

    /** Creative-inventory position for items; fluids have no tab, so they tie. */
    private static int getCreativeTabRank(AEKey key) {
        return key instanceof AEItemKey itemKey
                ? ItemCreativeModeTabOrder.getRank(itemKey.getItem())
                : 0;
    }

    /** Registration order for fluids; items tie here. */
    private static int getFluidRank(AEKey key) {
        return key instanceof AEFluidKey fluidKey
                ? FluidRegistrationOrder.getRank(fluidKey.getFluid())
                : 0;
    }

    private JEISortComparator() {
    }
}
