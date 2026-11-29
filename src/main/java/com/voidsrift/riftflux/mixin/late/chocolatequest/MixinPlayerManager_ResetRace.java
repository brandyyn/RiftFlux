package com.voidsrift.riftflux.mixin.late.chocolatequest;

import com.chocolate.chocolateQuest.utils.PlayerManager;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Coerce;

/** World-unload resets and integrated-client/server lookups share the same static containers. */
@Mixin(value = PlayerManager.class, remap = false)
public abstract class MixinPlayerManager_ResetRace {
    @Unique private static final Object riftflux$playerInfoLock = new Object();

    @Coerce
    @WrapMethod(method = {"getPlayerInfo", "getClientPlayerInfo"})
    private static Object riftflux$atomicPlayerInfo(EntityPlayer player, Operation<Object> original) {
        // PlayerInfo is package-private. Return coercion preserves that original type in the target.
        // The lookup must not observe a different container after checking/creating its entry.
        synchronized (riftflux$playerInfoLock) {
            return original.call(player);
        }
    }

    @WrapMethod(method = "reset")
    private static void riftflux$atomicReset(Operation<Void> original) {
        synchronized (riftflux$playerInfoLock) {
            original.call();
        }
    }
}
