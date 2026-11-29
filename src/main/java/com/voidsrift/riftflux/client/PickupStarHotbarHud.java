package com.voidsrift.riftflux.client;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.dualhotbar.DualHotbarConfig;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;

public final class PickupStarHotbarHud {

    private static final PickupStarHotbarHud INSTANCE = new PickupStarHotbarHud();
    private static boolean bootstrapped;

    public static void bootstrap() {
        if (bootstrapped) {
            return;
        }
        bootstrapped = true;
        MinecraftForge.EVENT_BUS.register(INSTANCE);
    }

    /**
     * Post fires once per HUD element, so the element-type test comes first; then the star counter, so nothing else
     * runs while no main-inventory star exists. GL state work happens only when a hotbar star is actually visible.
     */
    @SubscribeEvent
    public void onHud(RenderGameOverlayEvent.Post e) {
        if (e.type != RenderGameOverlayEvent.ElementType.ALL) return;
        if (!ModConfig.enableItemPickupStar || !ModConfig.itemPickupStarShowHotbarHud) return;
        if (!PickupStarClientTracker.hasAnyMainStar()) return;

        final Minecraft mc = Minecraft.getMinecraft();
        final EntityPlayer player = mc.thePlayer;
        if (player == null) return;

        final boolean dualEnabled = DualHotbarConfig.enable;
        final int totalSlots = 9 * (dualEnabled ? DualHotbarConfig.numHotbars : 1);
        int first = 0;
        while (first < totalSlots && !PickupStarClientTracker.hasMainStar(player, first)) {
            first++;
        }
        if (first == totalSlots) return;

        final boolean longHotbar = dualEnabled && !DualHotbarConfig.twoLayerRendering;
        final int columns = longHotbar ? 18 : 9;
        final int baseX = (e.resolution.getScaledWidth() / 2) - 90 + 2 + (longHotbar ? -90 : 0);
        final int baseY = e.resolution.getScaledHeight() - 16 - 3;

        PickupStarDraw.begin(mc);
        try {
            for (int i = first; i < totalSlots; i++) {
                if (i != first && !PickupStarClientTracker.hasMainStar(player, i)) continue;
                PickupStarDraw.quad(baseX + (i % columns) * 20, baseY - (i / columns) * 20);
            }
        } finally {
            PickupStarDraw.end();
        }
    }
}
