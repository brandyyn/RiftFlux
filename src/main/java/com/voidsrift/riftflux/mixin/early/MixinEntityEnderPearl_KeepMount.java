package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityEnderPearl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EntityEnderPearl.class)
public abstract class MixinEntityEnderPearl_KeepMount {

    @Redirect(
            method = "onImpact",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/EntityLivingBase;mountEntity(Lnet/minecraft/entity/Entity;)V"
            )
    )
    private void riftflux$keepThrowerMounted(EntityLivingBase thrower, Entity mount) {
        if (!ModConfig.keepMountWhenTeleporting) {
            thrower.mountEntity(mount);
        }
    }
}
