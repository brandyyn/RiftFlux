package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.optimization.LowTpsCompensator;
import net.minecraft.entity.item.EntityItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityItem.class)
public abstract class MixinEntityItem_LowTpsTimers {
    @Inject(method = "onUpdate()V", at = @At("HEAD"))
    private void riftflux$compensatePickupDelay(CallbackInfo ci) {
        EntityItem item = (EntityItem) (Object) this;
        if (!ModConfig.lowTpsItemPickupTimers || item.worldObj.isRemote || item.delayBeforeCanPickup <= 0) return;
        item.delayBeforeCanPickup = Math.max(0, item.delayBeforeCanPickup - LowTpsCompensator.extraTicks());
    }
}
