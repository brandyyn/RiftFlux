package com.voidsrift.riftflux.sparklestone;

import com.voidsrift.riftflux.legendgear.StarryBlockData;
import com.voidsrift.riftflux.legendgear.StarryBlockHelper;
import com.voidsrift.riftflux.net.MsgSyncSparkleBlocks;
import com.voidsrift.riftflux.net.RFNetwork;
import cpw.mods.fml.common.network.NetworkRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public final class SparkleBlockHelper {
    public static final String NBT_SPARKLE = "RiftFluxSparklestone";
    public static final String NBT_TINT = "RiftFluxSparklestoneTint";
    public static final String NBT_VISUAL_SEED = "RiftFluxSparklestoneSeed";
    public static final String NBT_FALLING = "RiftFluxSparklestoneFalling";
    public static final String NBT_FALLING_TINT = "RiftFluxSparklestoneFallingTint";
    public static final String NBT_FALLING_VISUAL_SEED = "RiftFluxSparklestoneFallingSeed";

    private SparkleBlockHelper() {}

    public static boolean isStack(ItemStack stack) {
        return stack != null && stack.hasTagCompound() && stack.getTagCompound().getBoolean(NBT_SPARKLE);
    }

    public static ItemStack make(ItemStack stack, int tint) {
        return make(stack, tint, StarryBlockData.NO_VISUAL_SEED);
    }

    public static ItemStack make(ItemStack stack, int tint, int visualSeed) {
        ItemStack result = stack.copy(); result.stackSize = 1;
        NBTTagCompound tag = result.hasTagCompound() ? result.getTagCompound() : new NBTTagCompound();
        tag.setBoolean(NBT_SPARKLE, true);
        if (tint < 0) tag.removeTag(NBT_TINT); else tag.setInteger(NBT_TINT, tint & 0xFFFFFF);
        if (visualSeed < 0) tag.removeTag(NBT_VISUAL_SEED); else tag.setByte(NBT_VISUAL_SEED, (byte) (visualSeed & 15));
        result.setTagCompound(tag); return result;
    }

    public static int getStackTint(ItemStack stack) {
        return stack != null && stack.hasTagCompound() && stack.getTagCompound().hasKey(NBT_TINT)
                ? stack.getTagCompound().getInteger(NBT_TINT) & 0xFFFFFF : StarryBlockData.NO_TINT;
    }

    public static int getStackVisualSeed(ItemStack stack) {
        return stack != null && stack.hasTagCompound() && stack.getTagCompound().hasKey(NBT_VISUAL_SEED)
                ? stack.getTagCompound().getByte(NBT_VISUAL_SEED) & 15 : StarryBlockData.NO_VISUAL_SEED;
    }

    public static boolean isDedicated(Block block) {
        return block instanceof BlockSparklestone;
    }

    public static boolean isSparkle(World world, int x, int y, int z) {
        return world != null && (isDedicated(world.getBlock(x, y, z))
                || StarryBlockData.get(world).containsSparkle(x, y, z));
    }

    public static boolean canDecorate(World world, int x, int y, int z) {
        if (world == null || y < 0 || y >= world.getHeight()) return false;
        Block block = world.getBlock(x, y, z);
        return block != null && block != Blocks.air && !isDedicated(block)
                && !StarryBlockHelper.isStarry(world, x, y, z);
    }

    public static boolean decorate(World world, int x, int y, int z) {
        return decorate(world, x, y, z, world == null ? 0 : world.rand.nextInt(16));
    }

    public static boolean decorate(World world, int x, int y, int z, int visualSeed) {
        if (world == null || world.isRemote || !canDecorate(world, x, y, z)
                || !StarryBlockData.get(world).addSparkle(x, y, z, visualSeed)) return false;
        syncDelta(world, x, y, z, true, visualSeed); return true;
    }

    public static boolean remove(World world, int x, int y, int z) {
        if (world == null || world.isRemote || !StarryBlockData.get(world).removeSparkle(x, y, z)) return false;
        syncDelta(world, x, y, z, false); syncTint(world, x, y, z, StarryBlockData.NO_TINT); return true;
    }

    public static boolean setTint(World world, int x, int y, int z, int color) {
        if (world == null || world.isRemote || !isSparkle(world, x, y, z)
                || !StarryBlockData.get(world).setSparkleTint(x, y, z, color)) return false;
        syncTint(world, x, y, z, color & 0xFFFFFF); return true;
    }

    public static boolean clearTint(World world, int x, int y, int z) {
        if (world == null || world.isRemote || !isSparkle(world, x, y, z)
                || !StarryBlockData.get(world).clearSparkleTint(x, y, z)) return false;
        syncTint(world, x, y, z, StarryBlockData.NO_TINT); return true;
    }

    private static void syncDelta(World world, int x, int y, int z, boolean enabled) {
        syncDelta(world, x, y, z, enabled, StarryBlockData.NO_VISUAL_SEED);
    }

    private static void syncDelta(World world, int x, int y, int z, boolean enabled, int visualSeed) {
        if (RFNetwork.CH == null || world.provider == null) return;
        int dimension = world.provider.dimensionId;
        RFNetwork.CH.sendToAllAround(MsgSyncSparkleBlocks.delta(dimension, x, y, z, enabled, visualSeed),
                new NetworkRegistry.TargetPoint(dimension, x + .5D, y + .5D, z + .5D, 512D));
    }

    private static void syncTint(World world, int x, int y, int z, int color) {
        if (RFNetwork.CH == null || world.provider == null) return;
        int dimension = world.provider.dimensionId;
        RFNetwork.CH.sendToAllAround(MsgSyncSparkleBlocks.tint(dimension, x, y, z, color),
                new NetworkRegistry.TargetPoint(dimension, x + .5D, y + .5D, z + .5D, 512D));
    }
}
