package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.entity.MobSeatDismount;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Dismount before target-specific damage code can reject or cancel player attack. */
@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer_AttackDismount {
    @Inject(method = "attackTargetEntityWithCurrentItem(Lnet/minecraft/entity/Entity;)V", at = @At("HEAD"))
    private void riftflux$dismountAttackedMob(Entity target, CallbackInfo ci) {
        if (target instanceof EntityLivingBase) {
            MobSeatDismount.dismountWhenAttackedByPlayer(
                    (EntityLivingBase) target,
                    (EntityPlayer) (Object) this
            );
        }
    }
}
