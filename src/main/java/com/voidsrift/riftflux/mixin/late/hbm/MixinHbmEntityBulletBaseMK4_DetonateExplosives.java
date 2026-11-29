package com.voidsrift.riftflux.mixin.late.hbm;

import com.voidsrift.riftflux.projectiledetonation.ProjectileDetonation;
import net.minecraft.entity.Entity;
import net.minecraft.util.MovingObjectPosition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Runs before HBM's own shot handling so TNT, bomb flowers and all HBM explosives (barrels included,
 * which ignore shots by default) detonate instantly; HBM then finds air.
 */
@Pseudo
@Mixin(targets = "com.hbm.entity.projectile.EntityBulletBaseMK4", remap = false)
public abstract class MixinHbmEntityBulletBaseMK4_DetonateExplosives {

    @Inject(method = "onImpact(Lnet/minecraft/util/MovingObjectPosition;)V", at = @At("HEAD"), require = 0)
    private void riftflux$detonateStruckExplosive(MovingObjectPosition mop, CallbackInfo ci) {
        if (mop.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) {
            return;
        }
        Entity self = (Entity) (Object) this;
        ProjectileDetonation.onBlockHit(self.worldObj, mop.blockX, mop.blockY, mop.blockZ,
                self.worldObj.getBlock(mop.blockX, mop.blockY, mop.blockZ), null);
    }
}
