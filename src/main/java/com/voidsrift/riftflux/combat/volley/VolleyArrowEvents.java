package com.voidsrift.riftflux.combat.volley;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.Entity;
import net.minecraftforge.event.entity.living.LivingAttackEvent;

@EventBusSubscriber
public final class VolleyArrowEvents {

    private VolleyArrowEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingAttack(LivingAttackEvent event) {
        Entity directDamage = event.source.getSourceOfDamage();
        if (directDamage instanceof VolleyArrow
                && ((VolleyArrow) directDamage).riftFlux$isVolleyArrow()) {
            event.entityLiving.hurtResistantTime = 0;
        }
    }
}
