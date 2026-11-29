package com.voidsrift.riftflux.mixin.early;

import com.mojang.authlib.GameProfile;
import com.voidsrift.riftflux.minecart.MinecartConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A player sitting on something (a seat, a mount, a cart, a boat: anything a player mounts) cannot switch straight to
 * something else until SeatChangeCooldown has passed since they sat down. A player who is not sitting can always sit.
 * Every player mount on the server goes through here, and only mounting does: nothing ticks, the cooldown is a
 * deadline, and the mixin is not loaded when the cooldown is 0.
 */
@Mixin(EntityPlayerMP.class)
public abstract class MixinEntityPlayerMP_SeatCooldown extends EntityPlayer {
    /** World time from which the player may switch to another seat. */
    @Unique
    private long riftflux$seatChangeReadyAt;

    protected MixinEntityPlayerMP_SeatCooldown(World world, GameProfile profile) {
        super(world, profile);
    }

    @Inject(method = "mountEntity", at = @At("HEAD"), cancellable = true)
    private void riftflux$seatCooldown(Entity target, CallbackInfo ci) {
        // Getting off, or staying on: nothing to do.
        if (target == null || target == ridingEntity) {
            return;
        }
        long now = worldObj.getTotalWorldTime();
        if (ridingEntity != null && now < riftflux$seatChangeReadyAt) {
            // Still sitting, and sat down too recently to switch.
            ci.cancel();
            return;
        }
        // Mounting a non-null entity that is not the current one always succeeds from here.
        riftflux$seatChangeReadyAt = now + MinecartConfig.seatChangeCooldownTicks;
    }
}
