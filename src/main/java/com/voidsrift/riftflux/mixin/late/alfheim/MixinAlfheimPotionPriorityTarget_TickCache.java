package com.voidsrift.riftflux.mixin.late.alfheim;

import java.lang.ref.WeakReference;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Caches negative hasPriorityTarget(player) checks in Alfheim's PotionPriorityTarget.renderTargetMarker
 * per player tick (20 Hz), eliminating per-frame NBTTagCompound.hasKey lookups on RenderWorldLastEvent
 * while rendering target markers at full FPS whenever active.
 */
@Pseudo
@Mixin(targets = "alfheim.common.potion.PotionPriorityTarget", remap = false)
public abstract class MixinAlfheimPotionPriorityTarget_TickCache {
    @Shadow
    public abstract boolean hasPriorityTarget(EntityLivingBase entity);

    @Unique
    private WeakReference<EntityLivingBase> riftflux$noTargetPlayer;

    @Unique
    private int riftflux$noTargetTick = Integer.MIN_VALUE;

    @Inject(method = "renderTargetMarker", at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$skipWhenNoPriorityTargetThisTick(RenderWorldLastEvent event, CallbackInfo ci) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityLivingBase player = mc == null ? null : mc.thePlayer;
        if (player == null) {
            ci.cancel();
            return;
        }
        WeakReference<EntityLivingBase> ref = this.riftflux$noTargetPlayer;
        if (ref != null && ref.get() == player && player.ticksExisted == this.riftflux$noTargetTick) {
            ci.cancel();
            return;
        }
        if (!this.hasPriorityTarget(player)) {
            if (ref == null || ref.get() != player) {
                this.riftflux$noTargetPlayer = new WeakReference<EntityLivingBase>(player);
            }
            this.riftflux$noTargetTick = player.ticksExisted;
            ci.cancel();
        }
    }
}
