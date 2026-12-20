package com.voidsrift.riftflux.tweaks.ladder;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.riftflux;
import com.voidsrift.riftflux.tweaks.ladder.client.RFRenderIds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLadder;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/**
 * A ladder variant that only requires another ladder directly above it.
 * This is used for the "extend ladders downward" tweak.
 */
public class BlockFloatingLadder extends BlockLadder {

    public BlockFloatingLadder() {
        super();
        setHardness(0.4F);
        setStepSound(soundTypeLadder);

        // Give it a distinct unlocalized name, but reuse the vanilla ladder texture.
        setBlockName("riftflux.floating_ladder");
        setBlockTextureName("minecraft:ladder");

        // Separate mode exposes the item used to extend a ladder column.
        setCreativeTab(net.minecraft.creativetab.CreativeTabs.tabDecorations);
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        // In separate mode placement is handled by the column extension event.
        return !ModConfig.extendLaddersDownward && world.getBlock(x, y + 1, z) instanceof BlockLadder;
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        // If the ladder above is gone, this one should drop and disappear.
        if (world.getBlock(x, y + 1, z) instanceof BlockLadder) {
            return;
        }
        dropBlockAsItem(world, x, y, z, 0, 0);
        world.setBlockToAir(x, y, z);
    }

    @Override
    public Item getItemDropped(int meta, Random rand, int fortune) {
        return Item.getItemFromBlock(this);
    }

    @Override
    public int getRenderType() {
        // Server never renders; client will set the render id in RFRenderIds.
        // If the client doesn't enable the custom renderer, fall back to vanilla ladder rendering.
        if (RFRenderIds.doubleSidedLadderRenderId >= 0) {
            return RFRenderIds.doubleSidedLadderRenderId;
        }
        return super.getRenderType();
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        HangingLadderShape shape = HangingLadderShape.forMetadata(world.getBlockMetadata(x, y, z));
        if (!usesThinCollision() || shape == null) {
            super.setBlockBoundsBasedOnState(world, x, y, z);
            return;
        }
        setBlockBounds((float) shape.minX, 0.0F, (float) shape.minZ,
                (float) shape.maxX, 1.0F, (float) shape.maxZ);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        if (!usesThinCollision()) {
            return super.getCollisionBoundingBoxFromPool(world, x, y, z);
        }
        return contactCollision(world, x, y, z);
    }

    public static boolean usesThinCollision() {
        return ModConfig.enableHangingLadders && (ModConfig.thinLadderCollision || ModConfig.ladderContactClimbing);
    }

    public static AxisAlignedBB contactCollision(IBlockAccess world, int x, int y, int z) {
        HangingLadderShape shape = HangingLadderShape.forMetadata(world.getBlockMetadata(x, y, z));
        return shape == null ? null : AxisAlignedBB.getBoundingBox(
                x + shape.minX, y, z + shape.minZ, x + shape.maxX, y + 1.0D, z + shape.maxZ);
    }

    @Override
    public boolean isLadder(IBlockAccess world, int x, int y, int z, EntityLivingBase entity) {
        if (!ModConfig.enableHangingLadders || !ModConfig.ladderContactClimbing) {
            return super.isLadder(world, x, y, z, entity);
        }
        return isMobInContact(world, x, y, z, entity);
    }

    public static boolean isMobInContact(IBlockAccess world, int x, int y, int z, EntityLivingBase entity) {
        // Players use block-owned contact movement instead of vanilla's whole-cell
        // ladder clamp and collision-triggered ascent. Other mobs retain ladder AI.
        if (entity instanceof EntityPlayer) return false;
        HangingLadderShape shape = HangingLadderShape.forMetadata(world.getBlockMetadata(x, y, z));
        return shape != null && entity != null && shape.touches(entity.boundingBox, x, y, z);
    }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (ModConfig.enableHangingLadders && ModConfig.ladderContactClimbing) handleContact(world, x, y, z, entity);
    }

    public static void handleContact(World world, int x, int y, int z, Entity entity) {
        if (!(entity instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) entity;
        if (player.ridingEntity != null || player.noClip || player.capabilities.isFlying || player.isDead) return;
        int metadata = world.getBlockMetadata(x, y, z);
        HangingLadderShape shape = HangingLadderShape.forMetadata(metadata);
        if (shape == null || !shape.touches(player.boundingBox, x, y, z)) return;
        player.fallDistance = 0.0F;
        if (world.isRemote) {
            riftflux.proxy.onHangingLadderContact(player, world.getBlock(x, y, z), x, y, z, metadata);
        }
    }
}
