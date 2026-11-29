package com.voidsrift.riftflux.legendgear.locallooks;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.event.entity.living.LivingDeathEvent;

/**
 * Kill-trophy hook. Registered only when trophies are enabled, because
 * LivingDeathEvent fires for every living death.
 */
public final class LocalLooksTrophyEvents {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onLivingDeath(LivingDeathEvent event) {
        if (!(event.entityLiving instanceof EntityPlayerMP) || event.isCanceled() || event.source == null
                || !(event.source.getEntity() instanceof EntityPlayerMP)) {
            return;
        }
        LocalLooksContent.onPlayerKilled(
                (EntityPlayerMP) event.source.getEntity(),
                (EntityPlayerMP) event.entityLiving
        );
    }
}
