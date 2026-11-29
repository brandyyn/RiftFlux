package com.voidsrift.riftflux.mixin.early.minecart;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.util.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The server halves a player's reach (six blocks to three) towards an entity it thinks they cannot see, and its line
 * of sight counts tall grass and flowers as blocking. For carts, which usually sit in such grass beside the track,
 * sight ignores blocks without a collision box. Other entities keep vanilla's check.
 */
@Mixin(NetHandlerPlayServer.class)
public abstract class MixinNetHandlerPlayServer_CartReach {
    @Redirect(method = "processUseEntity", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/player/EntityPlayerMP;canEntityBeSeen(Lnet/minecraft/entity/Entity;)Z"))
    private boolean riftflux$seeCartsThroughGrass(EntityPlayerMP player, Entity entity) {
        if (!(entity instanceof EntityMinecart)) {
            return player.canEntityBeSeen(entity);
        }
        Vec3 eyes = Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ);
        Vec3 target = Vec3.createVectorHelper(entity.posX, entity.posY + entity.getEyeHeight(), entity.posZ);
        return player.worldObj.func_147447_a(eyes, target, false, true, false) == null;
    }
}
