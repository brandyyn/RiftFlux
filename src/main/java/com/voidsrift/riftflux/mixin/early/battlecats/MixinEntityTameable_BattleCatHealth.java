package com.voidsrift.riftflux.mixin.early.battlecats;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityTameable;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Tamed cats get a fighting pet's health, as tamed wolves do in EntityWolf.setTamed. EntityOcelot does not override
 * setTamed, so the base method is hooked; other tameables are rejected on the first check. Also runs when a tamed cat
 * loads (readEntityFromNBT calls setTamed).
 */
@Mixin(EntityTameable.class)
public abstract class MixinEntityTameable_BattleCatHealth {
    @Inject(method = "setTamed(Z)V", at = @At("TAIL"))
    private void riftflux$battleCatHealth(boolean tamed, CallbackInfo ci) {
        if ((Object) this instanceof EntityOcelot) {
            ((EntityOcelot) (Object) this).getEntityAttribute(SharedMonsterAttributes.maxHealth)
                    .setBaseValue(tamed ? ModConfig.battleCatsTamedMaxHealth : 10.0D);
        }
    }
}
