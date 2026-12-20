package com.voidsrift.riftflux.mixin.late.stattweaker;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.HashMap;
import net.minecraftforge.event.entity.living.LivingEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Short-circuits StatTweaker's StatHandler.heal(LivingUpdateEvent) immediately when newHealing
 * is empty, eliminating per-mob-per-tick EntityList.getEntityString and HashMap.get lookups on
 * both client and server threads.
 */
@Pseudo
@Mixin(targets = "alexsocol.stattweaker.StatHandler", remap = false)
public abstract class MixinStatTweakerStatHandler_FastHeal {
    @Shadow
    @Final
    private static HashMap<?, ?> newHealing;

    @WrapMethod(method = "heal")
    private void riftflux$skipEmptyHeal(LivingEvent.LivingUpdateEvent event, Operation<Void> original) {
        HashMap<?, ?> map = newHealing;
        if (map == null || map.isEmpty()) {
            return;
        }
        original.call(event);
    }
}
