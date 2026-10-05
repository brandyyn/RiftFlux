package com.voidsrift.riftflux.battlegear;

import com.voidsrift.riftflux.dualhotbar.RenderHandler;
import com.voidsrift.riftflux.asgardshield.ItemAsgardShield;
import com.voidsrift.riftflux.asgardshield.AsgardShieldHud;
import com.voidsrift.riftflux.client.hud.HudHealthRowHelper;
import mods.battlegear2.api.core.IInventoryPlayerBattle;
import net.minecraft.item.ItemStack;
import mods.battlegear2.api.RenderItemBarEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraftforge.common.MinecraftForge;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Anchors Battlegear's shield bar above RiftFlux's held-item tooltip. */
public final class BattlegearShieldBarLayout {
    private static final int BAR_HEIGHT = 9;
    // Keep the bar two pixels farther above the held-item tooltip than the
    // original one-pixel separation.
    private static final int TOOLTIP_GAP = 3;

    private BattlegearShieldBarLayout() {
    }

    public static void bootstrap() {
        MinecraftForge.EVENT_BUS.register(new BattlegearShieldBarLayout());
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onShieldBar(RenderItemBarEvent.ShieldBar event) {
        if (event == null || event.resolution == null) {
            return;
        }

        Minecraft minecraft = Minecraft.getMinecraft();
        EntityClientPlayerMP player = minecraft == null ? null : minecraft.thePlayer;
        if (player == null) {
            return;
        }
        ItemStack offhand = ((IInventoryPlayerBattle) player.inventory).battlegear2$getCurrentOffhandWeapon();
        if (offhand != null && offhand.getItem() instanceof ItemAsgardShield) {
            event.setCanceled(true);
            return;
        }

        int tooltipTopY = RenderHandler.getHeldItemTooltipTopY(minecraft, player);
        if (tooltipTopY == Integer.MIN_VALUE) {
            return;
        }

        int screenHeight = event.resolution.getScaledHeight();
        int defaultBarY = getDefaultBarY(player, screenHeight);
        int heartsTopY = screenHeight - 39
                - (HudHealthRowHelper.getHealthRows(player) - 1) * 10
                - AsgardShieldHud.getDualHotbarShiftY();
        int targetBarY = heartsTopY - BAR_HEIGHT - TOOLTIP_GAP;
        if (RenderHandler.isHeldItemTooltipVisible(minecraft, player)) {
            targetBarY = Math.min(targetBarY, tooltipTopY - BAR_HEIGHT - TOOLTIP_GAP);
        }
        event.yOffset = targetBarY - defaultBarY;
    }

    private static int getDefaultBarY(EntityClientPlayerMP player, int screenHeight) {
        int y = screenHeight - 35;
        if (player.capabilities.isCreativeMode) {
            if (player.ridingEntity != null) {
                y -= 5;
            }
            return y;
        }

        y -= 16;
        if (player.ridingEntity != null
                || player.getAir() < 300
                || player.getTotalArmorValue() > 0) {
            y -= 10;
        }
        return y;
    }
}
