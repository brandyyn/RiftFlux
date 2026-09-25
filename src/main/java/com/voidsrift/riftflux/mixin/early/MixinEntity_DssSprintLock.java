package com.voidsrift.riftflux.mixin.early;

import de.rinonline.korinrpg.Helper.NBT.RINPlayer2;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Prevents sprint state from being re-enabled during DSS overcharge recovery. */
@Mixin(Entity.class)
public abstract class MixinEntity_DssSprintLock {
    @Inject(method = "setSprinting", at = @At("HEAD"), cancellable = true)
    private void riftflux$blockSprintDuringDssRecovery(boolean sprinting, CallbackInfo ci) {
        if (!sprinting) {
            return;
        }
        Entity self = (Entity)(Object)this;
        if (!(self instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer)self;
        if (player.capabilities.isCreativeMode) {
            return;
        }
        RINPlayer2 props = RINPlayer2.get(player);
        if (props != null && (props.isOvercharged() || props.getRetime() > 0.0D)) {
            ci.cancel();
        }
    }
}
