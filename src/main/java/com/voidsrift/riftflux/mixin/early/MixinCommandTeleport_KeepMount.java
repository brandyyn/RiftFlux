package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.command.server.CommandTeleport;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(CommandTeleport.class)
public abstract class MixinCommandTeleport_KeepMount {

    @Redirect(
            method = "processCommand",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/EntityPlayerMP;mountEntity(Lnet/minecraft/entity/Entity;)V"
            )
    )
    private void riftflux$keepPlayerMounted(EntityPlayerMP player, Entity mount) {
        if (!ModConfig.keepMountWhenTeleporting) {
            player.mountEntity(mount);
        }
    }
}
