package com.voidsrift.riftflux.fishing;

import cpw.mods.fml.common.FMLLog;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.ArrayList;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.init.Blocks;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraft.world.World;

/** Resolves configured fishable blocks or Forge fluids once, keeping world scans allocation-free. */
public final class FishingWaterRules {
    private static Block[] blocks = new Block[0];
    private static Fluid[] fluids = new Fluid[0];
    private static int[] metadata = new int[0];

    private FishingWaterRules() {
    }

    public static void configure(String[] definitions) {
        ArrayList<Block> resolvedBlocks = new ArrayList<Block>();
        ArrayList<Fluid> resolvedFluids = new ArrayList<Fluid>();
        IntArrayList resolvedMetadata = new IntArrayList();
        if (definitions != null) {
            for (String definition : definitions) {
                if (definition == null) {
                    continue;
                }
                String value = definition.trim();
                if (value.isEmpty()) {
                    continue;
                }

                if (isFluidDefinition(value)) {
                    String fluidName = value.substring(6).trim();
                    Fluid fluid = FluidRegistry.getFluid(fluidName);
                    if (fluid == null) {
                        FMLLog.warning("[RiftFlux] Fishing fluid not found: %s", fluidName);
                        continue;
                    }
                    resolvedBlocks.add(null);
                    resolvedFluids.add(fluid);
                    resolvedMetadata.add(-1);
                    continue;
                }

                int requestedMetadata = -1;
                int metadataSeparator = value.lastIndexOf('@');
                if (metadataSeparator > 0 && metadataSeparator < value.length() - 1) {
                    try {
                        requestedMetadata = Integer.parseInt(value.substring(metadataSeparator + 1).trim());
                        value = value.substring(0, metadataSeparator).trim();
                    } catch (NumberFormatException ignored) {
                        FMLLog.warning("[RiftFlux] Ignoring invalid fishing water metadata: %s", definition);
                        continue;
                    }
                }

                Object resolved = Block.blockRegistry.getObject(value);
                if (!(resolved instanceof Block)) {
                    FMLLog.warning("[RiftFlux] Fishing water block not found: %s", value);
                    continue;
                }
                resolvedBlocks.add((Block) resolved);
                resolvedFluids.add(null);
                resolvedMetadata.add(requestedMetadata);
            }
        }

        if (resolvedBlocks.isEmpty()) {
            FMLLog.warning("[RiftFlux] No valid fishing water blocks configured; restoring vanilla source water.");
            resolvedBlocks.add(Blocks.water);
            resolvedFluids.add(null);
            resolvedMetadata.add(-1);
        }
        blocks = resolvedBlocks.toArray(new Block[resolvedBlocks.size()]);
        fluids = resolvedFluids.toArray(new Fluid[resolvedFluids.size()]);
        metadata = resolvedMetadata.toIntArray();
    }

    public static boolean isFishable(World world, int x, int y, int z) {
        if (world == null) {
            return false;
        }
        Block block = world.getBlock(x, y, z);
        int blockMetadata = world.getBlockMetadata(x, y, z);
        // Forge's fluid lookup intentionally maps both vanilla water block IDs
        // to the same Fluid.  Keep flowing water out before doing that lookup,
        // otherwise fluid:water would make moving water look fishable too.
        if (isFlowingWater(block, blockMetadata)) {
            return false;
        }
        Fluid fluid = getFluid(world, x, y, z);
        for (int index = 0; index < blocks.length; index++) {
            if (blocks[index] == block && (metadata[index] < 0 || metadata[index] == blockMetadata)
                    || fluids[index] != null && fluids[index] == fluid) {
                return true;
            }
        }
        return false;
    }

    private static boolean isFlowingWater(Block block, int blockMetadata) {
        return block == Blocks.flowing_water
                || block == Blocks.water && (blockMetadata & 7) != 0;
    }

    /** Returns the Forge fluid represented by a block, including vanilla water. */
    public static Fluid getFluid(World world, int x, int y, int z) {
        if (world == null) {
            return null;
        }
        Block block = world.getBlock(x, y, z);
        Fluid fluid = FluidRegistry.lookupFluidForBlock(block);
        if (fluid == null && (block == Blocks.water || block == Blocks.flowing_water)) {
            fluid = FluidRegistry.getFluid("water");
        }
        return fluid;
    }

    public static double surfaceY(World world, int x, int y, int z) {
        if (world == null) {
            return y + 1.0D;
        }
        Block block = world.getBlock(x, y, z);
        if (block instanceof BlockLiquid) {
            // BlockLiquid.getLiquidHeightPercent is the renderer's inset value
            // (1/9 through 8/9), not the physical fluid surface used by
            // World.isAABBInMaterial.  Using it made the bobber and shadow sit
            // below a source block's real surface and prevented reliable contact
            // detection.  Vanilla's collision test uses metadata / 8 for the
            // liquid surface, with falling-fluid metadata (>= 8) filled to the
            // top of its block.
            int blockMetadata = world.getBlockMetadata(x, y, z);
            double surfaceInset = blockMetadata >= 8 ? 0.0D : blockMetadata / 8.0D;
            return y + 1.0D - surfaceInset;
        }
        return y + 1.0D;
    }

    private static boolean isFluidDefinition(String value) {
        return value.length() > 6
                && (value.regionMatches(true, 0, "fluid:", 0, 6)
                || value.regionMatches(true, 0, "fluid=", 0, 6));
    }
}
