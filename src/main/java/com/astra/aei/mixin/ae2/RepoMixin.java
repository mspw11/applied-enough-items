package com.astra.aei.mixin.ae2;

import java.util.Comparator;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.astra.aei.config.SortOrderStore;
import com.astra.aei.sort.JEISortComparator;

import appeng.api.config.SortDir;
import appeng.api.config.SortOrder;
import appeng.api.stacks.AEKey;
import appeng.client.gui.me.common.Repo;
import appeng.menu.me.common.GridInventoryEntry;

/**
 * Replaces the comparator AE2 uses to lay out terminal contents.
 * <p>
 * {@code Repo.getComparator} is the single funnel for every storage screen -
 * ME terminal, ME chest, portable cells - so overriding it here covers them all
 * without touching a single screen class.
 * <p>
 * Injected at HEAD with a cancelled return value rather than with
 * {@code @Overwrite}: the original method is a pure switch over its arguments,
 * so cancelling it loses nothing, and a HEAD injection keeps the mixin valid
 * even if AE2 adds branches to the method later.
 */
@Mixin(value = Repo.class, remap = false)
public abstract class RepoMixin {

    /**
     * Answers with this mod's comparator for the order the player picked.
     * <p>
     * Amount sorting has nothing mod-specific about it, so that case delegates
     * to AE2's own comparators instead of duplicating them.
     */
    @Inject(method = "getComparator", at = @At("HEAD"), cancellable = true)
    private void aei$useCustomSortOrder(SortOrder sortOrder, SortDir sortDir,
            CallbackInfoReturnable<Comparator<? super GridInventoryEntry>> cir) {
        boolean ascending = sortDir == SortDir.ASCENDING;
        cir.setReturnValue(switch (SortOrderStore.get()) {
            case JEI -> byKey(ascending ? JEISortComparator.JEI_ASC : JEISortComparator.JEI_DESC);
            case NAME -> byKey(ascending ? JEISortComparator.NAME_ASC : JEISortComparator.NAME_DESC);
            case MOD -> byKey(ascending ? JEISortComparator.MOD_ASC : JEISortComparator.MOD_DESC);
            case AMOUNT -> ascending ? Repo.AMOUNT_ASC : Repo.AMOUNT_DESC;
        });
    }

    /** Compares entries by the key they hold, using the given key comparator. */
    private static Comparator<GridInventoryEntry> byKey(Comparator<AEKey> keyComparator) {
        return Comparator.comparing(GridInventoryEntry::getWhat, keyComparator);
    }
}
