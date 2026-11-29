package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.projectiledetonation.ProjectileDetonation;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Lets any arrow (not only burning ones) instantly detonate the explosive block it sticks into. Bomb flowers are swept by MixinEntityArrow_SweepBombFlowers.
 */
@Mixin(EntityArrow.class)
public abstract class MixinEntityArrow_DetonateExplosives {

    @Shadow private int field_145791_d;
    @Shadow private int field_145792_e;
    @Shadow private int field_145789_f;
    @Shadow private net.minecraft.block.Block field_145790_g;

    // Before the vanilla collision call, so burning arrows detonate instead of priming via BlockTNT.
    @Inject(
            method = "onUpdate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/block/Block;onEntityCollidedWithBlock(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V"
            )
    )
    private void riftflux$detonateStruckExplosive(CallbackInfo ci) {
        EntityArrow self = (EntityArrow) (Object) this;
        EntityLivingBase shooter = self.shootingEntity instanceof EntityLivingBase ? (EntityLivingBase) self.shootingEntity : null;
        ProjectileDetonation.onBlockHit(self.worldObj, field_145791_d, field_145792_e, field_145789_f, field_145790_g, shooter);
    }
}
