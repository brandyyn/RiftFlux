package com.voidsrift.riftflux.waterlogging;

import com.gtnewhorizon.gtnhlib.datastructs.space.HashSet2D;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.compat.fluidlogged.RiftFluxFluidloggedCompat;
import gravestone.block.BlockGSGraveStone;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import tk.nukeduck.hearts.block.BlockHeartCrystal;

public final class RiftFluxFluidloggedLookup {
    private static final int GEOSTRATA_CRYSTAL_ORIENTATION_MASK = 14;
    private static final boolean FLUIDLOGGED_AVAILABLE = hasClass("mega.fluidlogged.api.FLBlockAccess");

    private RiftFluxFluidloggedLookup() {
    }

    public static Block getFluidOrBlock(IBlockAccess world, int x, int y, int z) {
        Block fluid = getFluidBlock(world, x, y, z);
        return fluid != null ? fluid : world.getBlock(x, y, z);
    }

    public static int getFluidMetaOrBlockMeta(IBlockAccess world, int x, int y, int z, int defaultFluidMeta) {
        return getFluidBlock(world, x, y, z) != null
                ? defaultFluidMeta : world.getBlockMetadata(x, y, z);
    }

    public static Block getSupportedFluidOrBlock(IBlockAccess world, int x, int y, int z) {
        Block block = world.getBlock(x, y, z);
        Block fluid = getSupportedFluidBlock(world, x, y, z, block);
        return fluid != null ? fluid : block;
    }

    public static int getSupportedFluidMetaOrBlockMeta(IBlockAccess world, int x, int y, int z,
                                                        int defaultFluidMeta) {
        Block block = world.getBlock(x, y, z);
        int metadata = world.getBlockMetadata(x, y, z);
        return getSupportedFluidBlock(world, x, y, z, block, metadata) != null ? defaultFluidMeta : metadata;
    }

    public static Block getFluidBlock(IBlockAccess world, int x, int y, int z) {
        if (world instanceof RiftFluxFluidloggedAccess) {
            Block fluid = ((RiftFluxFluidloggedAccess) world).riftflux$getFluidBlock(x, y, z);
            if (fluid != null) {
                return fluid;
            }
        }
        return getStoredFluidBlock(world, x, y, z);
    }

    public static Block getSupportedFluidBlock(IBlockAccess world, int x, int y, int z) {
        if (world == null) {
            return null;
        }

        return getSupportedFluidBlock(world, x, y, z, world.getBlock(x, y, z));
    }

    private static Block getSupportedFluidBlock(IBlockAccess world, int x, int y, int z, Block block) {
        // Crystal spike orientation is the only supported host rule that reads metadata.
        int metadata = ModConfig.fixGeoStrataCrystalSpikeWaterlogging && block instanceof RiftFluxCrystalSpikeAccess
                ? world.getBlockMetadata(x, y, z) : 0;
        return getSupportedFluidBlock(world, x, y, z, block, metadata);
    }

    private static Block getSupportedFluidBlock(IBlockAccess world, int x, int y, int z, Block block, int metadata) {
        if (!isSupportedFluidHost(block, metadata)) {
            return null;
        }

        Block storedFluid = getStoredFluidBlock(world, x, y, z);
        if (storedFluid != null) {
            return storedFluid;
        }

        Block adjacentFluid = findAdjacentFluidBlock(world, x, y, z);
        if (adjacentFluid != null || block != Blocks.reeds) {
            return adjacentFluid;
        }

        return findConnectedSugarcaneFluidBlock(world, x, y, z);
    }

    public static boolean hasStoredFluidBlock(IBlockAccess world, int x, int y, int z) {
        return getStoredFluidBlock(world, x, y, z) != null;
    }

    public static boolean isSupportedFluidHost(Block block, int metadata) {
        if (block == Blocks.reeds) {
            return ModConfig.allowSugarcaneInWater;
        }
        if (block instanceof BlockGSGraveStone) {
            return ModConfig.enableGravestoneModule
                    && ModConfig.waterlogGravestones;
        }
        if (block instanceof BlockHeartCrystal) {
            return ModConfig.enableHeartCrystalModule
                    && ModConfig.waterlogHeartCrystals;
        }

        return ModConfig.fixGeoStrataCrystalSpikeWaterlogging
                && isGeoStrataCrystalSpike(block, metadata);
    }

    public static boolean hasSupportedFluidBlock(IBlockAccess world, int x, int y, int z) {
        return getSupportedFluidBlock(world, x, y, z) != null;
    }

    public static boolean isFluidBlock(Block block) {
        return block != null
                && (FluidRegistry.lookupFluidForBlock(block) != null || block.getMaterial().isLiquid());
    }

    public static boolean isSameFluid(Block first, Block second) {
        if (first == second) {
            return true;
        }
        if (first == null || second == null) {
            return false;
        }
        Fluid firstFluid = FluidRegistry.lookupFluidForBlock(first);
        Fluid secondFluid = FluidRegistry.lookupFluidForBlock(second);
        return firstFluid != null && firstFluid == secondFluid;
    }

    private static Block getStoredFluidBlock(IBlockAccess world, int x, int y, int z) {
        return FLUIDLOGGED_AVAILABLE
                ? RiftFluxFluidloggedCompat.getStoredFluidBlock(world, x, y, z)
                : null;
    }

    private static Block findAdjacentFluidBlock(IBlockAccess world, int x, int y, int z) {
        Block fluid = normalizeFluidBlock(world.getBlock(x, y + 1, z));
        if (fluid != null) {
            return fluid;
        }
        fluid = normalizeFluidBlock(world.getBlock(x - 1, y, z));
        if (fluid != null) {
            return fluid;
        }
        fluid = normalizeFluidBlock(world.getBlock(x + 1, y, z));
        if (fluid != null) {
            return fluid;
        }
        fluid = normalizeFluidBlock(world.getBlock(x, y, z - 1));
        if (fluid != null) {
            return fluid;
        }
        fluid = normalizeFluidBlock(world.getBlock(x, y, z + 1));
        return fluid != null ? fluid : normalizeFluidBlock(world.getBlock(x, y - 1, z));
    }

    private static Block findConnectedSugarcaneFluidBlock(IBlockAccess world, int x, int y, int z) {
        HashSet2D visited = new HashSet2D();
        LongArrayFIFOQueue pending = new LongArrayFIFOQueue();
        visited.add(x, z);
        enqueueSugarcane(world, x - 1, y, z, visited, pending);
        enqueueSugarcane(world, x + 1, y, z, visited, pending);
        enqueueSugarcane(world, x, y, z - 1, visited, pending);
        enqueueSugarcane(world, x, y, z + 1, visited, pending);

        while (pending.size() != 0) {
            long packed = pending.dequeueLong();
            int caneX = (int) (packed >> 32);
            int caneZ = (int) packed;
            Block storedFluid = getStoredFluidBlock(world, caneX, y, caneZ);
            if (storedFluid != null) {
                return storedFluid;
            }

            Block adjacentFluid = findAdjacentFluidBlock(world, caneX, y, caneZ);
            if (adjacentFluid != null) {
                return adjacentFluid;
            }

            enqueueSugarcane(world, caneX - 1, y, caneZ, visited, pending);
            enqueueSugarcane(world, caneX + 1, y, caneZ, visited, pending);
            enqueueSugarcane(world, caneX, y, caneZ - 1, visited, pending);
            enqueueSugarcane(world, caneX, y, caneZ + 1, visited, pending);
        }
        return null;
    }

    private static void enqueueSugarcane(IBlockAccess world, int x, int y, int z, HashSet2D visited,
                                         LongArrayFIFOQueue pending) {
        if (world.getBlock(x, y, z) == Blocks.reeds && visited.add(x, z)) {
            pending.enqueue((long) x << 32 | z & 0xFFFFFFFFL);
        }
    }

    private static Block normalizeFluidBlock(Block block) {
        if (block == null) {
            return null;
        }
        Fluid fluid = FluidRegistry.lookupFluidForBlock(block);
        if (fluid == null) {
            return block.getMaterial().isLiquid() ? block : null;
        }
        Block registeredBlock = fluid.getBlock();
        return registeredBlock != null ? registeredBlock : block;
    }

    private static boolean isGeoStrataCrystalSpike(Block block, int meta) {
        return block != null
                && block instanceof RiftFluxCrystalSpikeAccess
                && (meta & ~GEOSTRATA_CRYSTAL_ORIENTATION_MASK) == 0;
    }

    private static boolean hasClass(String className) {
        try {
            return RiftFluxFluidloggedLookup.class.getClassLoader()
                    .getResource(className.replace('.', '/') + ".class") != null;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
