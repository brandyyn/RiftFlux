package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.optimization.LowTpsCompensator;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer_LowTpsTimers {
    @Shadow private int sleepTimer;
    @Shadow private int itemInUseCount;

    @Inject(method = "onUpdate()V", at = @At("HEAD"))
    private void riftflux$compensatePlayerTimers(CallbackInfo ci) {
        EntityPlayer player = (EntityPlayer) (Object) this;
        if (player.worldObj.isRemote) return;
        int extra = LowTpsCompensator.extraTicks();
        if (extra <= 0) return;

        if (ModConfig.lowTpsItemUseTimers && player.isUsingItem() && itemInUseCount > 1) {
            itemInUseCount -= Math.min(extra, itemInUseCount - 1);
        }
        if (ModConfig.lowTpsSleepTimers && player.isPlayerSleeping()) {
            sleepTimer = Math.min(100, sleepTimer + extra);
        }
    }
}
