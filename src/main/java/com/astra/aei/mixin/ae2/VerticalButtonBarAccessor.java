package com.astra.aei.mixin.ae2;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.gui.components.Button;

import appeng.client.gui.widgets.VerticalButtonBar;

/**
 * Gives access to the button list behind the left toolbar so that AE2's sort
 * button can be swapped for ours in place (keeping its position in the bar).
 */
@Mixin(value = VerticalButtonBar.class, remap = false)
public interface VerticalButtonBarAccessor {

    @Accessor("buttons")
    List<Button> aei$getButtons();
}
