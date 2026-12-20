package com.voidsrift.riftflux.mixin.late.alfheim;

import com.voidsrift.riftflux.mixin.accessor.EntityCustomDataAccessor;
import java.lang.ref.WeakReference;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Eliminates Alfheim ItemOrgans$Companion's ~35x/frame NBT lookups on RenderGameOverlayEvent,
 * RenderHandEvent, and RenderWorldLastEvent by filtering ElementType first, checking
 * getItemInUse() == null for TEXT minigame rendering, and caching the local player's nerves status
 * per tick via EntityCustomDataAccessor (invalidated immediately on setNerves).
 */
@Pseudo
@Mixin(targets = "alfheim.common.item.ItemOrgans$Companion", remap = false)
public abstract class MixinAlfheimItemOrgans_FastRender {
    @Unique
    private static final String RIFTFLUX$TAG_NERVES = "alfheim.organs.nerves";

    @Unique
    private WeakReference<EntityPlayer> riftflux$cachedPlayer = new WeakReference<EntityPlayer>(null);

    @Unique
    private int riftflux$cachedTick = Integer.MIN_VALUE;

    @Unique
    private boolean riftflux$hasNerves = true;

    @Inject(method = "setNerves(Lnet/minecraft/entity/player/EntityPlayer;I)V", at = @At("HEAD"), require = 0)
    private void riftflux$invalidateOnSetNerves(EntityPlayer player, int value, CallbackInfo ci) {
        this.riftflux$cachedTick = Integer.MIN_VALUE;
    }

    @Inject(method = "removeHealthHunger(Lnet/minecraftforge/client/event/RenderGameOverlayEvent;)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void riftflux$fastRemoveHealthHunger(RenderGameOverlayEvent event, CallbackInfo ci) {
        if (event == null) {
            return;
        }
        RenderGameOverlayEvent.ElementType type = event.type;
        if (type == RenderGameOverlayEvent.ElementType.TEXT) {
            EntityPlayer player = Minecraft.getMinecraft().thePlayer;
            if (player == null || player.getItemInUse() == null) {
                ci.cancel();
            }
            return;
        }
        if (type != RenderGameOverlayEvent.ElementType.HEALTH
                && type != RenderGameOverlayEvent.ElementType.FOOD) {
            ci.cancel();
            return;
        }
        if (this.riftflux$localPlayerHasNerves()) {
            ci.cancel();
        }
    }

    @Inject(method = "removeHand(Lnet/minecraftforge/client/event/RenderHandEvent;)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void riftflux$fastRemoveHand(RenderHandEvent event, CallbackInfo ci) {
        if (this.riftflux$localPlayerHasNerves()) {
            ci.cancel();
        }
    }

    @Inject(method = "removeVision(Lnet/minecraftforge/client/event/RenderWorldLastEvent;)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void riftflux$fastRemoveVision(RenderWorldLastEvent event, CallbackInfo ci) {
        if (this.riftflux$localPlayerHasNerves()) {
            ci.cancel();
        }
    }

    @Unique
    private boolean riftflux$localPlayerHasNerves() {
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null) {
            return true;
        }
        int tick = player.ticksExisted;
        if (this.riftflux$cachedPlayer.get() == player && tick == this.riftflux$cachedTick) {
            return this.riftflux$hasNerves;
        }
        NBTTagCompound data = ((EntityCustomDataAccessor) player).riftflux$getCustomEntityDataOrNull();
        boolean has = data == null || data.hasNoTags() || !data.hasKey(RIFTFLUX$TAG_NERVES)
                || data.getInteger(RIFTFLUX$TAG_NERVES) != 0;
        if (this.riftflux$cachedPlayer.get() != player) {
            this.riftflux$cachedPlayer = new WeakReference<EntityPlayer>(player);
        }
        this.riftflux$cachedTick = tick;
        this.riftflux$hasNerves = has;
        return has;
    }
}
