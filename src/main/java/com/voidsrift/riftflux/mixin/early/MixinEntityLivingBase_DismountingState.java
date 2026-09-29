package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.entity.IDismountingState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Marks the span of vanilla {@code dismountEntity} ({@link IDismountingState}). */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_DismountingState implements IDismountingState {
    @Unique
    private boolean riftflux$dismounting;

    @Override
    public boolean riftflux$isDismounting() {
        return riftflux$dismounting;
    }

    @Inject(method = "dismountEntity(Lnet/minecraft/entity/Entity;)V", at = @At("HEAD"))
    private void riftflux$startDismount(Entity mount, CallbackInfo ci) {
        riftflux$dismounting = true;
    }

    @Inject(method = "dismountEntity(Lnet/minecraft/entity/Entity;)V", at = @At("RETURN"))
    private void riftflux$endDismount(Entity mount, CallbackInfo ci) {
        riftflux$dismounting = false;
    }
}
