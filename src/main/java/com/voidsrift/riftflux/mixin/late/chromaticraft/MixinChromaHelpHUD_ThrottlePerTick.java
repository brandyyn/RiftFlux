package com.voidsrift.riftflux.mixin.late.chromaticraft;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/**
 * ChromatiCraft's ChromaHelpHUD.renderHUD checks player.ticksExisted % 8 == 0 on every render
 * frame, causing dozens of redundant raytraces during the same 50ms game tick at high FPS.
 * Run getData at most once per player tick while keeping the exact 8-tick cadence.
 */
@Pseudo
@Mixin(targets = "Reika.ChromatiCraft.Auxiliary.Render.ChromaHelpHUD", remap = false)
public abstract class MixinChromaHelpHUD_ThrottlePerTick {
    @Unique
    private int riftflux$lastDataEntityId = Integer.MIN_VALUE;

    @Unique
    private int riftflux$lastDataTick = Integer.MIN_VALUE;

    @WrapOperation(
            method = "renderHUD(Lnet/minecraftforge/client/event/RenderGameOverlayEvent;)V",
            at = @At(
                    value = "INVOKE",
                    target = "LReika/ChromatiCraft/Auxiliary/Render/ChromaHelpHUD;getData(Lnet/minecraft/entity/player/EntityPlayer;)V"
            ),
            require = 1
    )
    private void riftflux$throttleGetDataPerTick(
            @Coerce Object self,
            EntityPlayer player,
            Operation<Void> original
    ) {
        if (player != null) {
            int entityId = player.getEntityId();
            int tick = player.ticksExisted;
            if (entityId == this.riftflux$lastDataEntityId && tick == this.riftflux$lastDataTick) {
                return;
            }
            this.riftflux$lastDataEntityId = entityId;
            this.riftflux$lastDataTick = tick;
        }
        original.call(self, player);
    }
}
