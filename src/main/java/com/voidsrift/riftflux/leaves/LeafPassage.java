package com.voidsrift.riftflux.leaves;

import com.voidsrift.riftflux.mixin.accessor.BlockLeavesBaseAccessor;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockLeavesBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Port of Tree Climbing's leaf passage (TreeHooks.getLeafAABB/getSnowAABB), extended from players to mobs and ridden
 * vehicles, without the sneak-to-fall option. The leaf and snow blocks call these from their own collision methods.
 */
public final class LeafPassage {
    /** Tree Climbing's threshold: entities whose posY is at least this far into the leaf block collide with it. */
    private static final double TOP_MARGIN = 0.99D;
    /** Squared per-tick movement below which an entity in leaves counts as standing still (no rustle). */
    private static final double RUSTLE_MIN_MOVE_SQ = 0.0025D;

    private LeafPassage() {
    }

    /** Tree Climbing getLeafAABB: no collision box for an affected entity below the top of a natural leaf block. */
    /** Leaves made solid with Magic Powder (MagicPowderSolidLeaves); checked last, after the cheaper leaf tests. */
    public static boolean isPowderSolid(IBlockAccess world, int x, int y, int z) {
        return LeafPassageConfig.magicPowderSolidLeaves && SolidLeaves.isSolid(world, x, y, z);
    }

    public static boolean passesLeaf(Block leaf, IBlockAccess world, int x, int y, int z, Entity entity) {
        return entityPasses(entity)
                && passesHeight(entity, y)
                && leaf.isLeaves(world, x, y, z)
                && isNaturalLeaf(leaf, world, x, y, z)
                && !isPowderSolid(world, x, y, z);
    }

    /**
     * Height rule: entities pass leaves they are inside, not ones they stand on. Players may opt into the sneak rules:
     * SneakOnlyPassage requires sneaking to pass at all, and SneakDropsThroughLeaves lets a sneaking player drop
     * through leaves they stand on. Both are off by default, so most calls cost one flag read and one compare.
     */
    private static boolean passesHeight(Entity entity, int y) {
        if (LeafPassageConfig.sneakRules && entity instanceof EntityPlayer) {
            boolean sneaking = entity.isSneaking();
            if (LeafPassageConfig.sneakOnlyPassage && !sneaking) return false;
            if (LeafPassageConfig.sneakDropsThroughLeaves && sneaking) return true;
        }
        return entity.posY < y + TOP_MARGIN;
    }

    /** Tree Climbing getSnowAABB: a snow layer resting on natural leaves lets the same entities through. */
    public static boolean passesSnow(IBlockAccess world, int x, int y, int z, Entity entity) {
        // Height first: every entity standing on snow is above it, so most calls end on one compare.
        if (entity == null || !passesHeight(entity, y) || !entityPasses(entity)) {
            return false;
        }
        Block below = world.getBlock(x, y - 1, z);
        return below.isLeaves(world, x, y - 1, z) && isNaturalLeaf(below, world, x, y - 1, z)
                && !isPowderSolid(world, x, y - 1, z);
    }

    /**
     * An entity is inside leaves: slow it, rustle, and mark the fall. Several overlapping leaf blocks call this in the same
     * tick, so the per-tick work runs once via the entity's leaf tick.
     */
    public static void onLeafContact(Block leaf, World world, Entity entity) {
        // Riders move with their mount, which handles the slowdown and rustle; a second sound from the rider would double up.
        if (entity.ridingEntity != null || !entityPasses(entity)) {
            return;
        }
        LeafContact contact = (LeafContact) entity;
        int tick = entity.ticksExisted;
        if (contact.riftflux$getLeafTick() == tick) {
            return;
        }
        contact.riftflux$setLeafTick(tick);
        if (!entity.onGround) {
            contact.riftflux$setFallingThroughLeaves(true);
        }
        // Creative or ability flight is not slowed: those players are building or moving deliberately.
        if (LeafPassageConfig.leafSlowdown > 0.0D
                && !(entity instanceof EntityPlayer && ((EntityPlayer) entity).capabilities.isFlying)) {
            double m = entity.onGround ? LeafPassageConfig.groundSpeedFactor : LeafPassageConfig.airSpeedFactor;
            entity.motionX *= m;
            entity.motionZ *= m;
        }
        // Server only: it broadcasts to nearby players, including the mover, so clients must not play it too. Position
        // deltas instead of motion, because server-side player motion does not reflect client movement.
        if (LeafPassageConfig.rustleSound && !world.isRemote
                && tick - contact.riftflux$getRustleTick() >= LeafPassageConfig.rustleIntervalTicks) {
            double dx = entity.posX - entity.prevPosX;
            double dy = entity.posY - entity.prevPosY;
            double dz = entity.posZ - entity.prevPosZ;
            if (dx * dx + dy * dy + dz * dz > RUSTLE_MIN_MOVE_SQ) {
                contact.riftflux$setRustleTick(tick);
                world.playSoundEffect(entity.posX, entity.posY, entity.posZ, leaf.stepSound.getStepResourcePath(),
                        (float) LeafPassageConfig.rustleVolume, 0.8F + world.rand.nextFloat() * 0.4F);
            }
        }
    }

    /** Fall damage reduction for landings on leaves or falls that passed through leaves. */
    public static final class FallHandler {
        @SubscribeEvent
        public void onFall(LivingFallEvent event) {
            EntityLivingBase entity = event.entityLiving;
            LeafContact contact = (LeafContact) entity;
            boolean throughLeaves = contact.riftflux$isFallingThroughLeaves();
            contact.riftflux$setFallingThroughLeaves(false);
            if (!throughLeaves) {
                int x = MathHelper.floor_double(entity.posX);
                int y = MathHelper.floor_double(entity.boundingBox.minY - 0.2D);
                int z = MathHelper.floor_double(entity.posZ);
                if (!entity.worldObj.getBlock(x, y, z).isLeaves(entity.worldObj, x, y, z)) {
                    return;
                }
            }
            event.distance *= (float) (1.0D - LeafPassageConfig.fallDamageReduction);
        }
    }

    /** Leaves that count as part of a tree: vanilla-style leaves without the player-placed (no-decay) bit. */
    public static boolean isNaturalLeaf(Block leaf, IBlockAccess world, int x, int y, int z) {
        // Vanilla leaf meta bit 4 is the no-decay flag that ItemLeaves sets on placement. Leaves from mods that do not
        // extend BlockLeaves have no known flag and count as natural.
        return !LeafPassageConfig.placedLeavesSolid || !(leaf instanceof BlockLeaves)
                || (world.getBlockMetadata(x, y, z) & 4) == 0;
    }

    public static boolean entityPasses(Entity entity) {
        if (entity instanceof EntityPlayer) {
            return LeafPassageConfig.affectPlayers;
        }
        if (entity instanceof EntityLivingBase) {
            return LeafPassageConfig.affectMobs;
        }
        return LeafPassageConfig.affectRiddenVehicles && entity != null && entity.riddenByEntity != null;
    }

    /**
     * Tree Climbing's see-through leaves: every leaf block keeps fancy-style face culling so the inside of a canopy is
     * visible while walking through it. Vanilla leaves are also held there by the setGraphicsLevel mixin; leaves from mods
     * that reset the flag in their own graphics setter only get this initial value, as in Tree Climbing.
     */
    public static void postInit() {
        if (LeafPassageConfig.enableModule && LeafPassageConfig.fallDamageReduction > 0.0D) {
            MinecraftForge.EVENT_BUS.register(new FallHandler());
        }
        if (LeafPassageConfig.enableModule && LeafPassageConfig.magicPowderSolidLeaves) {
            SolidLeaves.register();
        }
        if (!LeafPassageConfig.enableModule || !LeafPassageConfig.seeThroughLeaves) {
            return;
        }
        for (Object entry : Block.blockRegistry) {
            if (entry instanceof BlockLeavesBase) {
                ((BlockLeavesBaseAccessor) entry).riftflux$setSeeThrough(true);
            }
        }
    }
}
