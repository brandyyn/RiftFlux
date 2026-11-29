package com.voidsrift.riftflux.mixin.early.minecart.client;

import com.voidsrift.riftflux.mixinhooks.IRollingCartSound;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.client.audio.MovingSoundMinecart;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The rolling sound starts at the cart's speed volume instead of full volume, and stops after the cart has stood
 * still for two seconds so parked carts free their sound channel. It starts again when the cart moves.
 */
@Mixin(MovingSoundMinecart.class)
public abstract class MixinMovingSoundMinecart_Quiet extends MovingSound {
    @Unique
    private static final int RIFTFLUX$IDLE_TICKS_BEFORE_STOP = 40;

    @Shadow
    @Final
    private EntityMinecart field_147670_k;

    @Unique
    private int riftflux$idleTicks;

    protected MixinMovingSoundMinecart_Quiet(ResourceLocation location) {
        super(location);
    }

    /**
     * Vanilla starts at full volume until the first update. Start at the volume update() would give instead; it
     * must stay above zero, because the sound manager skips sounds that start silent.
     */
    @Inject(method = "<init>", at = @At("RETURN"))
    private void riftflux$startAtSpeedVolume(EntityMinecart cart, CallbackInfo ci) {
        float speed = MathHelper.sqrt_double(cart.motionX * cart.motionX + cart.motionZ * cart.motionZ);
        volume = Math.max(0.001F, MathHelper.clamp_float(speed, 0.0F, 0.5F) * 0.7F);
    }

    @Inject(method = "update", at = @At("RETURN"))
    private void riftflux$stopWhenParked(CallbackInfo ci) {
        if (donePlaying) {
            ((IRollingCartSound) field_147670_k).riftflux$setRollingSoundPlaying(false);
            return;
        }
        if (volume > 0.0F) {
            riftflux$idleTicks = 0;
        } else if (++riftflux$idleTicks >= RIFTFLUX$IDLE_TICKS_BEFORE_STOP) {
            donePlaying = true;
            ((IRollingCartSound) field_147670_k).riftflux$setRollingSoundPlaying(false);
        }
    }
}
