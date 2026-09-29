package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.entity.IDismountingState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NetHandlerPlayServer.class)
public abstract class MixinNetHandlerPlayServer_TeleportMount {

    @Shadow
    public EntityPlayerMP playerEntity;

    @Inject(method = "setPlayerLocation", at = @At("HEAD"))
    private void riftflux$teleportMountWithPlayer(
            double x,
            double y,
            double z,
            float yaw,
            float pitch,
            CallbackInfo ci
    ) {
        // Vanilla also calls setPlayerLocation while dismountEntity lifts the player clear of the mount (the
        // player still rides at that point); following that move pushed the mount up on every dismount.
        if (!ModConfig.keepMountWhenTeleporting || this.playerEntity == null
                || ((IDismountingState) this.playerEntity).riftflux$isDismounting()) {
            return;
        }

        Entity mount = this.playerEntity.ridingEntity;
        if (mount == null
                || mount.isDead
                || mount.worldObj == null
                || mount.worldObj != this.playerEntity.worldObj
                || mount.riddenByEntity != this.playerEntity) {
            return;
        }

        // Move the mount by the player's displacement so the seat keeps its offset. Rebuilding the mount height from
        // getMountedYOffset() assumed the vanilla updateRiderPosition and sank mounts with custom seats into the
        // ground; vanilla also calls setPlayerLocation with the player's own position right after mounting, which
        // is a zero displacement here.
        mount.setPosition(
                mount.posX + (x - this.playerEntity.posX),
                mount.posY + (y - this.playerEntity.posY),
                mount.posZ + (z - this.playerEntity.posZ));
        mount.fallDistance = 0.0F;
    }
}
