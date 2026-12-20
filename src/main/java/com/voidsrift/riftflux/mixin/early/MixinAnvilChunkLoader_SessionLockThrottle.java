package com.voidsrift.riftflux.mixin.early;

import com.llamalad7.mixinextras.injector.WrapWithCondition;
import com.voidsrift.riftflux.optimization.SessionLockStatus;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldServerMulti;
import net.minecraft.world.chunk.storage.AnvilChunkLoader;
import net.minecraft.world.chunk.storage.AnvilSaveHandler;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.SaveHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AnvilChunkLoader.class)
public abstract class MixinAnvilChunkLoader_SessionLockThrottle {
    @WrapWithCondition(method = "saveChunk", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/World;checkSessionLock()V"), require = 1)
    private boolean riftflux$needsChunkLockCheck(World world) {
        // Custom worlds may perform additional checks in their override.
        if (world.getClass() != WorldServer.class && world.getClass() != WorldServerMulti.class) return true;
        ISaveHandler handler = world.getSaveHandler();
        // A subclass can call super.checkSessionLock() and still reject the save afterwards.
        if (handler.getClass() != AnvilSaveHandler.class && handler.getClass() != SaveHandler.class) return true;
        return !(handler instanceof SessionLockStatus) || !((SessionLockStatus) handler).riftflux$recentSessionCheck();
    }
}
