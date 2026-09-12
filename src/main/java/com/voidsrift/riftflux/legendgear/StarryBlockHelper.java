package com.voidsrift.riftflux.legendgear;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.net.MsgSyncStarryBlocks;
import com.voidsrift.riftflux.net.RFNetwork;
import cpw.mods.fml.common.network.NetworkRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.nmccoy.legendgear.LegendGear2;
import com.voidsrift.riftflux.sparklestone.SparkleBlockHelper;

public final class StarryBlockHelper {
    public static final String NBT_STARRY = "RiftFluxStarry";
    public static final String NBT_STARRY_TINT = "RiftFluxStarryTint";
    public static final String NBT_STARRY_FALLING = "RiftFluxStarryFalling";
    public static final String NBT_STARRY_FALLING_TINT = "RiftFluxStarryFallingTint";
    public static final String NBT_STARRY_FALLING_EXPIRES_AT = "RiftFluxStarryFallingExpiresAt";

    private StarryBlockHelper() {
    }

    public static boolean isStarryStack(ItemStack stack) {
        return stack != null && stack.hasTagCompound()
                && stack.getTagCompound().getBoolean(NBT_STARRY);
    }

    public static ItemStack makeStarry(ItemStack stack) {
        return makeStarry(stack, StarryBlockData.NO_TINT);
    }

    public static ItemStack makeStarry(ItemStack stack, int tint) {
        ItemStack output = stack.copy();
        output.stackSize = 1;
        NBTTagCompound tag = output.hasTagCompound()
                ? output.getTagCompound()
                : new NBTTagCompound();
        tag.setBoolean(NBT_STARRY, true);
        setStackTint(tag, tint);
        output.setTagCompound(tag);
        return output;
    }

    public static ItemStack makeTinted(ItemStack stack, int tint) {
        ItemStack output = stack.copy();
        output.stackSize = 1;
        NBTTagCompound tag = output.hasTagCompound()
                ? output.getTagCompound()
                : new NBTTagCompound();
        setStackTint(tag, tint);
        output.setTagCompound(tag);
        return output;
    }

    public static int getStackTint(ItemStack stack) {
        if (stack == null || !stack.hasTagCompound()
                || !stack.getTagCompound().hasKey(NBT_STARRY_TINT)) {
            return StarryBlockData.NO_TINT;
        }
        return stack.getTagCompound().getInteger(NBT_STARRY_TINT) & 0xFFFFFF;
    }

    public static boolean shouldRenderInventoryOverlay(ItemStack stack) {
        if (isStarryStack(stack)) {
            return true;
        }
        Block block = stack == null ? null : Block.getBlockFromItem(stack.getItem());
        return isLegacyStarryBlock(block) && getStackTint(stack) != StarryBlockData.NO_TINT;
    }

    public static boolean canDecorate(World world, int x, int y, int z) {
        if (world == null || y < 0 || y >= world.getHeight()) {
            return false;
        }
        Block block = world.getBlock(x, y, z);
        return block != null && block != Blocks.air && !isLegacyStarryBlock(block)
                && !SparkleBlockHelper.isSparkle(world, x, y, z);
    }

    public static boolean decorate(World world, int x, int y, int z) {
        if (world == null || world.isRemote || !canDecorate(world, x, y, z)) {
            return false;
        }
        if (!StarryBlockData.get(world).add(x, y, z)) {
            return false;
        }
        syncDelta(world, x, y, z, true);
        return true;
    }

    public static boolean decorateFromStarSpell(World world, int x, int y, int z) {
        if (ModConfig.legendGearStarryBlocksPermanent) {
            return decorate(world, x, y, z);
        }
        if (world == null || world.isRemote || !canDecorate(world, x, y, z)) {
            return false;
        }

        StarryBlockData data = StarryBlockData.get(world);
        boolean added = data.add(x, y, z);
        if (!added && data.getExpiration(x, y, z) == StarryBlockData.NO_EXPIRATION) {
            return false;
        }

        long durationTicks = Math.max(1L, (long)ModConfig.legendGearStarryBlockDurationSeconds) * 20L;
        boolean expirationChanged = data.setExpiration(x, y, z, world.getTotalWorldTime() + durationTicks);
        if (added) {
            syncDelta(world, x, y, z, true);
        }
        return added || expirationChanged;
    }

    public static boolean restoreFallingOverlay(
            World world, int x, int y, int z, long expiration
    ) {
        if (expiration < 0L || ModConfig.legendGearStarryBlocksPermanent) {
            return decorate(world, x, y, z);
        }
        if (world == null || world.isRemote || expiration <= world.getTotalWorldTime()
                || !canDecorate(world, x, y, z)) {
            return false;
        }

        StarryBlockData data = StarryBlockData.get(world);
        boolean added = data.add(x, y, z);
        if (!added && data.getExpiration(x, y, z) == StarryBlockData.NO_EXPIRATION) {
            return false;
        }
        boolean expirationChanged = data.setExpiration(x, y, z, expiration);
        if (added) {
            syncDelta(world, x, y, z, true);
        }
        return added || expirationChanged;
    }

    public static boolean isStarry(World world, int x, int y, int z) {
        return world != null && (isLegacyStarryBlock(world.getBlock(x, y, z))
                || StarryBlockData.get(world).contains(x, y, z));
    }

    public static int getTint(World world, int x, int y, int z) {
        return world == null ? StarryBlockData.NO_TINT : StarryBlockData.get(world).getTint(x, y, z);
    }

    public static boolean setTint(World world, int x, int y, int z, int color) {
        if (world == null || world.isRemote || !isStarry(world, x, y, z)) {
            return false;
        }
        color &= 0xFFFFFF;
        if (!StarryBlockData.get(world).setTint(x, y, z, color)) {
            return false;
        }
        syncTint(world, x, y, z, color);
        return true;
    }

    public static boolean clearTint(World world, int x, int y, int z) {
        if (world == null || world.isRemote || !isStarry(world, x, y, z)
                || !StarryBlockData.get(world).clearTint(x, y, z)) {
            return false;
        }
        syncTint(world, x, y, z, StarryBlockData.NO_TINT);
        return true;
    }

    public static boolean remove(World world, int x, int y, int z) {
        if (world == null || world.isRemote || !StarryBlockData.get(world).remove(x, y, z)) {
            return false;
        }
        syncDelta(world, x, y, z, false);
        syncTint(world, x, y, z, StarryBlockData.NO_TINT);
        return true;
    }

    public static boolean isLegacyStarryBlock(Block block) {
        return block != null && (block == LegendGear2.starSandBlock
                || block == LegendGearAdditionsContent.starrySand
                || block == LegendGearAdditionsContent.redStarrySand);
    }

    private static void syncDelta(World world, int x, int y, int z, boolean enabled) {
        if (RFNetwork.CH == null || world.provider == null) {
            return;
        }
        int dimension = world.provider.dimensionId;
        RFNetwork.CH.sendToAllAround(
                MsgSyncStarryBlocks.delta(dimension, x, y, z, enabled),
                new NetworkRegistry.TargetPoint(dimension, x + 0.5D, y + 0.5D, z + 0.5D, 512.0D)
        );
    }

    private static void syncTint(World world, int x, int y, int z, int color) {
        if (RFNetwork.CH == null || world.provider == null) {
            return;
        }
        int dimension = world.provider.dimensionId;
        RFNetwork.CH.sendToAllAround(
                MsgSyncStarryBlocks.tint(dimension, x, y, z, color),
                new NetworkRegistry.TargetPoint(dimension, x + 0.5D, y + 0.5D, z + 0.5D, 512.0D)
        );
    }

    private static void setStackTint(NBTTagCompound tag, int tint) {
        if (tint == StarryBlockData.NO_TINT) {
            tag.removeTag(NBT_STARRY_TINT);
        } else {
            tag.setInteger(NBT_STARRY_TINT, tint & 0xFFFFFF);
        }
    }
}
