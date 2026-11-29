package com.voidsrift.riftflux.diversity;

import cpw.mods.fml.common.FMLLog;
import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.IFluidBlock;

public final class CavernLiquids {
    private static final String[] DEFAULTS = {
            "minecraft:water=1", "riftflux:poison_water=1", "riftflux:spring_water=1"
    };
    private static String[] rules = DEFAULTS;
    private static final Object2IntLinkedOpenHashMap<Block> WEIGHTS = new Object2IntLinkedOpenHashMap<>();
    private static long totalWeight;

    private CavernLiquids() {
    }

    static void sync(Configuration config) {
        rules = config.getStringList("JUNGLE_VALLEY_LIQUID_WEIGHTS", DiversityConfig.CATEGORY, DEFAULTS,
                "Lake liquid weights for new Diversity jungle caverns, one roll per cavern. "
                + "Use modid:block=weight or fluid:forge_fluid_name=weight. "
                + "Weights from 1 to 1000000 are relative. Zero excludes an entry. "
                + "Unavailable liquids are skipped. If no valid positive weights remain, use water. Requires restart.");
    }

    static void resolve() {
        WEIGHTS.clear();
        for (String rule : rules) {
            int separator = rule.lastIndexOf('=');
            if (separator <= 0) {
                FMLLog.warning("Invalid Diversity cavern liquid entry: %s", rule);
                continue;
            }
            int weight;
            try {
                weight = Integer.parseInt(rule.substring(separator + 1).trim());
            } catch (NumberFormatException exception) {
                FMLLog.warning("Invalid Diversity cavern liquid weight: %s", rule);
                continue;
            }
            if (weight < 0 || weight > 1000000) {
                FMLLog.warning("Diversity cavern liquid weight is out of range: %s", rule);
                continue;
            }

            String name = rule.substring(0, separator).trim();
            Block block;
            if (name.startsWith("fluid:")) {
                Fluid fluid = FluidRegistry.getFluid(name.substring("fluid:".length()));
                block = fluid == null ? null : fluid.getBlock();
            } else {
                block = (Block) Block.blockRegistry.getObject(name);
            }
            if (block == null || !(block.getMaterial().isLiquid() || block instanceof IFluidBlock)) {
                FMLLog.warning("Unavailable Diversity cavern liquid: %s", name);
                continue;
            }
            WEIGHTS.put(block, weight);
        }
        totalWeight = 0;
        for (int weight : WEIGHTS.values()) {
            totalWeight += weight;
        }
    }

    public static Block choose(Random random) {
        if (totalWeight == 0) {
            return Blocks.water;
        }
        long roll = (long) (random.nextDouble() * totalWeight);
        for (Object2IntMap.Entry<Block> entry : WEIGHTS.object2IntEntrySet()) {
            roll -= entry.getIntValue();
            if (roll < 0) {
                return entry.getKey();
            }
        }
        throw new IllegalStateException("Diversity cavern liquid weights do not match their total");
    }

    public static Block resolveSaved(String name) {
        Block block = (Block) Block.blockRegistry.getObject(name);
        return block != null && (block.getMaterial().isLiquid() || block instanceof IFluidBlock) ? block : Blocks.water;
    }
}
