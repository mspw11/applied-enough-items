package com.astra.aei.sort;

import java.util.HashMap;
import java.util.Map;

import com.astra.aei.AppliedEnoughItems;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Maps every item to its position in the creative inventory, which is the order
 * JEI uses inside a single mod.
 * <p>
 * The traversal mirrors JEI's {@code ItemStackListFactory}: category tabs only,
 * built with full operator permissions, plus the search-tab display items.
 * Unlike JEI we do <em>not</em> skip tabs tagged {@code hidden_from_recipe_viewers}
 * - those items still sit in AE2 storage and need a rank, otherwise they would
 * all collapse to the end of the list.
 */
public final class ItemCreativeModeTabOrder {

    /** Item to position in the creative inventory. Absent means "no tab". */
    private static final Map<Item, Integer> RANKS = new HashMap<>();

    /** Set once the map has been built successfully. */
    private static boolean initialized;

    /**
     * Builds the rank map from the creative inventory.
     * <p>
     * Has to run on the client thread with a level present: tab contents depend
     * on the enabled feature flags and on the synced registries, neither of
     * which exists before joining a world. Normally called from
     * {@code ClientInit} on world join; {@link #getRank(Item)} retries if that
     * was skipped.
     * <p>
     * Safe to call repeatedly - the second call is a no-op.
     */
    public static void init() {
        if (initialized) {
            return;
        }

        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            // Not in a world yet; leave initialized = false so getRank() retries.
            return;
        }

        var parameters = new CreativeModeTab.ItemDisplayParameters(
                level.enabledFeatures(), true, level.registryAccess());

        int rank = 0;
        for (CreativeModeTab tab : CreativeModeTabs.allTabs()) {
            if (tab.getType() != CreativeModeTab.Type.CATEGORY) {
                continue;
            }

            try {
                tab.buildContents(parameters);
            } catch (RuntimeException | LinkageError e) {
                // One mod shipping a broken tab must not take the whole list down.
                AppliedEnoughItems.LOGGER.warn("Failed to build creative tab {}, skipping it",
                        tab.getDisplayName().getString(), e);
                continue;
            }

            rank = addItems(tab.getDisplayItems(), rank);

            // Items a tab only exposes on its search page still belong to it.
            var searchItems = tab.getSearchTabDisplayItems();
            if (!searchItems.isEmpty()) {
                rank = addItems(searchItems, rank);
            }
        }

        initialized = true;
    }

    /**
     * Assigns ranks to the given stacks, skipping empty ones.
     *
     * @return the next free rank
     */
    private static int addItems(Iterable<ItemStack> items, int rank) {
        int next = rank;
        for (ItemStack stack : items) {
            if (stack.isEmpty()) {
                continue;
            }
            // First occurrence wins: an item shown in several tabs keeps the
            // position of the earliest one, like it does in JEI.
            if (RANKS.putIfAbsent(stack.getItem(), next) == null) {
                next++;
            }
        }
        return next;
    }

    /**
     * @return the item's position in the creative inventory, or
     *         {@link Integer#MAX_VALUE} if it never appears in any tab
     */
    public static int getRank(Item item) {
        if (!initialized) {
            // Safety net: ClientInit normally builds this on world join. If that
            // was skipped (no level yet), retry here instead of silently
            // returning "no rank" for every item.
            init();
        }
        return RANKS.getOrDefault(item, Integer.MAX_VALUE);
    }

    private ItemCreativeModeTabOrder() {
    }
}
