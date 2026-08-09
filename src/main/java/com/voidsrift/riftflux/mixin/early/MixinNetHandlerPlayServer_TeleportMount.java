package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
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
        if (!ModConfig.keepMountWhenTeleporting || this.playerEntity == null) {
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

        double mountY = y - mount.getMountedYOffset() - this.playerEntity.getYOffset();
        mount.setPosition(x, mountY, z);
        mount.fallDistance = 0.0F;
    }
}
