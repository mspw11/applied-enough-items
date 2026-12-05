package com.astra.aei.client;

import com.astra.aei.AppliedEnoughItems;
import com.astra.aei.sort.FluidRegistrationOrder;
import com.astra.aei.sort.ItemCreativeModeTabOrder;
import com.astra.aei.sort.ModNameOrder;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

/**
 * Builds the lookup tables the comparator needs.
 * <p>
 * Joining a world is the earliest point where the client has a level, the
 * enabled feature flags and the synced registries - everything the creative
 * inventory needs to be built.
 */
@EventBusSubscriber(modid = AppliedEnoughItems.MODID, value = Dist.CLIENT)
public final class ClientInit {

    @SubscribeEvent
    public static void onPlayerJoin(ClientPlayerNetworkEvent.LoggingIn event) {
        // Resolve the mod order now rather than on the first sort, so opening a
        // terminal does not pay for the mod list scan while rendering.
        ModNameOrder.ranks();

        ItemCreativeModeTabOrder.init();
        FluidRegistrationOrder.init();
    }

    private ClientInit() {
    }
}
