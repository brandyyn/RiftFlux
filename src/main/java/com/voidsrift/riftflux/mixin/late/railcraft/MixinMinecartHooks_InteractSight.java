package com.voidsrift.riftflux.mixin.late.railcraft;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Railcraft refuses to let a player into (or use) a cart it thinks they cannot see. Its check is vanilla's line of
 * sight, which counts tall grass, flowers and other blocks you can walk through as blocking, so in grassland carts
 * often could not be entered at all. This line of sight ignores blocks without a collision box.
 */
@Pseudo
@Mixin(targets = "mods.railcraft.common.carts.MinecartHooks", remap = false)
public abstract class MixinMinecartHooks_InteractSight {
    @Redirect(method = "onMinecartInteract", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/player/EntityPlayer;func_70685_l(Lnet/minecraft/entity/Entity;)Z"))
    private boolean riftflux$seesCartThroughGrass(EntityPlayer player, Entity cart) {
        Vec3 eyes = Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ);
        Vec3 target = Vec3.createVectorHelper(cart.posX, cart.posY + cart.getEyeHeight(), cart.posZ);
        return player.worldObj.func_147447_a(eyes, target, false, true, false) == null;
    }
}
