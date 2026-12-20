package com.voidsrift.riftflux.mixin.late.clayium;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Prevents Clayium's per-tick player hook from ray-tracing 9,999 blocks and sending
 * ClaySteelPickaxePacket every tick when the player is not holding a Clayium IAdvancedTool,
 * reuses Minecraft's existing objectMouseOver when targeting a block, and deduplicates
 * unchanged sideHit packets.
 */
@Pseudo
@Mixin(targets = "mods.clayium.core.ClayiumClientProxy", remap = false)
public abstract class MixinClayiumClientProxy_SkipIdleRayTrace {
    @Unique
    private static final Class<?> RIFTFLUX$I_ADVANCED_TOOL = riftflux$resolveAdvancedToolInterface();

    @Unique
    private int riftflux$lastSentSide = Integer.MIN_VALUE;

    @Unique
    private int riftflux$lastSentPlayerId = Integer.MIN_VALUE;

    @Unique
    private int riftflux$pendingSide = Integer.MIN_VALUE;

    @Unique
    private int riftflux$pendingPlayerId = Integer.MIN_VALUE;

    @Unique
    private static Class<?> riftflux$resolveAdvancedToolInterface() {
        try {
            return Class.forName("mods.clayium.item.IAdvancedTool", false,
                    MixinClayiumClientProxy_SkipIdleRayTrace.class.getClassLoader());
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Inject(
            method = "updateHittingSide(Lnet/minecraft/entity/player/EntityPlayer;)V",
            at = @At("HEAD"),
            cancellable = true,
            require = 1
    )
    private void riftflux$skipWhenNoAdvancedTool(EntityPlayer player, CallbackInfo ci) {
        if (player == null || player.worldObj == null || !player.worldObj.isRemote) {
            return;
        }
        Class<?> advTool = RIFTFLUX$I_ADVANCED_TOOL;
        if (advTool == null) {
            return;
        }
        ItemStack held = player.getHeldItem();
        if (held == null || held.getItem() == null || !advTool.isInstance(held.getItem())) {
            this.riftflux$lastSentSide = Integer.MIN_VALUE;
            ci.cancel();
            return;
        }
        this.riftflux$pendingPlayerId = player.getEntityId();
    }

    @Inject(
            method = "sideHit()I",
            at = @At("HEAD"),
            cancellable = true,
            require = 1
    )
    private void riftflux$fastSideHit(CallbackInfoReturnable<Integer> cir) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null) {
            cir.setReturnValue(-1);
            return;
        }
        MovingObjectPosition hit = mc.objectMouseOver;
        int side;
        if (hit != null && hit.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            side = hit.sideHit;
        } else {
            EntityLivingBase view = mc.renderViewEntity;
            if (view == null) {
                side = -1;
            } else {
                MovingObjectPosition traced = view.rayTrace(16.0D, 0.0F);
                side = traced != null ? traced.sideHit : -1;
            }
        }
        this.riftflux$pendingSide = side;
        cir.setReturnValue(side);
    }

    @WrapOperation(
            method = "updateHittingSide(Lnet/minecraft/entity/player/EntityPlayer;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lcpw/mods/fml/common/network/simpleimpl/SimpleNetworkWrapper;sendToServer(Lcpw/mods/fml/common/network/simpleimpl/IMessage;)V"
            ),
            require = 1
    )
    private void riftflux$dedupeSidePacket(
            SimpleNetworkWrapper dispatcher,
            IMessage packet,
            Operation<Void> original
    ) {
        int side = this.riftflux$pendingSide;
        int pid = this.riftflux$pendingPlayerId;
        if (side != Integer.MIN_VALUE && side == this.riftflux$lastSentSide && pid == this.riftflux$lastSentPlayerId) {
            return;
        }
        this.riftflux$lastSentSide = side;
        this.riftflux$lastSentPlayerId = pid;
        original.call(dispatcher, packet);
    }
}
