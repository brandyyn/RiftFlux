package com.voidsrift.riftflux.occultwhispers;

import cpw.mods.fml.common.IWorldGenerator;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.feature.WorldGenMinable;
import net.minecraftforge.common.ChestGenHooks;

final class OccultMaterials {
    private OccultMaterials() {}

    static Item register() {
        Item gem = registerMaterial("dull_gem", "dull_gem");
        Block ore = new Block(Material.rock) {
            @Override @SideOnly(Side.CLIENT)
            public void registerBlockIcons(net.minecraft.client.renderer.texture.IIconRegister icons) {
                blockIcon = com.voidsrift.riftflux.occultwhispers.client.DullGemOreSprite.register(icons, getTextureName());
            }

            @Override
            public Item getItemDropped(int metadata, Random random, int fortune) {
                return gem;
            }
        }.setBlockName("riftflux.occultwhispers.dull_gem_ore")
                .setBlockTextureName("riftflux:occultwhispers/dull_gem_ore")
                .setCreativeTab(CreativeTabs.tabBlock).setHardness(5.0F).setResistance(5.0F);
        ore.setHarvestLevel("pickaxe", 3);
        GameRegistry.registerBlock(ore, "occultwhispers_dull_gem_ore");
        GameRegistry.registerWorldGenerator(new DullGemVeins(ore), 1);

        Item prana = new PranaPocket();
        GameRegistry.registerItem(prana, "occultwhispers_prana_pocket");
        addLoot(prana, ChestGenHooks.VILLAGE_BLACKSMITH, 25);
        addLoot(prana, ChestGenHooks.STRONGHOLD_LIBRARY, 80);
        addLoot(prana, ChestGenHooks.DUNGEON_CHEST, 23);
        addLoot(prana, ChestGenHooks.PYRAMID_DESERT_CHEST, 40);
        addLoot(prana, ChestGenHooks.PYRAMID_JUNGLE_CHEST, 50);

        Item diamond = registerMaterial("stockholm_diamond", "stockholm_diamond");
        Item emerald = registerMaterial("stockholm_emerald", "stockholm_emerald");
        Item exchange = new StockholmParchment(gem, diamond, emerald);
        GameRegistry.registerItem(exchange, "occultwhispers_stockholm_parchment");
        addLoot(exchange, ChestGenHooks.STRONGHOLD_LIBRARY, 40);
        addLoot(exchange, ChestGenHooks.PYRAMID_DESERT_CHEST, 15);
        return gem;
    }

    private static Item registerMaterial(String name, String icon) {
        Item item = new Item().setUnlocalizedName("riftflux.occultwhispers." + name)
                .setTextureName("riftflux:occultwhispers/" + icon).setCreativeTab(CreativeTabs.tabMaterials);
        GameRegistry.registerItem(item, "occultwhispers_" + name);
        return item;
    }

    private static void addLoot(Item item, String category, int weight) {
        OccultWhispersContent.addLoot(category, new ItemStack(item), weight);
    }

    private static final class DullGemVeins implements IWorldGenerator {
        private final WorldGenMinable[] generators = new WorldGenMinable[4];

        DullGemVeins(Block ore) {
            for (int index = 0; index < generators.length; index++) {
                generators[index] = new WorldGenMinable(ore, index + 2, Blocks.netherrack);
            }
        }

        @Override
        public void generate(Random random, int chunkX, int chunkZ, World world,
                IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
            if (world.provider.dimensionId != -1) {
                return;
            }
            int originX = chunkX << 4;
            int originZ = chunkZ << 4;
            for (int attempt = 0; attempt < 6; attempt++) {
                // WorldGenMinable adds eight to each horizontal coordinate. Keep its five-block veins inside this chunk.
                int x = originX + random.nextInt(12) - 6;
                int y = 12 + random.nextInt(78);
                int z = originZ + random.nextInt(12) - 6;
                generators[random.nextInt(generators.length)].generate(world, random, x, y, z);
            }
        }
    }

    private static final class PranaPocket extends Item {
        PranaPocket() {
            setUnlocalizedName("riftflux.occultwhispers.prana_pocket");
            setTextureName("riftflux:occultwhispers/pranapock");
            setCreativeTab(CreativeTabs.tabMaterials);
        }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            if (!world.isRemote) {
                OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
                data.increaseMaximumMana(player, 2);
                CultStatue.tell(player, "meditation.mana", data.maximumMana(player));
                if (!player.capabilities.isCreativeMode) --stack.stackSize;
            }
            return stack;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.prana_pocket"));
        }
    }

    private static final class StockholmParchment extends Item {
        private final Item gem;
        private final Item diamond;
        private final Item emerald;

        StockholmParchment(Item gem, Item diamond, Item emerald) {
            this.gem = gem;
            this.diamond = diamond;
            this.emerald = emerald;
            setUnlocalizedName("riftflux.occultwhispers.stockholm_parchment");
            setTextureName("riftflux:occultwhispers/tfspellpagebase");
            setCreativeTab(CreativeTabs.tabTools);
            setMaxStackSize(1);
        }

        @Override
        public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
            if (!world.isRemote) {
                if (player.inventory.hasItem(gem) && player.inventory.hasItem(Items.dye)) {
                    player.inventory.consumeInventoryItem(gem);
                    player.inventory.consumeInventoryItem(Items.dye);
                    give(player, diamond);
                    give(player, emerald);
                    world.playSoundAtEntity(player, "mob.zombie.remedy", 1.0F, 1.0F);
                } else {
                    CultStatue.tell(player, "stockholm_parchment.ingredients");
                }
            }
            return stack;
        }

        private static void give(EntityPlayer player, Item item) {
            ItemStack output = new ItemStack(item);
            if (!player.inventory.addItemStackToInventory(output)) {
                player.dropPlayerItemWithRandomChoice(output, false);
            }
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.stockholm_parchment"));
        }
    }
}
