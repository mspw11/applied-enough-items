package com.astra.aei.sort;

import java.text.CollationKey;
import java.text.Collator;
import java.util.Comparator;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.client.Minecraft;

import appeng.api.stacks.AEKey;

/**
 * Locale-aware ordering for AE2 key names.
 * <p>
 * AE2 itself compares {@code getDisplayName().getString()} with
 * {@link String#CASE_INSENSITIVE_ORDER}, i.e. by raw UTF-16 code unit. That is
 * fine for English, but a Chinese name list ends up ordered by Unicode code
 * point, which looks completely random in game (and is in fact unrelated to
 * how the names are read). AE2 even has a FIXME about it in {@code KeySorters}.
 * <p>
 * This comparator instead compares {@link CollationKey}s produced by a
 * {@link Collator} for the language the game is currently running in. For
 * Chinese that means pinyin order, for English plain alphabetical order, and
 * for other languages whatever ordering that language expects.
 * <p>
 * Collation keys are cached per display string: building one costs far more
 * than the comparison itself, while a terminal re-sorts the same keys over and
 * over (every network update, every search keystroke).
 * <p>
 * Only used from the client thread while a terminal screen is open, so the
 * shared {@link Collator} is not synchronized.
 */
public final class NameOrder {

    /**
     * Upper bound for the cache. Roughly the number of distinct keys a large
     * pack can show; past it the cache is dropped wholesale rather than
     * evicted entry by entry, since rebuilding is cheap compared to sorting.
     */
    private static final int CACHE_LIMIT = 16384;

    /** Display name to collation key. Cleared when the game language changes. */
    private static final Map<String, CollationKey> CACHE = new ConcurrentHashMap<>();

    /** Collator for {@link #collatorLanguage}; rebuilt when the language changes. */
    private static Collator collator;
    private static String collatorLanguage;

    /**
     * Ascending name order: pinyin/alphabetical first, then case-insensitive
     * string order, then the registry id so that two keys sharing a name
     * (common with mods that add "Diamond" variants) still sort deterministically.
     */
    public static final Comparator<AEKey> ASC = (left, right) -> {
        String leftName = left.getDisplayName().getString();
        String rightName = right.getDisplayName().getString();

        int result = collationKey(leftName).compareTo(collationKey(rightName));
        if (result != 0) {
            return result;
        }

        // Collation ignores case at SECONDARY strength, so names that differ
        // only in case still need a stable order.
        result = String.CASE_INSENSITIVE_ORDER.compare(leftName, rightName);
        if (result != 0) {
            return result;
        }

        return left.getId().compareTo(right.getId());
    };

    /** {@link #ASC} reversed. */
    public static final Comparator<AEKey> DESC = ASC.reversed();

    private static CollationKey collationKey(String name) {
        CollationKey cached = CACHE.get(name);
        if (cached != null) {
            return cached;
        }

        if (CACHE.size() >= CACHE_LIMIT) {
            CACHE.clear();
        }

        CollationKey created = collator().getCollationKey(name);
        CACHE.put(name, created);
        return created;
    }

    private static Collator collator() {
        String language = currentLanguage();
        if (collator == null || !language.equals(collatorLanguage)) {
            // The game language can be changed at runtime; the cached keys were
            // built for the old locale, so drop them too.
            collator = Collator.getInstance(localeFor(language));
            // SECONDARY compares letters first and case/accents second, which
            // is what a player expects from "sort by name".
            collator.setStrength(Collator.SECONDARY);
            collatorLanguage = language;
            CACHE.clear();
        }
        return collator;
    }

    /**
     * @return the language code the game is currently using, e.g. {@code zh_cn}
     */
    private static String currentLanguage() {
        var minecraft = Minecraft.getInstance();
        if (minecraft != null) {
            var languageManager = minecraft.getLanguageManager();
            if (languageManager != null) {
                return languageManager.getSelected();
            }
        }
        return Locale.getDefault().toLanguageTag();
    }

    /**
     * Minecraft uses {@code zh_cn}, Java expects {@code zh-CN}; unknown or
     * malformed codes fall back to the JVM default locale.
     */
    private static Locale localeFor(String language) {
        try {
            Locale locale = Locale.forLanguageTag(language.replace('_', '-'));
            return locale.getLanguage().isEmpty() ? Locale.getDefault() : locale;
        } catch (RuntimeException e) {
            return Locale.getDefault();
        }
    }

    private NameOrder() {
    }
}
