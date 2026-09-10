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
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.common.ChestGenHooks;
import terraWorld.terraArts.API.TAApi;
import terraWorld.terraArts.Common.Registry.ItemRegistry;
import terraWorld.terraArts.Common.Tile.TileEntityTAChest;
import terraWorld.terraArts.Utils.TAConfig;
import com.voidsrift.riftflux.terramine.TileEntityTerraMineGoldChest;
import com.voidsrift.riftflux.terramine.TileEntityTerraMineWoodChest;
import com.voidsrift.riftflux.terramine.TerrariaContent;
import com.voidsrift.riftflux.terraarts.TerraArtsChestDimensionSettings;

public class TAWorldGen
implements IWorldGenerator {
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
        if (world == null || world.provider == null
                || !TAConfig.isChestDimensionAllowed(world.provider.dimensionId)) {
            return;
        }
        TerraArtsChestDimensionSettings dimensionSettings =
                TAConfig.getChestDimensionSettings(world.provider.dimensionId);
        for (int j = 0; j < TAConfig.attemptsToGenerate; ++j) {
            int rarity = 0;
            float floatRarity = random.nextFloat();
            if ((double)floatRarity > TAConfig.chestRarities[0]) {
                rarity = 0;
            }
            if ((double)floatRarity <= TAConfig.chestRarities[0] && (double)floatRarity > TAConfig.chestRarities[1]) {
                rarity = 1;
            }
            if ((double)floatRarity <= TAConfig.chestRarities[1] && (double)floatRarity > TAConfig.chestRarities[2]) {
                rarity = 2;
            }
            if ((double)floatRarity <= TAConfig.chestRarities[2] && (double)floatRarity > TAConfig.chestRarities[3]) {
                rarity = 3;
            }
            if ((double)floatRarity <= TAConfig.chestRarities[3]) {
                rarity = 4;
            }
            int x = chunkX * 16 + random.nextInt(16);
            int z = chunkZ * 16 + random.nextInt(16);
            boolean goldChest = rarity >= 3;
            int minChestY = goldChest
                    ? (dimensionSettings == null ? TAConfig.goldChestMinY : dimensionSettings.goldMinY)
                    : (dimensionSettings == null ? TAConfig.woodChestMinY : dimensionSettings.woodMinY);
            int maxChestY = goldChest
                    ? (dimensionSettings == null ? TAConfig.goldChestMaxY : dimensionSettings.goldMaxY)
                    : (dimensionSettings == null ? TAConfig.woodChestMaxY : dimensionSettings.woodMaxY);
            if (minChestY > maxChestY) {
                int swap = minChestY;
                minChestY = maxChestY;
                maxChestY = swap;
            }
            maxChestY = Math.min(maxChestY, world.getActualHeight() - 1);
            if (maxChestY < minChestY) continue;
            int chestY = minChestY + random.nextInt(maxChestY - minChestY + 1);
            int supportY = chestY - 1;
            Block supportBlock = world.getBlock(x, supportY, z);
            Block chestSpace = world.getBlock(x, chestY, z);
            if (supportY < 0 || supportBlock == null || !supportBlock.isOpaqueCube()
                    || supportBlock.isAir((IBlockAccess)world, x, supportY, z)
                    || supportBlock == Blocks.bedrock
                    || chestSpace != null && !chestSpace.isAir((IBlockAccess)world, x, chestY, z)
                    || goldChest && world.canBlockSeeTheSky(x, chestY, z)) continue;
            Block chestBlock = TerrariaContent.getTerraArtsChestBlock(rarity);
            if (chestBlock == null) continue;
            if (TAConfig.showGenerationInformation) {
                FMLLog.info("[TerraArts] Generated chest at %d,%d,%d rarity=%d roll=%f", x, chestY, z, rarity, floatRarity);
            }
            if (TAConfig.chestsGeneratePlatform) {
                for (int dx = -1; dx <= 1; ++dx) {
                    for (int dz = -1; dz <= 1; ++dz) {
                        world.setBlock(x + dx, supportY, z + dz, Blocks.planks, 0, 3);
                    }
                }
            }
            world.setBlock(x, chestY, z, chestBlock, random.nextInt(4), 2);
            TileEntityTAChest chest = (TileEntityTAChest)world.getTileEntity(x, chestY, z);
            if (chest == null) {
                chest = goldChest ? new TileEntityTerraMineGoldChest() : new TileEntityTerraMineWoodChest();
                chest.xCoord = x;
                chest.yCoord = chestY;
                chest.zCoord = z;
                world.setTileEntity(x, chestY, z, (TileEntity)chest);
            }
            // The five TerraArts loot tiers remain unchanged even though the
            // visual block is now one of TerraMine's two chest variants.
            chest.rarity = rarity;
            Item artID = TAApi.rarityLists[rarity].get(random.nextInt(TAApi.rarityLists[rarity].size()));
            ItemStack artStack = new ItemStack(artID, 1, 0);
            ChestGenHooks info = ChestGenHooks.getInfo((String)"dungeonChest");
            WeightedRandomChestContent.generateChestContents((Random)random, (WeightedRandomChestContent[])info.getItems(random), (IInventory)chest, (int)info.getCount(random));
            chest.setInventorySlotContents(0, artStack);
            if (rarity < 4 && (double)random.nextFloat() < TAConfig.keyChance) {
                ItemStack keyStack = new ItemStack(ItemRegistry.key, 1, rarity + 1);
                chest.setInventorySlotContents(1, keyStack);
            }
            chest.initChest();
            chest.onPlaced();
        }
    }
}
