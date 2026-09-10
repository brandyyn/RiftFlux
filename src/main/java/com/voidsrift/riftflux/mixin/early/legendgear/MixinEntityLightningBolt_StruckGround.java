package com.voidsrift.riftflux.mixin.early.legendgear;

import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.util.MathHelper;
import net.nmccoy.legendgear.PlayerEventHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityLightningBolt.class)
public abstract class MixinEntityLightningBolt_StruckGround {
    @Inject(method = "onUpdate", at = @At("HEAD"))
    private void riftflux$convertStruckGround(CallbackInfo ci) {
        EntityLightningBolt lightning = (EntityLightningBolt) (Object) this;
        if (lightning.worldObj == null || lightning.worldObj.isRemote) {
            return;
        }
        PlayerEventHandler.handleLightningStrike(
                lightning.worldObj,
                MathHelper.floor_double(lightning.posX),
                MathHelper.floor_double(lightning.posY),
                MathHelper.floor_double(lightning.posZ)
        );
    }
}
