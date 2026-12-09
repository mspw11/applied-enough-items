package com.astra.aei.mixin.ae2;

import java.util.List;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import appeng.api.config.SortOrder;
import appeng.client.gui.me.common.MEStorageScreen;
import appeng.client.gui.me.common.Repo;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.style.TerminalStyle;
import appeng.client.gui.widgets.SettingToggleButton;
import appeng.menu.me.common.MEStorageMenu;

import com.astra.aei.client.gui.SortOrderButton;

/**
 * Swaps AE2's sort-order button for one that cycles this mod's four modes.
 * <p>
 * The replacement happens at the end of the constructor, before the screen's
 * {@code init()} runs, so the toolbar registers our button instead of the
 * original one. This also covers every subclass of {@code MEStorageScreen}
 * (crafting terminal, pattern access terminal, ...), since they all run this
 * constructor.
 */
@Mixin(value = MEStorageScreen.class, remap = false)
public abstract class MEStorageScreenMixin {

    @Shadow
    @Final
    private TerminalStyle style;

    @Shadow
    @Final
    protected Repo repo;

    @Shadow
    private SettingToggleButton<SortOrder> sortByToggle;

    /**
     * Replaces the button in place, keeping its slot in the toolbar.
     * <p>
     * Runs after the constructor has created AE2's button and added it to the
     * toolbar, but before {@code init()} copies that toolbar onto the screen -
     * so the screen only ever sees our button.
     */
    @Inject(method = "<init>", at = @At("RETURN"))
    private void aei$replaceSortOrderButton(MEStorageMenu menu, Inventory playerInventory, Component title,
            ScreenStyle screenStyle, CallbackInfo ci) {
        // Terminals without a sort button (e.g. the pattern access terminal).
        if (!this.style.isSortable()) {
            return;
        }

        var toolbar = ((AEBaseScreenAccessor) (Object) this).aei$getVerticalToolbar();
        List<Button> buttons = ((VerticalButtonBarAccessor) toolbar).aei$getButtons();

        int index = buttons.indexOf(this.sortByToggle);
        if (index < 0) {
            return;
        }

        buttons.set(index, new SortOrderButton(this.repo::updateView));
    }
}
