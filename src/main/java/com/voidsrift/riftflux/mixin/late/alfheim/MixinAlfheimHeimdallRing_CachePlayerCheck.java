package com.voidsrift.riftflux.mixin.late.alfheim;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Caches Alfheim ItemHeimdallRing.Companion.getHeimdallRing(mc.thePlayer) once per client tick
 * instead of querying PlayerHandler.getPlayerBaubles() and scanning baubles for every living
 * entity in the world on every tick.
 */
@Pseudo
@Mixin(targets = "alfheim.common.item.relic.ItemHeimdallRing", remap = false)
public abstract class MixinAlfheimHeimdallRing_CachePlayerCheck {

    @Unique
    private static final Object RIFTFLUX$COMPANION;

    @Unique
    private static final MethodHandle RIFTFLUX$GET_HEIMDALL_RING;

    @Unique
    private int riftflux$lastPlayerId = Integer.MIN_VALUE;

    @Unique
    private int riftflux$lastDimId = Integer.MIN_VALUE;

    @Unique
    private long riftflux$lastWorldTick = Long.MIN_VALUE;

    @Unique
    private boolean riftflux$playerHasRing;

    static {
        Object comp = null;
        MethodHandle mh = null;
        try {
            Class<?> ringCls = Class.forName("alfheim.common.item.relic.ItemHeimdallRing");
            comp = ringCls.getField("Companion").get(null);
            if (comp != null) {
                mh = MethodHandles.publicLookup()
                        .findVirtual(
                                comp.getClass(),
                                "getHeimdallRing",
                                MethodType.methodType(ItemStack.class, EntityPlayer.class))
                        .asType(MethodType.methodType(ItemStack.class, Object.class, EntityPlayer.class));
            }
        } catch (Throwable ignored) {
            comp = null;
            mh = null;
        }
        RIFTFLUX$COMPANION = comp;
        RIFTFLUX$GET_HEIMDALL_RING = mh;
    }

    @Inject(
            method = "trackEntities(Lnet/minecraftforge/event/entity/living/LivingEvent$LivingUpdateEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private void riftflux$cacheClientHeimdallRingCheck(LivingEvent.LivingUpdateEvent event, CallbackInfo ci) {
        if (event == null) {
            return;
        }
        Entity entity = event.entity;
        if (entity == null || entity.worldObj == null || !entity.worldObj.isRemote) {
            ci.cancel();
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc != null ? mc.thePlayer : null;
        if (player == null || entity == player || player.worldObj == null || player.worldObj.provider == null) {
            ci.cancel();
            return;
        }
        if (RIFTFLUX$COMPANION == null || RIFTFLUX$GET_HEIMDALL_RING == null) {
            return;
        }
        int playerId = player.getEntityId();
        int dimId = player.worldObj.provider.dimensionId;
        long worldTick = player.worldObj.getTotalWorldTime();
        if (playerId == this.riftflux$lastPlayerId
                && dimId == this.riftflux$lastDimId
                && worldTick == this.riftflux$lastWorldTick) {
            if (!this.riftflux$playerHasRing) {
                ci.cancel();
            }
            return;
        }
        try {
            ItemStack ring = (ItemStack) RIFTFLUX$GET_HEIMDALL_RING.invokeExact(RIFTFLUX$COMPANION, player);
            this.riftflux$lastPlayerId = playerId;
            this.riftflux$lastDimId = dimId;
            this.riftflux$lastWorldTick = worldTick;
            this.riftflux$playerHasRing = (ring != null);
            if (ring == null) {
                ci.cancel();
            }
        } catch (Throwable ignored) {
        }
    }
}
