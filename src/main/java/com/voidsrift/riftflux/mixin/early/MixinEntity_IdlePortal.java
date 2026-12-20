package com.voidsrift.riftflux.mixin.early;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(Entity.class)
public abstract class MixinEntity_IdlePortal {
    @Shadow protected boolean inPortal;
    @Shadow protected int portalCounter;
    @Shadow public int timeUntilPortal;

    // Only the branch immediately before the "portal" profiler section. Preserve active modded
    // transfers, counter decay, cooldowns and all later side checks in onEntityUpdate.
    @ModifyExpressionValue(method = "onEntityUpdate()V",
            slice = @Slice(from = @At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;prevRotationYaw:F"),
                    to = @At(value = "CONSTANT", args = "stringValue=portal")),
            at = @At(value = "FIELD", target = "Lnet/minecraft/world/World;isRemote:Z"), require = 1, allow = 1)
    private boolean riftflux$skipIdlePortal(boolean remote) {
        return remote || (!inPortal && portalCounter == 0 && timeUntilPortal == 0);
    }
}
