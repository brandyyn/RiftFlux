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
import terraWorld.terraArts.Common.Registry.BlockRegistry;
import terraWorld.terraArts.Common.Registry.ItemRegistry;
import terraWorld.terraArts.Common.Tile.TileEntityTAChest;
import terraWorld.terraArts.Utils.TAConfig;

public class TAWorldGen
implements IWorldGenerator {
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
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
            int y = random.nextInt(128) + 6;
            if (world.getBlock(x, y, z) == null || !world.getBlock(x, y, z).isOpaqueCube() || world.getBlock(x, y, z).isAir((IBlockAccess)world, x, y, z) || world.getBlock(x, y, z) == Blocks.bedrock || world.getBlock(x, y + 1, z) != null && !world.getBlock(x, y + 1, z).isAir((IBlockAccess)world, x, y + 1, z)) continue;
            if (TAConfig.showGenerationInformation) {
                FMLLog.info("[TerraArts] Generated chest at %d,%d,%d rarity=%d roll=%f", x, y, z, rarity, floatRarity);
            }
            if (TAConfig.chestsGeneratePlatform) {
                for (int dx = -1; dx <= 1; ++dx) {
                    for (int dz = -1; dz <= 1; ++dz) {
                        world.setBlock(x + dx, y, z + dz, Blocks.planks, 0, 3);
                    }
                }
            }
            world.setBlock(x, y + 1, z, BlockRegistry.chests[rarity], random.nextInt(4), 2);
            TileEntityTAChest chest = (TileEntityTAChest)world.getTileEntity(x, y + 1, z);
            if (chest == null) {
                chest = new TileEntityTAChest();
                chest.xCoord = x;
                chest.yCoord = y + 1;
                chest.zCoord = z;
                world.setTileEntity(x, y + 1, z, (TileEntity)chest);
            }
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
