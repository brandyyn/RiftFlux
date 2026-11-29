package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityLargeFireball;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Makes ghast-style fireballs (ghast shots and thrown fire charges) break tougher blocks such as stone without
 * enlarging the explosion. Vanilla passes a null exploder, so the fireball names itself as the exploder and scales the
 * block resistance its explosion rays see. Explosion power, and therefore radius and entity damage, stays vanilla.
 * Only registered when GhastFireballBlockResistanceMultiplier is below 1.
 */
@Mixin(EntityLargeFireball.class)
public abstract class MixinEntityLargeFireball_Strength extends EntityFireball {
    private MixinEntityLargeFireball_Strength(World world) {
        super(world);
    }

    @Redirect(
            method = "onImpact",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;newExplosion(Lnet/minecraft/entity/Entity;DDDFZZ)Lnet/minecraft/world/Explosion;"))
    private Explosion riftflux$explodeAsSelf(World world, Entity exploder, double x, double y, double z, float power,
            boolean flaming, boolean smoking) {
        return world.newExplosion(this, x, y, z, power, flaming, smoking);
    }

    @Override
    public float func_145772_a(Explosion explosion, World world, int x, int y, int z, Block block) {
        return super.func_145772_a(explosion, world, x, y, z, block) * ModConfig.ghastFireballBlockResistanceMultiplier;
    }
}
