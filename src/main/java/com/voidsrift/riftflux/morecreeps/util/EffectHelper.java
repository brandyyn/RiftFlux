package com.voidsrift.riftflux.morecreeps.util;

import com.voidsrift.riftflux.morecreeps.entity.EntityTrophy;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import java.util.Random;

/**
 * Particle and effect helpers ported from the 1.12.2 revival. Particle calls only render when made on the
 * client world; server-side calls are no-ops in both 1.7.10 and 1.12.2.
 */
public final class EffectHelper {
    private EffectHelper() {
    }

    public static void spawnTrophy(World world, Entity entity) {
        double dx = -MathHelper.sin((entity.rotationYaw * (float) Math.PI) / 180.0F);
        double dz = MathHelper.cos((entity.rotationYaw * (float) Math.PI) / 180.0F);

        EntityTrophy trophy = new EntityTrophy(world);
        trophy.setLocationAndAngles(entity.posX + dx * 3.0D, entity.posY - 2.0D, entity.posZ + dz * 3.0D, entity.rotationYaw, 0.0F);
        world.spawnEntityInWorld(trophy);
    }

    public static void explode(World world, Entity entity) {
        world.createExplosion(null, entity.posX, entity.posY, entity.posZ, 2.0F, true);
    }

    public static void smoke(World world, Entity entity, Random rand, boolean plain) {
        if (!plain) {
            for (int i = 0; i < 7; i++) {
                world.spawnParticle("heart",
                        (entity.posX + rand.nextFloat() * entity.width * 2.0F) - entity.width,
                        entity.posY + 0.5D + rand.nextFloat() * entity.height,
                        (entity.posZ + rand.nextFloat() * entity.width * 2.0F) - entity.width,
                        rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D);
            }
        }

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 10; j++) {
                world.spawnParticle("explode",
                        (entity.posX + rand.nextFloat() * entity.width * 2.0F) - entity.width,
                        entity.posY + rand.nextFloat() * entity.height + i,
                        (entity.posZ + rand.nextFloat() * entity.width * 2.0F) - entity.width,
                        rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D);
            }
        }
    }

    public static void smoke(World world, Entity entity, Random rand) {
        smoke(world, entity, rand, false);
    }

    public static void smokePlain(World world, Entity entity, Random rand) {
        smoke(world, entity, rand, true);
    }

    public static void smoke2(World world, Entity entity, Random rand) {
        double dx = -MathHelper.sin((entity.rotationYaw * (float) Math.PI) / 180.0F);
        double dz = MathHelper.cos((entity.rotationYaw * (float) Math.PI) / 180.0F);

        world.spawnParticle("explode",
                ((entity.posX + rand.nextGaussian() * 0.25D) - rand.nextGaussian() * 0.25D) + dx,
                // Feet height: a 1.7.10 client player's posY is at eye level, unlike 1.12.2.
                ((entity.boundingBox.minY - 0.5D) + rand.nextGaussian() * 0.5D) - rand.nextGaussian() * 0.5D,
                ((entity.posZ + rand.nextGaussian() * 0.25D) - rand.nextGaussian() * 0.25D) + dz,
                rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D);
    }

    public static void smokeRay(World world, Entity entity, Random rand) {
        world.spawnParticle("smoke", entity.posX, entity.posY, entity.posZ,
                rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D);
    }

    /** Heal hearts shown when a tamed creep's healing skill ticks. Client world only. */
    public static void spawnHeartParticles(Entity entity, int count) {
        Random rand = entity.worldObj.rand;
        for (int i = 0; i < count; i++) {
            entity.worldObj.spawnParticle("heart",
                    (entity.posX + rand.nextFloat() * entity.width * 2.0F) - entity.width,
                    entity.posY + 0.5D + rand.nextFloat() * entity.height,
                    (entity.posZ + rand.nextFloat() * entity.width * 2.0F) - entity.width,
                    rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D, rand.nextGaussian() * 0.02D);
        }
    }
}
