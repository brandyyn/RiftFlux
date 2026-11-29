package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import gravestone.core.GravePlayerIndex;
import net.minecraft.tileentity.MobSpawnerBaseLogic;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobSpawnerBaseLogic.class)
public abstract class MixinMobSpawnerBaseLogic_CurseSpeed {
    @Shadow public int spawnDelay;
    @Unique private double riftflux$curseProgress;

    // The second write is the server's active countdown, not the client preview/reset path.
    @Inject(method = "updateSpawner", at = @At(value = "FIELD",
            target = "Lnet/minecraft/tileentity/MobSpawnerBaseLogic;spawnDelay:I",
            opcode = Opcodes.PUTFIELD, ordinal = 1, shift = At.Shift.AFTER))
    private void riftflux$accelerateCountdown(CallbackInfo ci) {
        float speed = ModConfig.curseSpawnerSpeedMultiplier;
        if (speed <= 1.0F || this.spawnDelay <= 0) return;
        MobSpawnerBaseLogic spawner = (MobSpawnerBaseLogic) (Object) this;
        if (!GravePlayerIndex.anyCursedInRange(spawner.getSpawnerWorld(),
                spawner.getSpawnerX() + 0.5, spawner.getSpawnerY() + 0.5, spawner.getSpawnerZ() + 0.5, 16)) {
            this.riftflux$curseProgress = 0.0;
            return;
        }
        this.riftflux$curseProgress += speed - 1.0;
        int extraTicks = (int) this.riftflux$curseProgress;
        this.riftflux$curseProgress -= extraTicks;
        this.spawnDelay = Math.max(0, this.spawnDelay - extraTicks);
    }
}
