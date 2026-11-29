package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.mixinhooks.ISpawnerOrigin;
import net.minecraft.entity.Entity;
import net.minecraft.tileentity.MobSpawnerBaseLogic;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Marks spawner mobs before the spawner's NBT round trip and world add, so the flag is saved with them.
 * Forge 1.7.10 fires no event for spawner spawns. Registered only when a rule uses spawned=.
 */
@Mixin(MobSpawnerBaseLogic.class)
public abstract class MixinMobSpawnerBaseLogic_MarkSpawnerOrigin {
    @Inject(method = "func_98265_a", at = @At("HEAD"))
    private void riftflux$markSpawnerOrigin(Entity entity, CallbackInfoReturnable<Entity> cir) {
        // The client renderer also calls this for the spinning display mob; only mark real spawns.
        if (entity instanceof ISpawnerOrigin && entity.worldObj != null && !entity.worldObj.isRemote) {
            ((ISpawnerOrigin) entity).riftflux$markFromSpawner();
        }
    }
}
