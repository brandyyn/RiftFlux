package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer_ItemPickupRange {
    @Redirect(
            method = "onLivingUpdate()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/AxisAlignedBB;expand(DDD)Lnet/minecraft/util/AxisAlignedBB;"
            )
    )
    private AxisAlignedBB riftflux$useConfiguredItemPickupRange(
            AxisAlignedBB boundingBox, double horizontalX, double vertical, double horizontalZ) {
        return boundingBox.expand(ModConfig.itemPickupRange, vertical, ModConfig.itemPickupRange);
    }
}
