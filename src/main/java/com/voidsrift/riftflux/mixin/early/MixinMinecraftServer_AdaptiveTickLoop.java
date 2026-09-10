package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.optimization.AdaptiveServerTickLoop;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(MinecraftServer.class)
public abstract class MixinMinecraftServer_AdaptiveTickLoop {
    @ModifyConstant(
            method = "run",
            constant = @Constant(longValue = 2000L, ordinal = 1),
            require = 0
    )
    private long riftflux$limitCatchUpBudget(long vanillaBudget) {
        return AdaptiveServerTickLoop.limitCatchUpBudget(vanillaBudget);
    }
}
