package com.astra.aei.config;

import java.util.Locale;

/**
 * The sort orders a player can pick for AE2 storage terminals.
 * <p>
 * Declaration order is load-bearing: the sort button in the terminal cycles
 * through {@link #values()} in exactly this order, so reordering the constants
 * changes what the button does. The name written to the config file is the
 * constant name in lower case, which means renaming a constant silently resets
 * that player's choice to the default.
 */
public enum CustomSortOrder {

    /** Mimics the order of JEI's ingredient list. */
    JEI,

    /**
     * Order by display name, using the collation rules of the game language
     * (pinyin for Chinese, alphabetical for English).
     */
    NAME,

    /** AE2's native order by stored amount. */
    AMOUNT,

    /** AE2's native order, grouped by mod. */
    MOD;

    /**
     * Resolves a stored name, falling back to {@link #JEI} for anything
     * unrecognised - a hand-edited or outdated file must not break terminals.
     */
    public static CustomSortOrder byName(String name) {
        try {
            return valueOf(name.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            return JEI;
        }
    }
}
