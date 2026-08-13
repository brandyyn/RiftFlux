package com.voidsrift.riftflux.client;

import com.voidsrift.riftflux.ModConfig;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import zairus.worldexplorer.archery.items.SlingshotAmmoHelper;

@EventBusSubscriber(side = Side.CLIENT)
public final class RiftExplorerSlingshotAmmoTooltipHandler {

    private RiftExplorerSlingshotAmmoTooltipHandler() {
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        if (event == null || event.itemStack == null || event.toolTip == null || !ModConfig.enableRiftExplorerModule) {
            return;
        }
        SlingshotAmmoHelper.addSlingshotAmmoTooltip(event.itemStack, event.toolTip);
    }
}
