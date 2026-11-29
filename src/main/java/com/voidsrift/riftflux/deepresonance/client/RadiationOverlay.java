package com.voidsrift.riftflux.deepresonance.client;

import com.voidsrift.riftflux.deepresonance.DeepResonanceConfig;
import com.voidsrift.riftflux.deepresonance.DeepResonanceContent;
import com.voidsrift.riftflux.deepresonance.item.ItemRadiationMonitor;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

/** Radiation reading in the corner of the screen while a radiation monitor is held. */
public final class RadiationOverlay {
    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.EXPERIENCE || DeepResonanceConfig.overlayX < 0) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        ItemStack held = mc.thePlayer == null ? null : mc.thePlayer.getHeldItem();
        if (held == null || held.getItem() != DeepResonanceContent.radiationMonitor) {
            return;
        }
        int value = ItemRadiationMonitor.reading(held);
        String text = value <= 0 ? StatCollector.translateToLocal("riftflux.deepresonance.radiation.none")
                : StatCollector.translateToLocalFormatted("riftflux.deepresonance.radiation.strength", value);
        mc.fontRenderer.drawStringWithShadow(text, DeepResonanceConfig.overlayX, DeepResonanceConfig.overlayY,
                value <= 0 ? 0xFF55FF55 : 0xFFFF5555);
    }
}
