package com.astra.aei;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/**
 * Client-only half of the mod: hooks up the config screen shown in the mod list.
 */
@Mod(value = AppliedEnoughItems.MODID, dist = Dist.CLIENT)
public class AppliedEnoughItemsClient {

    public AppliedEnoughItemsClient(ModContainer container) {
        // Adds the "Config" button in Mods > Applied Enough Item.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}
