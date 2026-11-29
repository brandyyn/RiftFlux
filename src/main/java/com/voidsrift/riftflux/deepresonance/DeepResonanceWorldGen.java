package com.voidsrift.riftflux.deepresonance;

import com.voidsrift.riftflux.deepresonance.tile.TileCrystal;
import cpw.mods.fml.common.IWorldGenerator;
import it.unimi.dsi.fastutil.ints.Int2FloatOpenHashMap;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraftforge.common.util.ForgeDirection;
import org.apache.logging.log4j.LogManager;

/**
 * Resonating ore (replacing netherrack) and natural crystals on air-pocket floors, in the configured dimensions
 * (Nether by default). New chunks only; there is no retrogen. Dimension and colour tables are resolved once.
 */
final class DeepResonanceWorldGen implements IWorldGenerator {
    private final int[] colors;
    private final int[] cumulative;
    private final int totalWeight;
    /** Overcharge chance (0..1) per dimension. */
    private final Int2FloatOpenHashMap overcharge = new Int2FloatOpenHashMap();

    DeepResonanceWorldGen() {
        int[] weights = new int[DRColor.COUNT];
        for (String entry : DeepResonanceConfig.crystalColors) {
            String[] parts = entry.trim().split("\\|");
            int color = DRColor.byName(parts[0].trim());
            if (color < 0) {
                LogManager.getLogger("RiftFlux/DeepResonance").warn("Ignoring unknown crystal colour '{}'", entry);
                continue;
            }
            int weight = 1;
            if (parts.length > 1) {
                try {
                    weight = Math.max(0, Integer.parseInt(parts[1].trim()));
                } catch (NumberFormatException e) {
                    LogManager.getLogger("RiftFlux/DeepResonance").warn("Ignoring bad crystal weight '{}'", entry);
                    continue;
                }
            }
            weights[color] += weight;
        }
        int count = 0;
        for (int w : weights) {
            if (w > 0) {
                count++;
            }
        }
        colors = new int[Math.max(1, count)];
        cumulative = new int[colors.length];
        int total = 0;
        int i = 0;
        for (int color = 0; color < DRColor.COUNT; color++) {
            if (weights[color] > 0) {
                total += weights[color];
                colors[i] = color;
                cumulative[i++] = total;
            }
        }
        if (count == 0) {
            colors[0] = DRColor.NATURAL;
            cumulative[0] = total = 1;
        }
        totalWeight = total;
        for (String entry : DeepResonanceConfig.overchargeChances) {
            String[] parts = entry.trim().split("\\|");
            try {
                overcharge.put(Integer.parseInt(parts[0].trim()), Float.parseFloat(parts[1].trim()) / 100.0F);
            } catch (RuntimeException e) {
                LogManager.getLogger("RiftFlux/DeepResonance").warn("Ignoring bad overcharge entry '{}'", entry);
            }
        }
    }

    /** Blacklist, or whitelist when {@code whitelist} is set, like the other RiftFlux dimension lists. */
    private static boolean allowed(int[] dims, boolean whitelist, int dim) {
        for (int d : dims) {
            if (d == dim) {
                return whitelist;
            }
        }
        return !whitelist;
    }

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider generator, IChunkProvider provider) {
        int dim = world.provider.dimensionId;
        int baseX = chunkX * 16 + 8;
        int baseZ = chunkZ * 16 + 8;
        if (DeepResonanceConfig.oreEnabled && DeepResonanceConfig.oreVeinsPerChunk > 0
                && allowed(DeepResonanceConfig.oreDimensionBlacklist, DeepResonanceConfig.oreDimensionWhitelist, dim)) {
            int minVein = DeepResonanceConfig.oreMinVein;
            int maxVein = Math.max(minVein, DeepResonanceConfig.oreMaxVein);
            int minY = DeepResonanceConfig.oreMinY;
            int maxY = Math.max(minY + 1, DeepResonanceConfig.oreMaxY);
            WorldGenMinable vein = new WorldGenMinable(DeepResonanceContent.ore, 0,
                    minVein + random.nextInt(maxVein - minVein + 1), world.provider.isHellWorld ? Blocks.netherrack : Blocks.stone);
            for (int i = 0; i < DeepResonanceConfig.oreVeinsPerChunk; i++) {
                vein.generate(world, random, baseX + random.nextInt(16), minY + random.nextInt(maxY - minY), baseZ + random.nextInt(16));
            }
        }
        if (DeepResonanceConfig.crystalChunkChance > 0
                && allowed(DeepResonanceConfig.crystalDimensionBlacklist, DeepResonanceConfig.crystalDimensionWhitelist, dim)
                && random.nextInt(DeepResonanceConfig.crystalChunkChance) == 0) {
            placeCrystal(world, random, baseX, baseZ);
        }
    }

    /**
     * Finds an underground air block next to rock and grows a crystal from a random rock neighbour: standing on a floor,
     * hanging from a ceiling or sticking out of a wall.
     */
    private void placeCrystal(World world, Random random, int baseX, int baseZ) {
        for (int i = 0; i < DeepResonanceConfig.crystalTries; i++) {
            int x = baseX + random.nextInt(16);
            int z = baseZ + random.nextInt(16);
            int top = world.provider.hasNoSky ? 120 : Math.min(120, world.getHeightValue(x, z) - 6);
            if (top <= 8) {
                continue;
            }
            int y = 4 + random.nextInt(top - 4);
            while (y > 2 && !world.isAirBlock(x, y, z)) {
                y--;
            }
            if (y <= 2) {
                continue;
            }
            int start = random.nextInt(6);
            for (int k = 0; k < 6; k++) {
                ForgeDirection toHost = ForgeDirection.VALID_DIRECTIONS[(start + k) % 6];
                Block host = world.getBlock(x + toHost.offsetX, y + toHost.offsetY, z + toHost.offsetZ);
                if (host.getMaterial() == Material.rock && host.isOpaqueCube()) {
                    float chance = overcharge.get(world.provider.dimensionId);
                    TileCrystal.spawnRandom(world, random, x, y, z, pickColor(random), toHost.getOpposite().ordinal(),
                            chance > 0.0F && random.nextFloat() < chance);
                    return;
                }
            }
        }
    }

    private int pickColor(Random random) {
        int roll = random.nextInt(totalWeight);
        for (int i = 0; i < cumulative.length; i++) {
            if (roll < cumulative[i]) {
                return colors[i];
            }
        }
        return DRColor.NATURAL;
    }
}
