/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  DummyCore.Utils.Notifier
 *  cpw.mods.fml.common.IWorldGenerator
 *  net.minecraft.init.Blocks
 *  net.minecraft.inventory.IInventory
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.tileentity.TileEntity
 *  net.minecraft.util.WeightedRandomChestContent
 *  net.minecraft.world.IBlockAccess
 *  net.minecraft.world.World
 *  net.minecraft.world.chunk.IChunkProvider
 *  net.minecraftforge.common.ChestGenHooks
 */
package terraWorld.terraArts.Utils;

import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.IWorldGenerator;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import terraWorld.terraArts.Common.Registry.ItemRegistry;
import terraWorld.terraArts.Common.Tile.TileEntityTAChest;
import terraWorld.terraArts.Utils.TAConfig;
import com.voidsrift.riftflux.terramine.TerrariaContent;
import com.voidsrift.riftflux.terraarts.TerraArtsChestDimensionSettings;
import com.voidsrift.riftflux.terraarts.TerraArtsChestLoot;

public class TAWorldGen
implements IWorldGenerator {
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
        if (world == null || world.provider == null
                || TAConfig.attemptsToGenerate <= 0
                || !TAConfig.isChestDimensionAllowed(world.provider.dimensionId)) {
            return;
        }
        TerraArtsChestDimensionSettings dimensionSettings =
                TAConfig.getChestDimensionSettings(world.provider.dimensionId);
        int actualMaxY = world.getActualHeight() - 1;
        int woodMinY = dimensionSettings == null ? TAConfig.woodChestMinY : dimensionSettings.woodMinY;
        int woodMaxY = dimensionSettings == null ? TAConfig.woodChestMaxY : dimensionSettings.woodMaxY;
        int goldMinY = dimensionSettings == null ? TAConfig.goldChestMinY : dimensionSettings.goldMinY;
        int goldMaxY = dimensionSettings == null ? TAConfig.goldChestMaxY : dimensionSettings.goldMaxY;
        if (woodMinY > woodMaxY) {
            int swap = woodMinY;
            woodMinY = woodMaxY;
            woodMaxY = swap;
        }
        if (goldMinY > goldMaxY) {
            int swap = goldMinY;
            goldMinY = goldMaxY;
            goldMaxY = swap;
        }
        woodMaxY = Math.min(woodMaxY, actualMaxY);
        goldMaxY = Math.min(goldMaxY, actualMaxY);
        // BlockTAChest also samples all four neighbors while choosing its
        // facing, so keep every generated chest one block from the border.
        int horizontalBorder = 1;
        int horizontalSpan = 16 - horizontalBorder * 2;
        for (int j = 0; j < TAConfig.attemptsToGenerate; ++j) {
            int chestTier = rollNaturalChestTier(random);
            int rarity = rollRarity(random, chestTier);
            // The chest itself is one block, but the optional 3x3 support
            // platform must stay inside this generator's chunk.  Choosing a
            // one-block interior keeps the complete platform without making
            // World.setBlock provide a neighboring chunk during generation.
            int x = chunkX * 16 + horizontalBorder + random.nextInt(horizontalSpan);
            int z = chunkZ * 16 + horizontalBorder + random.nextInt(horizontalSpan);
            boolean goldModelChest = chestTier >= 1;
            int minChestY = goldModelChest
                    ? goldMinY
                    : woodMinY;
            int maxChestY = goldModelChest
                    ? goldMaxY
                    : woodMaxY;
            if (maxChestY < minChestY) continue;
            int chestY = minChestY + random.nextInt(maxChestY - minChestY + 1);
            int supportY = chestY - 1;
            if (supportY < 0) continue;
            Block supportBlock = world.getBlock(x, supportY, z);
            Block chestSpace = world.getBlock(x, chestY, z);
            if (supportBlock == null || !supportBlock.isOpaqueCube()
                    || supportBlock.isAir((IBlockAccess)world, x, supportY, z)
                    || supportBlock == Blocks.bedrock
                    || chestSpace != null && !chestSpace.isAir((IBlockAccess)world, x, chestY, z)
                    || goldModelChest && world.canBlockSeeTheSky(x, chestY, z)) continue;
            Block chestBlock = TerrariaContent.getTerraArtsChestBlock(chestTier);
            if (chestBlock == null) continue;
            if (TAConfig.showGenerationInformation) {
                FMLLog.info(
                        "[TerraArts] Generated chest at %d,%d,%d lockTier=%d chestTier=%d",
                        x,
                        chestY,
                        z,
                        rarity,
                        chestTier);
            }
            if (TAConfig.chestsGeneratePlatform) {
                for (int dx = -1; dx <= 1; ++dx) {
                    for (int dz = -1; dz <= 1; ++dz) {
                        world.setBlock(x + dx, supportY, z + dz, Blocks.planks, 0, 2);
                    }
                }
            }
            world.setBlock(x, chestY, z, chestBlock, random.nextInt(4), 2);
            TileEntityTAChest chest = (TileEntityTAChest)world.getTileEntity(x, chestY, z);
            if (chest == null) {
                chest = TerrariaContent.createTerraMineChestTile(chestTier);
                chest.xCoord = x;
                chest.yCoord = chestY;
                chest.zCoord = z;
                world.setTileEntity(x, chestY, z, (TileEntity)chest);
            }
            // The visual chest variant and its lock/loot tier are independent
            // rolls. This lets servers tune appearance frequency separately
            // from the keys and rewards required by each chest.
            chest.rarity = rarity;
            com.voidsrift.riftflux.terraarts.TerraArtsChestNaturalTint.apply(random, chest);
            TerraArtsChestLoot.populate(random, chest, rarity);
            if (TerraArtsChestLoot.guaranteesTierItem()) {
                ItemStack artStack = TerraArtsChestLoot.chooseTerraArtsItem(random, rarity);
                if (artStack != null) {
                    chest.setInventorySlotContents(0, artStack);
                }
            }
            if (rarity < 4 && (double)random.nextFloat() < TAConfig.keyChance) {
                ItemStack keyStack = new ItemStack(ItemRegistry.key, 1, rarity + 1);
                chest.setInventorySlotContents(1, keyStack);
            }
            chest.initChest();
            chest.onPlaced();
        }
    }

    /** Selects one of the five normalized lock/loot-tier weights with one roll. */
    private static int rollRarity(Random random, int chestTier) {
        double[] weights = TAConfig.chestRarities;
        boolean[][] compatibility = TAConfig.chestLockCompatibility;
        if (weights == null || weights.length == 0
                || compatibility == null
                || chestTier < 0 || chestTier >= compatibility.length
                || compatibility[chestTier] == null) {
            return rollWeightedTier(random, weights);
        }

        boolean[] allowed = compatibility[chestTier];
        double total = 0.0D;
        int limit = Math.min(weights.length, allowed.length);
        for (int tier = 0; tier < limit; tier++) {
            if (allowed[tier] && weights[tier] > 0.0D) {
                total += weights[tier];
            }
        }
        if (total <= 0.0D || Double.isNaN(total) || Double.isInfinite(total)) {
            // Preserve an explicit compatibility row even when its selected
            // tiers have zero configured weight.  A uniform fallback keeps the
            // chest inside the user's allow-list instead of silently assigning
            // a disallowed lock tier.
            int allowedCount = 0;
            for (int tier = 0; tier < limit; tier++) {
                if (allowed[tier]) {
                    allowedCount++;
                }
            }
            if (allowedCount > 0) {
                int selected = random.nextInt(allowedCount);
                for (int tier = 0; tier < limit; tier++) {
                    if (allowed[tier] && selected-- == 0) {
                        return tier;
                    }
                }
            }
            return rollWeightedTier(random, weights);
        }

        double roll = random.nextDouble() * total;
        double cumulative = 0.0D;
        for (int tier = 0; tier < limit; tier++) {
            if (!allowed[tier] || weights[tier] <= 0.0D) {
                continue;
            }
            cumulative += weights[tier];
            if (roll < cumulative) {
                return tier;
            }
        }
        for (int tier = limit - 1; tier >= 0; tier--) {
            if (allowed[tier] && weights[tier] > 0.0D) {
                return tier;
            }
        }
        return rollWeightedTier(random, weights);
    }

    /** Selects one of the five normalized visual chest weights with one roll. */
    private static int rollNaturalChestTier(Random random) {
        return rollWeightedTier(random, TAConfig.chestNaturalSpawnWeights);
    }

    private static int rollWeightedTier(Random random, double[] weights) {
        if (weights == null || weights.length == 0) {
            return 0;
        }
        double roll = random.nextDouble();
        double cumulative = 0.0D;
        for (int tier = 0; tier < weights.length; tier++) {
            cumulative += weights[tier];
            if (roll < cumulative || tier == weights.length - 1) {
                return tier;
            }
        }
        return 0;
    }
}
