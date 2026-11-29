package com.voidsrift.riftflux.mixin.early.minecart;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityTracker;
import net.minecraft.entity.item.EntityMinecart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Tracks carts every tick instead of every third tick. With faster carts, three ticks between position updates is
 * visible as stutter on other clients. Only moving carts send updates, so parked carts cost nothing extra.
 */
@Mixin(EntityTracker.class)
public abstract class MixinEntityTracker_CartUpdates {
    @ModifyVariable(method = "addEntityToTracker(Lnet/minecraft/entity/Entity;IIZ)V", at = @At("HEAD"),
            argsOnly = true, ordinal = 1)
    private int riftflux$trackCartsEveryTick(int updateFrequency, Entity entity, int range, int frequency,
            boolean sendVelocity) {
        return entity instanceof EntityMinecart && updateFrequency > 1 ? 1 : updateFrequency;
    }
}
