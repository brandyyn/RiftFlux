package com.voidsrift.riftflux.vortex.event;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.vortex.item.ModItems;
import com.voidsrift.riftflux.vortex.lib.helper.ItemHelper;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.item.EnumAction;
import net.minecraftforge.event.entity.player.PlayerUseItemEvent.Start;

/** Applies Gluttony's speed bonus after other food-use duration modifiers. */
public final class GluttonyCharmEatingSpeedHandler {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onPlayerUseItemStart(Start event) {
        if (event.entityPlayer == null
                || event.item == null
                || !ItemHelper.hasBauble(event.entityPlayer, ModItems.gluttonyCharm)
                || event.item.getItemUseAction() != EnumAction.eat
                || event.duration <= 0) {
            return;
        }

        float speedPercent = Math.max(0.0F, Math.min(99.0F, ModConfig.gluttonyCharmEatingSpeedPercent));
        event.duration = Math.max(1, (int) Math.ceil(event.duration * (1.0F - speedPercent / 100.0F)));
    }
}
