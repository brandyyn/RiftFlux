package com.voidsrift.riftflux.mixin.late.hats;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/**
 * Caches Hats' "renderHats" session config integer per world tick inside
 * EntityHat.getBrightnessForRender instead of hashing into iChunUtil's Config map for every
 * rendered hat on every frame.
 */
@Pseudo
@Mixin(targets = "hats.common.entity.EntityHat", remap = false)
public abstract class MixinEntityHat_CacheBrightnessConfig {
    @Unique
    private static long riftflux$lastTick = Long.MIN_VALUE;

    @Unique
    private static Object riftflux$lastConfig;

    @Unique
    private static int riftflux$cachedRenderHats;

    @WrapOperation(
            method = "func_70070_b(F)I",
            at = @At(
                    value = "INVOKE",
                    target = "Lichun/common/core/config/Config;getSessionInt(Ljava/lang/String;)I"
            ),
            require = 1
    )
    private int riftflux$cacheRenderHatsInt(
            @Coerce Object config,
            String key,
            Operation<Integer> original
    ) {
        if ("renderHats".equals(key)) {
            World world = ((Entity) (Object) this).worldObj;
            if (world != null) {
                long tick = world.getTotalWorldTime();
                if (config == riftflux$lastConfig && tick == riftflux$lastTick) {
                    return riftflux$cachedRenderHats;
                }
                int value = original.call(config, key);
                riftflux$lastConfig = config;
                riftflux$lastTick = tick;
                riftflux$cachedRenderHats = value;
                return value;
            }
        }
        return original.call(config, key);
    }
}
