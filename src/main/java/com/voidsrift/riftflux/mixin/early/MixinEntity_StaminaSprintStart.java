package com.voidsrift.riftflux.mixin.early;

import de.rinonline.korinrpg.Helper.StaminaTracker;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Sprint start is the transition that makes DSS stamina change; it adds the server player to
 * {@link StaminaTracker}'s index instead of the stamina system polling every player. Registered only with DSS.
 */
@Mixin(Entity.class)
public abstract class MixinEntity_StaminaSprintStart {
    @Inject(method = "setSprinting", at = @At("HEAD"))
    private void riftflux$trackSprintStart(boolean sprinting, CallbackInfo ci) {
        if (sprinting && (Object) this instanceof EntityPlayerMP) {
            StaminaTracker.activate((EntityPlayer) (Object) this);
        }
    }
}
