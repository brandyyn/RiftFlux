package com.voidsrift.riftflux.combat.volley;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.Entity;
import net.minecraftforge.event.entity.living.LivingAttackEvent;

public final class VolleyArrowEvents {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onLivingAttack(LivingAttackEvent event) {
        Entity directDamage = event.source.getSourceOfDamage();
        if (directDamage instanceof VolleyArrow
                && ((VolleyArrow) directDamage).riftFlux$isVolleyArrow()) {
            event.entityLiving.hurtResistantTime = 0;
        }
    }
}
