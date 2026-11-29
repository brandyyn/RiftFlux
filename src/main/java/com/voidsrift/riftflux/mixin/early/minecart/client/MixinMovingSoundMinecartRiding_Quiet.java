package com.voidsrift.riftflux.mixin.early.minecart.client;

import net.minecraft.client.audio.MovingSound;
import net.minecraft.client.audio.MovingSoundMinecartRiding;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The in-cart rolling sound starts when a player gets into a cart, at full volume until its first update: the brief
 * rumble heard when boarding a stopped cart. Start it at the volume its update would give instead (above zero, or the
 * sound manager skips it).
 */
@Mixin(MovingSoundMinecartRiding.class)
public abstract class MixinMovingSoundMinecartRiding_Quiet extends MovingSound {
    protected MixinMovingSoundMinecartRiding_Quiet(ResourceLocation location) {
        super(location);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void riftflux$startAtSpeedVolume(EntityPlayer player, EntityMinecart cart, CallbackInfo ci) {
        float speed = MathHelper.sqrt_double(cart.motionX * cart.motionX + cart.motionZ * cart.motionZ);
        volume = Math.max(0.001F, MathHelper.clamp_float(speed, 0.0F, 1.0F) * 0.75F);
    }
}
