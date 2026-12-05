package com.astra.aei.mixin.ae2;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.widgets.VerticalButtonBar;

/**
 * {@code AEBaseScreen} keeps its left toolbar private and only exposes
 * {@code addToLeftToolbar}. We need the bar itself to reach its button list.
 */
@Mixin(value = AEBaseScreen.class, remap = false)
public interface AEBaseScreenAccessor {

    @Accessor("verticalToolbar")
    VerticalButtonBar aei$getVerticalToolbar();
}
