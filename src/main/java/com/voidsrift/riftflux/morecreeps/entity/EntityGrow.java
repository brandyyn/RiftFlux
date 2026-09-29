package com.voidsrift.riftflux.morecreeps.entity;

import com.voidsrift.riftflux.morecreeps.network.CreepsNetwork;
import com.voidsrift.riftflux.morecreeps.network.MessageFallingStarGrowth;
import cpw.mods.fml.common.network.NetworkRegistry;
import com.voidsrift.riftflux.vortex.entity.EntityStarSparkle;
import net.nmccoy.legendgear.entity.EntityFallingStar;
import com.voidsrift.riftflux.morecreeps.util.CreepsEntityScale;
import com.voidsrift.riftflux.morecreeps.item.CreepsParticleParts;
import com.voidsrift.riftflux.morecreeps.item.ItemsConfig;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import com.voidsrift.riftflux.morecreeps.util.CreepsEffects;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/**
 * Grow ray bolt, 1.2.5 {@code CREEPSEntityGrow}: flies like an {@link EntityRay} (acceleration 1.6, 75 ticks) and
 * enlarges the resizable creature it hits. Bolts fired by a creature (Growbot Gregg) grow their target 0.45 more,
 * allow one extra unit of size and heal it by 10; a player they hit takes 3 damage and is knocked upwards.
 * Blocks are not affected.
 */
public class EntityGrow extends EntityRay {
    private static final float CREATURE_GROW_BONUS = 0.45F;
    private static final float CREATURE_GROW_MAX_BONUS = 1.0F;
    private static final float CREATURE_HEAL = 10.0F;

    private int vibrate = 1;

    public EntityGrow(World world) {
        super(world);
    }

    public EntityGrow(World world, EntityLivingBase entity) {
        super(world, entity);
    }

    public EntityGrow(World world, EntityLivingBase entity, double dx, double dy, double dz) {
        super(world, entity, dx, dy, dz);
    }

    @Override
    protected double accelerationFactor() {
        return 1.6D;
    }

    @Override
    protected double baseDamage(Entity shooter) {
        return 0.0D;
    }

    /** The creature that fired this bolt, like {@code EntityShrink.getThrower()}; null when unknown. */
    public EntityLivingBase getThrower() {
        return shootingEntity instanceof EntityLivingBase ? (EntityLivingBase) shootingEntity : null;
    }

    /** 1.2.5 {@code playerfire}: false for creature-fired bolts, which carry the Growbot bonus. */
    public boolean isPlayerFired() {
        return shootingEntity instanceof EntityPlayer;
    }

    @Override
    protected void onHit(MovingObjectPosition hit) {
        Entity entity = CreepsEntityScale.resolveTarget(hit.entityHit);
        if (entity instanceof EntityPlayer) {
            if (!isPlayerFired()) {
                entity.attackEntityFrom(DamageSource.causeThrownDamage(this, shootingEntity), ItemsConfig.GROW_RAY_PLAYER_DAMAGE);
                entity.motionY += 0.182D;
                entity.velocityChanged = true;
            }
        } else if (entity instanceof EntityCreepBase && entity instanceof IEntityCanChangeSize) {
            applyRay((EntityCreepBase) entity);
        } else if (CreepsEntityScale.canScale(entity)) {
            CreepsEntityScale.grow(entity);
        } else if (entity instanceof EntityFallingStar && !(entity instanceof EntityStarSparkle)
                && ItemsConfig.GROW_RAY_GROWS_FALLING_STARS) {
            EntityFallingStar star = (EntityFallingStar) entity;
            if ((!star.isRiftFluxStarmetal() || ItemsConfig.FALLING_STAR_GROWTH_STARMETAL)
                    && star.riftFluxGrow(ItemsConfig.FALLING_STAR_GROW_STEP, ItemsConfig.FALLING_STAR_MAX_GROWTH)) {
                CreepsNetwork.CHANNEL.sendToAllAround(new MessageFallingStarGrowth(star),
                        new NetworkRegistry.TargetPoint(star.dimension, star.posX, star.posY, star.posZ, 160.0D));
            }
        }

        playSound(CreepsSounds.raygunSound, 0.2F, 1.0F / (rand.nextFloat() * 0.1F + 0.95F));
        setDead();
    }

    /** 1.2.5 grow bolts left no smoke burst. */
    @Override
    protected void blast() {
    }

    @Override
    protected void spawnTrail() {
        CreepsEffects.spawn(worldObj, CreepsEffects.Effect.SMOKE, posX, posY, posZ, 0.0D, 0.0D, 0.0D,
                CreepsParticleParts.SHRINK, 0.25F, 8, 0.0F, 0.02F);
        if (isPlayerFired() && ItemsConfig.SHRINK_RAY_SCREEN_SHAKE) {
            vibrate = EntityShrink.shakeShooter(shootingEntity, vibrate, rand);
        }
    }

    /** Enlarges {@code entityCreep} up to its maximum size. Server side. */
    public void applyRay(EntityCreepBase entityCreep) {
        if (!(entityCreep instanceof IEntityCanChangeSize)) {
            return;
        }
        IEntityCanChangeSize entitySizable = (IEntityCanChangeSize) entityCreep;
        boolean creatureFired = !isPlayerFired();
        float maxGrowth = entitySizable.maxGrowth() + (creatureFired ? CREATURE_GROW_MAX_BONUS : 0.0F);

        float currentSize = entityCreep.getModelSize();
        if (currentSize < maxGrowth) {
            float grow = entitySizable.getRayAmount() + (creatureFired ? CREATURE_GROW_BONUS : 0.0F);
            entityCreep.growModelSize(grow, maxGrowth);

            // Apply the relative model-size change to the hitbox as well.
            float growthDifference = 100 - (currentSize * 100.0F / entityCreep.getModelSize());
            entityCreep.growHitboxSize(entityCreep.currentSize / 100.0F * growthDifference);

            if (creatureFired) {
                entityCreep.heal(CREATURE_HEAL);
            }
            entitySizable.onGrow(this);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getBrightnessForRender(float partialTicks) {
        return 11728880;
    }

    @Override
    public float getBrightness(float partialTicks) {
        return 0.75F;
    }
}
