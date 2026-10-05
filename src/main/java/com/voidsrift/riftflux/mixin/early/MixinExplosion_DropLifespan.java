package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.tweaks.SurvivalTweaks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.world.Explosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Marks block drops created while an explosion breaks blocks, so they get the TNT, creeper, or other explosion
 * lifespan. The source is decided once per explosion from its exploder, so drops cost nothing extra.
 */
@Mixin(Explosion.class)
public abstract class MixinExplosion_DropLifespan {
    @Inject(method = "doExplosionB", at = @At("HEAD"))
    private void riftflux$beginDrops(boolean spawnParticles, CallbackInfo ci) {
        Entity exploder = ((Explosion) (Object) this).exploder;
        SurvivalTweaks.setExplosionLifespan(exploder instanceof EntityTNTPrimed ? ModConfig.itemLifespanTnt
                : exploder instanceof EntityCreeper ? ModConfig.itemLifespanCreeper
                : ModConfig.itemLifespanExplosion);
    }

    @Inject(method = "doExplosionB", at = @At("RETURN"))
    private void riftflux$endDrops(boolean spawnParticles, CallbackInfo ci) {
        SurvivalTweaks.setExplosionLifespan(0);
    }
}
