package com.astra.aei.client.gui;

import java.util.List;
import java.util.Locale;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import appeng.client.gui.Icon;
import appeng.client.gui.style.Blitter;
import appeng.client.gui.widgets.IconButton;

import com.astra.aei.AppliedEnoughItems;
import com.astra.aei.config.CustomSortOrder;
import com.astra.aei.config.SortOrderStore;

/**
 * Replaces AE2's own "sort by" button in storage terminals.
 * <p>
 * AE2's button only toggles the server-side {@code SortOrder} between name, mod
 * and amount. Since this mod picks the comparator on the client, that button
 * would do nothing at all - so it is swapped for this one, which cycles through
 * the four modes this mod actually supports.
 */
public class SortOrderButton extends IconButton {

    private static final ResourceLocation ICON_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            AppliedEnoughItems.MODID, "textures/guis/states.png");

    private final Runnable onChanged;

    public SortOrderButton(Runnable onChanged) {
        super(SortOrderButton::onPress);
        this.onChanged = onChanged;
    }

    /** Entry point for a plain left click: advances one step. */
    private static void onPress(Button button) {
        if (button instanceof SortOrderButton sortButton) {
            sortButton.cycle(false);
        }
    }

    /**
     * Advances to the next order, wrapping around at both ends.
     *
     * @param backwards true for a right click, which walks the list backwards
     */
    private void cycle(boolean backwards) {
        CustomSortOrder[] values = CustomSortOrder.values();
        CustomSortOrder current = SortOrderStore.get();
        CustomSortOrder next = values[Math.floorMod(current.ordinal() + (backwards ? -1 : 1), values.length)];

        // Persists to disk immediately, so the choice survives a restart.
        SortOrderStore.set(next);

        if (onChanged != null) {
            onChanged.run();
        }
    }

    /**
     * Right-click cycles backwards, matching AE2's other toggle buttons.
     */
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.active && this.visible && (button == 0 || button == 1) && this.clicked(mouseX, mouseY)) {
            this.playDownSound(Minecraft.getInstance().getSoundManager());
            this.cycle(button == 1);
            return true;
        }
        return false;
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (!this.visible) {
            return;
        }

        int yOffset = isHovered() ? 1 : 0;

        Icon background = isHovered() ? Icon.TOOLBAR_BUTTON_BACKGROUND_HOVER
                : isFocused() ? Icon.TOOLBAR_BUTTON_BACKGROUND_FOCUS
                        : Icon.TOOLBAR_BUTTON_BACKGROUND;

        background.getBlitter()
                .dest(getX() - 1, getY() + yOffset, 18, 20)
                .zOffset(2)
                .blit(guiGraphics);

        Blitter icon = iconFor(SortOrderStore.get());
        if (!this.active) {
            icon.opacity(0.5f);
        }
        icon.dest(getX(), getY() + 1 + yOffset).zOffset(3).blit(guiGraphics);
    }

    @Override
    protected Icon getIcon() {
        // Unused: renderWidget() draws the blitter from iconFor() instead.
        return Icon.SORT_BY_NAME;
    }

    @Override
    public List<Component> getTooltipMessage() {
        CustomSortOrder order = SortOrderStore.get();
        return List.of(
                Component.translatable("gui.applied_enough_items.sort_by"),
                Component.translatable("gui.applied_enough_items.sort_by." + order.name().toLowerCase(Locale.ROOT)));
    }

    /** The icon for each mode; only JEI needs a texture of our own. */
    private static Blitter iconFor(CustomSortOrder order) {
        return switch (order) {
            // The one icon AE2 does not have.
            case JEI -> Blitter.texture(ICON_TEXTURE, 16, 16).src(0, 0, 16, 16);
            case NAME -> Icon.SORT_BY_NAME.getBlitter();
            case AMOUNT -> Icon.SORT_BY_AMOUNT.getBlitter();
            case MOD -> Icon.SORT_BY_MOD.getBlitter();
        };
    }
}
