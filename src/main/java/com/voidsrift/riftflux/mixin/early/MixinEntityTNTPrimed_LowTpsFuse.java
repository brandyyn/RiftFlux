package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.optimization.LowTpsCompensator;
import net.minecraft.entity.item.EntityTNTPrimed;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityTNTPrimed.class)
public abstract class MixinEntityTNTPrimed_LowTpsFuse {
    @Inject(method = "onUpdate()V", at = @At("HEAD"))
    private void riftflux$compensateFuse(CallbackInfo ci) {
        EntityTNTPrimed tnt = (EntityTNTPrimed) (Object) this;
        if (!ModConfig.lowTpsTntFuseTimers || tnt.worldObj.isRemote || tnt.fuse <= 0) return;
        tnt.fuse = Math.max(0, tnt.fuse - LowTpsCompensator.extraTicks());
    }
}
