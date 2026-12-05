package com.astra.aei;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.fml.common.Mod;

/**
 * Brings JEI's sort order to Applied Energistics 2 terminals.
 * <p>
 * The whole mod is a client-side patch: it registers no blocks, items, menus or
 * network packets, and a dedicated server is free to run without it. There is
 * therefore nothing to set up on the mod bus.
 */
@Mod(AppliedEnoughItems.MODID)
public class AppliedEnoughItems {

    public static final String MODID = "applied_enough_items";

    public static final Logger LOGGER = LogUtils.getLogger();

    public AppliedEnoughItems() {
        // Nothing to register. The sort order lives in
        // config/applied_enough_items-client.json and is only ever changed by
        // the button inside the terminal, so it is not a mod config screen entry.
    }
}
