package com.voidsrift.riftflux.mixin.late.alfheim;

import java.lang.ref.WeakReference;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Caches negative (no toolbelt equipped) lookups in Alfheim's ToolbeltEventHandler.onRenderWorldLast
 * per player tick (20 Hz), eliminating per-frame PlayerHandler.getPlayerBaubles HashMap.computeIfAbsent
 * traffic at high framerates while still rendering the toolbelt wheel at full FPS whenever equipped.
 */
@Pseudo
@Mixin(targets = "alfheim.common.item.equipment.bauble.ToolbeltEventHandler", remap = false)
public abstract class MixinAlfheimToolbeltEventHandler_TickCache {
    @Unique
    private WeakReference<EntityPlayer> riftflux$noBeltPlayer;

    @Unique
    private int riftflux$noBeltTick = Integer.MIN_VALUE;

    @Unique
    private boolean riftflux$sawNullReturn;

    @Inject(method = "onRenderWorldLast", at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$skipWhenNoBeltThisTick(RenderWorldLastEvent event, CallbackInfo ci) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc == null ? null : mc.thePlayer;
        if (player == null) {
            ci.cancel();
            return;
        }
        WeakReference<EntityPlayer> ref = this.riftflux$noBeltPlayer;
        if (ref != null && ref.get() == player && player.ticksExisted == this.riftflux$noBeltTick) {
            ci.cancel();
            return;
        }
        this.riftflux$sawNullReturn = false;
    }

    @Inject(
            method = "onRenderWorldLast",
            at = @At(
                    value = "INVOKE",
                    target = "Lalfheim/common/item/equipment/bauble/ItemToolBelt$Companion;isEquipped(Lnet/minecraft/item/ItemStack;)Z"
            ),
            require = 0
    )
    private void riftflux$markBeltPresent(RenderWorldLastEvent event, CallbackInfo ci) {
        this.riftflux$sawNullReturn = true;
    }

    @Inject(method = "onRenderWorldLast", at = @At("RETURN"), require = 1)
    private void riftflux$recordNoBeltThisTick(RenderWorldLastEvent event, CallbackInfo ci) {
        if (!this.riftflux$sawNullReturn) {
            Minecraft mc = Minecraft.getMinecraft();
            EntityPlayer player = mc == null ? null : mc.thePlayer;
            if (player != null) {
                WeakReference<EntityPlayer> ref = this.riftflux$noBeltPlayer;
                if (ref == null || ref.get() != player) {
                    this.riftflux$noBeltPlayer = new WeakReference<EntityPlayer>(player);
                }
                this.riftflux$noBeltTick = player.ticksExisted;
            }
        }
    }
}
