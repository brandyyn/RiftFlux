package com.voidsrift.riftflux.occultwhispers;

import cpw.mods.fml.common.IWorldGenerator;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockCrops;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemSeeds;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.common.BiomeDictionary;

final class OccultBotanicals {
    private static final String TEXTURE = "riftflux:occultwhispers/";
    private static final String PREFIX = "riftflux.occultwhispers.";

    private OccultBotanicals() {}

    static Item[] register() {
        Item mortar = new Item() {
            @Override
            public boolean doesContainerItemLeaveCraftingGrid(ItemStack stack) {
                return false;
            }
        }.setUnlocalizedName(PREFIX + "mortar_pestle").setTextureName(TEXTURE + "mortar_pestle")
                .setCreativeTab(CreativeTabs.tabTools).setMaxStackSize(1);
        mortar.setContainerItem(mortar);
        GameRegistry.registerItem(mortar, "occultwhispers_mortar_pestle");
        GameRegistry.addRecipe(new ItemStack(mortar), "S", "F", "B", 'S', Items.stick, 'F', Items.flint, 'B', Items.bowl);

        String[] ids = {"indian_pipe", "corpse_flower", "hemlock", "spurge", "buxus", "black_forest_lichen",
                "white_dittany", "cholla", "mucorales", "goats_foot", "narcflower", "worm_wood"};
        String[] outputs = {"patchouli_oil", "caraway_fume", "hemlock_root", "cypress_extract", "buxus_salve",
                "grounded_black_haw", "helonias_extract", "earth_smoke", "oxe_eye_oil", "runed_goats_foot", "narcissus"};
        int[] effects = {1, 3, 4, 6, 7, 8, 9, 10, 11, 13, 14, 18};
        Item[] reagents = new Item[25];
        Block[] plants = new Block[ids.length];
        for (int i = 0; i < ids.length; i++) {
            Block plant = new WildHerb().setBlockName(PREFIX + ids[i]).setBlockTextureName(TEXTURE + ids[i])
                    .setCreativeTab(CreativeTabs.tabDecorations);
            GameRegistry.registerBlock(plant, HerbItem.class, "occultwhispers_" + ids[i]);
            plants[i] = plant;
            int effect = effects[i];
            if (i >= outputs.length) {
                reagents[effect] = Item.getItemFromBlock(plant);
            } else {
                Item result = reagent(outputs[i], outputs[i], effect);
                reagents[effect] = result;
                if (effect == 13) {
                    Block chalk = GameRegistry.findBlock("riftflux", "occultwhispers_chalk_mark");
                    GameRegistry.addShapelessRecipe(new ItemStack(result), plant, chalk);
                } else {
                    GameRegistry.addShapelessRecipe(new ItemStack(result), plant, mortar);
                }
            }
        }
        reagents[2] = reagent("neroli", "neroli", 2);
        GameRegistry.addShapelessRecipe(new ItemStack(reagents[2]), Items.apple, Items.glass_bottle, mortar);
        reagents[15] = crop("sage", "itemsage", "sageseeds", mortar, Items.apple, 15);
        reagents[16] = crop("eye_of_christ", "itemeye_of_christ", "eye_of_christseeds", mortar, Items.wheat_seeds, 16);
        reagents[17] = crop("mugwort", "mugwort", "mugwortseeds", mortar, Items.nether_wart, 17);
        GameRegistry.registerWorldGenerator(new HerbPatches(plants), 2);
        return reagents;
    }

    static Item reagent(String name, String texture, int effect) {
        Item item = new Item() {
            @Override @SideOnly(Side.CLIENT)
            public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
                lines.add(StatCollector.translateToLocalFormatted("tooltip.riftflux.occultwhispers.urn_reagent",
                        OccultUrns.effectName(effect)));
            }
        }.setUnlocalizedName(PREFIX + name).setTextureName(TEXTURE + texture).setCreativeTab(CreativeTabs.tabMaterials);
        GameRegistry.registerItem(item, "occultwhispers_" + name);
        return item;
    }

    private static Item crop(String name, String texture, String seedTexture, Item mortar, Item base, int effect) {
        HerbCrop crop = new HerbCrop(name);
        GameRegistry.registerBlock(crop, null, "occultwhispers_" + name + "_crop");
        crop.seeds = new ItemSeeds(crop, Blocks.farmland).setUnlocalizedName(PREFIX + name + "_seeds")
                .setTextureName(TEXTURE + seedTexture).setCreativeTab(CreativeTabs.tabMaterials);
        crop.product = reagent(name, texture, effect);
        GameRegistry.registerItem(crop.seeds, "occultwhispers_" + name + "_seeds");
        GameRegistry.addShapelessRecipe(new ItemStack(crop.seeds), mortar, base);
        return crop.product;
    }

    private static final class WildHerb extends BlockBush {
        WildHerb() {
            setTickRandomly(false);
            setStepSound(soundTypeGrass);
        }

        @Override
        protected boolean canPlaceBlockOn(Block support) {
            return support == Blocks.grass || support == Blocks.dirt || support == Blocks.sand
                    || support == Blocks.stone || support == Blocks.mycelium;
        }
    }

    public static final class HerbItem extends ItemBlock {
        public HerbItem(Block block) { super(block); }

        @Override @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.herb"));
        }
    }

    private static final class HerbCrop extends BlockCrops {
        private final String name;
        private Item seeds;
        private Item product;
        @SideOnly(Side.CLIENT)
        private IIcon[] stages;

        HerbCrop(String name) {
            this.name = name;
            setBlockName(PREFIX + name + "_crop");
        }

        @Override protected Item func_149866_i() { return seeds; }
        @Override protected Item func_149865_P() { return product; }

        @Override @SideOnly(Side.CLIENT)
        public void registerBlockIcons(IIconRegister icons) {
            stages = new IIcon[3];
            for (int i = 0; i < stages.length; i++) {
                stages[i] = icons.registerIcon(TEXTURE + "block" + name + "_stage_" + i);
            }
        }

        @Override @SideOnly(Side.CLIENT)
        public IIcon getIcon(int side, int growth) {
            return stages[Math.max(0, Math.min(2, (growth * 3) >> 3))];
        }
    }

    private static final class HerbPatches implements IWorldGenerator {
        private static final int[] WOODS = {0, 2, 4, 5, 6, 8, 9, 10, 11};
        private static final int[] MARSH = {0, 1, 2, 3, 8, 10, 11};
        private static final int[] DRY = {2, 6, 7, 9, 11};
        private static final int[] OPEN = {2, 3, 4, 6, 9, 10, 11};
        private final Block[] plants;
        private final int[][] habitats = new int[BiomeGenBase.getBiomeGenArray().length][];

        HerbPatches(Block[] plants) {
            this.plants = plants;
        }

        @Override
        public void generate(Random random, int chunkX, int chunkZ, World world,
                IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
            if (world.provider.dimensionId != 0 || random.nextInt(5) != 0) return;
            int ox = (chunkX << 4) + 4;
            int oz = (chunkZ << 4) + 4;
            BiomeGenBase biome = world.getBiomeGenForCoords(ox, oz);
            int[] available = habitats[biome.biomeID];
            if (available == null) {
                available = BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.SWAMP) ? MARSH
                        : BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.FOREST) ? WOODS
                        : BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.DRY) ? DRY : OPEN;
                habitats[biome.biomeID] = available;
            }
            Block herb = plants[available[random.nextInt(available.length)]];
            for (int i = 0; i < 4; i++) {
                int x = ox + random.nextInt(8), z = oz + random.nextInt(8);
                int y = world.getTopSolidOrLiquidBlock(x, z);
                if (y > 0 && world.isAirBlock(x, y, z) && herb.canPlaceBlockAt(world, x, y, z)) {
                    world.setBlock(x, y, z, herb, 0, 2);
                }
            }
        }
    }
}
