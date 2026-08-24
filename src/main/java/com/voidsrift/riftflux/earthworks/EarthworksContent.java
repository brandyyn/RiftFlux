package com.voidsrift.riftflux.earthworks;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

public final class EarthworksContent {
    public static final String ORIGINAL_NAMESPACE = "earthworks";
    public static final String[] WOOD_VARIANTS = {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak"};
    public static final String[] PATTERN_VARIANTS = {
            "arrow0", "arrow1", "arrow2", "arrow3",
            "barndoor0", "barndoor1", "barndoor2", "barndoor3",
            "barndoor4", "barndoor5", "barndoor6", "barndoor7",
            "bottom_l", "bottom", "bottom_r", "left",
            "parallel_hor", "parallel_vert", "right", "slash_back", "slash",
            "square", "square_x", "top_l", "top", "top_r",
            "triangle0", "triangle1", "triangle2", "triangle3",
            "xbottom", "xdoor0", "xdoor1", "xdoor2", "xdoor3",
            "xleft", "x", "xright", "xtop"
    };
    public static final int[] ROTATION_TARGETS = {
            2, 0, 3, 1,
            8, 6, 5, 11, 4, 10, 9, 7,
            14, 18, 24, 13, 17, 16, 24, 20, 19,
            22, 36, 12, 15, 23, 28, 26, 29, 27,
            37, 34, 33, 32, 31, 30, 21, 38, 35
    };

    public static final CreativeTabs CREATIVE_TAB = new CreativeTabs("earthworks") {
        @Override
        public Item getTabIconItem() {
            return Item.getItemFromBlock(getBlock("block_wattle"));
        }
    };

    private static final Map<String, Block> BLOCKS = new LinkedHashMap<String, Block>();
    private static final Map<String, Item> ITEMS = new LinkedHashMap<String, Item>();
    private static final EarthworksBlockTypes.PatternBlock[] DAUB_PATTERNS =
            new EarthworksBlockTypes.PatternBlock[PATTERN_VARIANTS.length];
    private static final EarthworksBlockTypes.PatternBlock[] PLASTER_PATTERNS =
            new EarthworksBlockTypes.PatternBlock[PATTERN_VARIANTS.length];

    private static boolean preInited;
    private static boolean initialized;
    private static boolean clientInitialized;

    private EarthworksContent() {
    }

    public static boolean isEnabled() {
        return ModConfig.enableEarthworksModule;
    }

    public static void preInit(FMLPreInitializationEvent event) {
        if (preInited) {
            return;
        }
        preInited = true;
        if (!isEnabled()) {
            return;
        }

        registerBlocks();
        registerItems();
        GameRegistry.registerWorldGenerator(new EarthworksWorldGenerator(), 3);
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        if (!isEnabled()) {
            return;
        }

        registerOreDictionary();
        GameRegistry.addSmelting(getItem("item_chalk"), new ItemStack(getItem("item_quicklime")), 0.1F);
        GameRegistry.addSmelting(getBlock("block_chalk"), new ItemStack(getItem("item_quicklime"), 4), 0.1F);
        EarthworksRecipeLoader.registerRecipes();
        FMLCommonHandler.instance().bus().register(new EarthworksCraftingHandler());
    }

    public static void initClient() {
        if (clientInitialized) {
            return;
        }
        clientInitialized = true;
        if (!isEnabled()) {
            return;
        }
        // 1.7.10 uses icon registration rather than 1.12 model loaders.
    }

    public static Block getBlock(String name) {
        return BLOCKS.get(name);
    }

    public static Item getItem(String name) {
        return ITEMS.get(name);
    }

    public static Block getPatternBlock(boolean daub, int id) {
        return (daub ? DAUB_PATTERNS : PLASTER_PATTERNS)[id];
    }

    public static boolean isGabion(Block block) {
        return block == getBlock("block_gabion_gravel")
                || block == getBlock("block_gabion_sand")
                || block == getBlock("block_gabion_dirt")
                || block == getBlock("block_gabion_falling_gravel")
                || block == getBlock("block_gabion_falling_sand")
                || block == getBlock("block_gabion_falling_dirt");
    }

    public static Item resolveOriginalItem(String name) {
        Item item = ITEMS.get(name);
        if (item != null) {
            return item;
        }
        Block block = BLOCKS.get(name);
        return block == null ? null : Item.getItemFromBlock(block);
    }

    private static void registerBlocks() {
        registerBlock("block_adobe", new EarthworksBlockTypes.TexturedBlock(
                "block_adobe", Material.rock, 2.0F, 3.3F, Block.soundTypeStone, icon("adobe0")));
        registerBlock("block_chalk", new EarthworksBlockTypes.ChalkBlock("block_chalk", icon("chalk")));
        registerBlock("block_cinder", new EarthworksBlockTypes.TexturedBlock(
                "block_cinder", Material.rock, 1.5F, 5.83F, Block.soundTypeStone, icon("cinder")));
        registerBlock("block_cob", new EarthworksBlockTypes.TexturedBlock(
                "block_cob", Material.ground, 1.0F, 3.0F, Block.soundTypeGrass, icon("block_cob")));
        registerBlock("block_concrete", new EarthworksBlockTypes.TexturedBlock(
                "block_concrete", Material.rock, 2.0F, 10.0F, Block.soundTypeStone, icon("concrete")));
        registerBlock("block_cordwood", new EarthworksBlockTypes.FacingBlock(
                "block_cordwood", Material.rock, 1.5F, 2.83F, Block.soundTypeStone, icon("cordwood0")));
        registerBlock("block_dry_stone", new EarthworksBlockTypes.TexturedBlock(
                "block_dry_stone", Material.rock, 2.0F, 1333.3F, Block.soundTypeStone, icon("block_dry_stone")));

        EarthworksBlockTypes.GabionBlock gabionGravel = new EarthworksBlockTypes.GabionBlock(
                "block_gabion_gravel", 0, icon("gabion_side"), icon("gabion_top_gravel"));
        EarthworksBlockTypes.GabionBlock gabionSand = new EarthworksBlockTypes.GabionBlock(
                "block_gabion_sand", 1, icon("gabion_side"), icon("gabion_top_sand"));
        EarthworksBlockTypes.GabionBlock gabionDirt = new EarthworksBlockTypes.GabionBlock(
                "block_gabion_dirt", 2, icon("gabion_side"), icon("gabion_top_dirt"));
        registerBlock("block_gabion_gravel", gabionGravel);
        registerBlock("block_gabion_sand", gabionSand);
        registerBlock("block_gabion_dirt", gabionDirt);
        EarthworksBlockTypes.GabionFallingBlock fallingGravel = new EarthworksBlockTypes.GabionFallingBlock(
                "block_gabion_falling_gravel", gabionGravel, icon("gabion_side"), icon("gabion_top_gravel"));
        EarthworksBlockTypes.GabionFallingBlock fallingSand = new EarthworksBlockTypes.GabionFallingBlock(
                "block_gabion_falling_sand", gabionSand, icon("gabion_side"), icon("gabion_top_sand"));
        EarthworksBlockTypes.GabionFallingBlock fallingDirt = new EarthworksBlockTypes.GabionFallingBlock(
                "block_gabion_falling_dirt", gabionDirt, icon("gabion_side"), icon("gabion_top_dirt"));
        registerHiddenBlock("block_gabion_falling_gravel", fallingGravel);
        registerHiddenBlock("block_gabion_falling_sand", fallingSand);
        registerHiddenBlock("block_gabion_falling_dirt", fallingDirt);
        gabionGravel.setFallingBlock(fallingGravel);
        gabionSand.setFallingBlock(fallingSand);
        gabionDirt.setFallingBlock(fallingDirt);

        registerBlock("block_mud", new EarthworksBlockTypes.MudBlock("block_mud", icon("block_mud")));
        registerHiddenBlock("block_mud_bottom", new EarthworksBlockTypes.MudBottomBlock("block_mud_bottom", icon("block_mud")));
        registerBlock("block_plaster", new EarthworksBlockTypes.TexturedBlock(
                "block_plaster", Material.rock, 2.0F, 7.5F, Block.soundTypeStone, icon("plaster")));
        registerBlock("block_rammed_earth", new EarthworksBlockTypes.TexturedBlock(
                "block_rammed_earth", Material.ground, 2.0F, 10.0F, Block.soundTypeStone, icon("block_rammed_earth")));
        registerBlock("block_slate", new EarthworksBlockTypes.TexturedBlock(
                "block_slate", Material.rock, 1.5F, 10.0F, Block.soundTypeStone, icon("block_slate")));
        registerBlock("block_slate_green", new EarthworksBlockTypes.TexturedBlock(
                "block_slate_green", Material.rock, 1.5F, 10.0F, Block.soundTypeStone, icon("slate_green")));
        registerBlock("block_slate_purple", new EarthworksBlockTypes.TexturedBlock(
                "block_slate_purple", Material.rock, 1.5F, 10.0F, Block.soundTypeStone, icon("slate_purple")));
        registerBlock("block_slate_slab", new EarthworksBlockTypes.TexturedBlock(
                "block_slate_slab", Material.rock, 1.5F, 10.0F, Block.soundTypeStone, icon("slate_slab")));
        registerBlock("block_slate_slab_green", new EarthworksBlockTypes.TexturedBlock(
                "block_slate_slab_green", Material.rock, 1.5F, 10.0F, Block.soundTypeStone, icon("slate_slab_green")));
        registerBlock("block_slate_slab_purple", new EarthworksBlockTypes.TexturedBlock(
                "block_slate_slab_purple", Material.rock, 1.5F, 10.0F, Block.soundTypeStone, icon("slate_slab_purple")));
        registerBlock("block_slate_shingle", new EarthworksBlockTypes.FacingBlock(
                "block_slate_shingle", Material.rock, 1.2F, 10.0F, Block.soundTypeStone, icon("slate_shingle")));
        registerBlock("block_slate_shingle_verte", new EarthworksBlockTypes.FacingBlock(
                "block_slate_shingle_verte", Material.rock, 1.2F, 10.0F, Block.soundTypeStone, icon("slate_shingle_green")));
        registerBlock("block_slate_shingle_purple", new EarthworksBlockTypes.FacingBlock(
                "block_slate_shingle_purple", Material.rock, 1.2F, 10.0F, Block.soundTypeStone, icon("slate_shingle_purple")));
        registerBlock("block_slate_tile", new EarthworksBlockTypes.TexturedBlock(
                "block_slate_tile", Material.rock, 1.2F, 10.0F, Block.soundTypeStone, icon("slate_tile0")));
        registerBlock("block_slate_tile_verte", new EarthworksBlockTypes.TexturedBlock(
                "block_slate_tile_verte", Material.rock, 1.2F, 10.0F, Block.soundTypeStone, icon("slate_tile_green")));
        registerBlock("block_slate_tile_purple", new EarthworksBlockTypes.TexturedBlock(
                "block_slate_tile_purple", Material.rock, 1.2F, 10.0F, Block.soundTypeStone, icon("slate_tile_purple")));

        Block[] timbers = new Block[WOOD_VARIANTS.length];
        String[] timberIcons = {"timber_oak", "timber_spruce", "timber_birch", "timber_jungle", "timber_acacia", "timber_big_oak"};
        String[] timberTopIcons = {"interior_oak", "interior_spruce", "interior_birch", "interior_jungle", "interior_acacia", "interior_dark_oak"};
        for (int i = 0; i < WOOD_VARIANTS.length; i++) {
            String name = i == 0 ? "block_timber" : "block_timber_" + WOOD_VARIANTS[i];
            timbers[i] = registerBlock(name, new EarthworksBlockTypes.RotatedBlock(
                    name, Material.wood, 2.0F, 3.33F, Block.soundTypeWood,
                    icon(timberIcons[i]), icon(timberTopIcons[i])));
        }

        registerBlock("block_wattle", new EarthworksBlockTypes.TexturedBlock(
                "block_wattle", Material.rock, 1.5F, 8.33F, Block.soundTypeStone, icon("daub_cob/daub_cob0")));
        registerBlock("block_wicker", new EarthworksBlockTypes.TexturedBlock(
                "block_wicker", Material.wood, 0.8F, 1.0F, Block.soundTypeCloth, icon("block_wicker")));
        registerBlock("block_wood_shingle", new EarthworksBlockTypes.MetadataTextureBlock(
                "block_wood_shingle", Material.wood, 2.0F, 3.33F, Block.soundTypeWood,
                icon("shingle_oak"), icon("shingle_spruce"), icon("shingle_birch"),
                icon("shingle_jungle"), icon("shingle_acacia"), icon("shingle_dark_oak")),
                EarthworksItems.MetadataBlockItem.class);

        if (!Loader.isModLoaded("quark") || ModConfig.earthworksPersistentPlanks) {
            registerBlock("block_planks_vert", new EarthworksBlockTypes.MetadataTextureBlock(
                    "block_planks_vert", Material.wood, 2.0F, 3.33F, Block.soundTypeWood,
                    icon("planks_vert/oak/planks_vert_oak"), icon("planks_vert/planks_vert_spruce"),
                    icon("planks_vert/planks_vert_birch"), icon("planks_vert/planks_vert_jungle"),
                    icon("planks_vert/planks_vert_acacia"), icon("planks_vert/planks_vert_dark_oak")),
                    EarthworksItems.MetadataBlockItem.class);
            OreDictionary.registerOre("plankWood", getBlock("block_planks_vert"));
        }

        registerFences();
        registerSlabs(timbers);
        registerStairs(timbers);
        registerWalls(timbers);
        registerPatterns();

        if (ModConfig.earthworksQuark) {
            registerBlock("block_reed", new EarthworksBlockTypes.TexturedBlock(
                    "block_reed", Material.plants, 0.8F, 1.0F, Block.soundTypeCloth, icon("block_reed")));
            registerBlock("block_thatch", new EarthworksBlockTypes.RotatedBlock(
                    "block_thatch", Material.plants, 0.8F, 1.0F, Block.soundTypeCloth,
                    icon("thatch0"), icon("thatch_top")));
            registerSlab("slab_reed", getBlock("block_reed"), icon("block_reed"));
            registerSlab("slab_thatch", getBlock("block_thatch"), icon("thatch0"));
            registerStair("stair_reed", getBlock("block_reed"), icon("block_reed"));
            registerStair("stair_thatch", getBlock("block_thatch"), icon("thatch0"));
            registerWall("wall_reed", getBlock("block_reed"));
            registerWall("wall_thatch", getBlock("block_thatch"));
        }
    }

    private static void registerItems() {
        registerItem("item_adobe", new EarthworksItems.SimpleItem("item_adobe", itemIcon("adobe")));
        registerItem("item_cob", new EarthworksItems.SimpleItem("item_cob", itemIcon("item_cob")));
        registerItem("item_lime_plaster", new EarthworksItems.SimpleItem("item_lime_plaster", itemIcon("lime_plaster")));
        registerItem("item_mud", new EarthworksItems.SimpleItem("item_mud", itemIcon("item_mud")));
        registerItem("item_chalk", new EarthworksItems.SimpleItem("item_chalk", itemIcon("chalk")));
        registerItem("item_quicklime", new EarthworksItems.SimpleItem("item_quicklime", itemIcon("quicklime")));
        registerItem("item_slaked_lime", new EarthworksItems.SimpleItem("item_slaked_lime", itemIcon("slaked_lime")));
        registerItem("item_timber", new EarthworksItems.SimpleItem("item_timber", itemIcon("timber")));
        registerTool("tool_square", "square", "tool_square", 60);
        registerTool("tool_hand_axe", "hand_axe", "tool_handaxe", 132);
        registerTool("tool_adz", "adz", "tool_adz", 251);
        registerTool("tool_compass", "compass", "tool_compass", 251);
        registerTool("tool_froe", "froe", "tool_froe", 251);
        registerTool("tool_hand_planer", "hand_planer", "tool_planer", 251);
        registerTool("tool_level", "level", "tool_level", 33);
        registerTool("tool_saw", "saw", "tool_saw", 1562);
        registerTool("tool_wood_hammer", "wood_hammer", "wood_hammer", 60);
        registerTool("tool_stone_hammer", "stone_hammer", "stone_hammer", 132);
        registerTool("tool_iron_hammer", "iron_hammer", "iron_hammer", 251);
        registerTool("tool_gold_hammer", "gold_hammer", "gold_hammer", 33);
        registerTool("tool_diamond_hammer", "diamond_hammer", "diamond_hammer", 1562);
        if (ModConfig.earthworksBetterWithMods) {
            registerItem("item_dirt", new EarthworksItems.SimpleItem("item_dirt", itemIcon("item_dirt")));
            registerItem("item_sand", new EarthworksItems.SimpleItem("item_sand", itemIcon("sand")));
        }
    }

    private static void registerFences() {
        for (int i = 0; i < WOOD_VARIANTS.length; i++) {
            String name = "fence_planks_vert_" + WOOD_VARIANTS[i];
            String texture = i == 0
                    ? icon("planks_vert/oak/planks_vert_oak")
                    : icon("planks_vert/planks_vert_" + WOOD_VARIANTS[i]);
            registerBlock(name, new EarthworksBlockTypes.FenceBlock(name, texture));
        }
    }

    private static void registerSlabs(Block[] timbers) {
        registerSlab("slab_adobe", getBlock("block_adobe"), icon("adobe0"));
        registerSlab("slab_chalk", getBlock("block_chalk"), icon("chalk"));
        registerSlab("slab_cinder", getBlock("block_cinder"), icon("cinder"));
        registerSlab("slab_cob", getBlock("block_cob"), icon("block_cob"));
        registerSlab("slab_concrete", getBlock("block_concrete"), icon("concrete"));
        registerSlab("slab_cordwood", getBlock("block_cordwood"), icon("cordwood0"));
        registerSlab("slab_dry_stone", getBlock("block_dry_stone"), icon("block_dry_stone"));
        registerSlab("slab_gabion_gravel", getBlock("block_gabion_gravel"), icon("gabion_side"));
        registerSlab("slab_gabion_sand", getBlock("block_gabion_sand"), icon("gabion_side"));
        registerSlab("slab_gabion_dirt", getBlock("block_gabion_dirt"), icon("gabion_side"));
        registerSlab("slab_mud", getBlock("block_mud"), icon("block_mud"));
        for (int i = 0; i < WOOD_VARIANTS.length; i++) {
            registerSlab("slab_planks_vert_" + WOOD_VARIANTS[i], getBlock("block_planks_vert"),
                    i == 0 ? icon("planks_vert/oak/planks_vert_oak") : icon("planks_vert/planks_vert_" + WOOD_VARIANTS[i]));
        }
        registerSlab("slab_plaster", getBlock("block_plaster"), icon("plaster"));
        registerSlab("slab_rammed_earth", getBlock("block_rammed_earth"), icon("block_rammed_earth"));
        registerSlab("slab_slate", getBlock("block_slate"), icon("block_slate"));
        registerSlab("slab_slate_green", getBlock("block_slate_green"), icon("slate_green"));
        registerSlab("slab_slate_purple", getBlock("block_slate_purple"), icon("slate_purple"));
        registerSlab("slab_slate_slab", getBlock("block_slate_slab"), icon("slate_slab"));
        registerSlab("slab_slate_slab_green", getBlock("block_slate_slab_green"), icon("slate_slab_green"));
        registerSlab("slab_slate_slab_purple", getBlock("block_slate_slab_purple"), icon("slate_slab_purple"));
        registerSlab("slab_slate_shingle", getBlock("block_slate_shingle"), icon("slate_shingle"));
        registerSlab("slab_slate_shingle_verte", getBlock("block_slate_shingle_verte"), icon("slate_shingle_green"));
        registerSlab("slab_slate_shingle_purple", getBlock("block_slate_shingle_purple"), icon("slate_shingle_purple"));
        registerSlab("slab_slate_tile", getBlock("block_slate_tile"), icon("slate_tile0"));
        registerSlab("slab_slate_tile_verte", getBlock("block_slate_tile_verte"), icon("slate_tile_green"));
        registerSlab("slab_slate_tile_purple", getBlock("block_slate_tile_purple"), icon("slate_tile_purple"));
        registerSlab("slab_timber", timbers[0], icon("timber_oak"));
        for (int i = 1; i < WOOD_VARIANTS.length; i++) {
            registerSlab("slab_timber_" + WOOD_VARIANTS[i], timbers[i], icon("timber_" + (i == 5 ? "big_oak" : WOOD_VARIANTS[i])));
        }
        registerSlab("slab_wattle", getBlock("block_wattle"), icon("daub_cob/daub_cob0"));
        registerSlab("slab_wicker", getBlock("block_wicker"), icon("block_wicker"));
        for (String variant : WOOD_VARIANTS) {
            registerSlab("slab_wood_shingle_" + variant, getBlock("block_wood_shingle"), icon("shingle_" + variant));
        }
    }

    private static void registerStairs(Block[] timbers) {
        registerStair("stair_adobe", getBlock("block_adobe"), icon("adobe0"));
        registerStair("stair_chalk", getBlock("block_chalk"), icon("chalk"));
        registerStair("stair_cinder", getBlock("block_cinder"), icon("cinder"));
        registerStair("stair_cob", getBlock("block_cob"), icon("block_cob"));
        registerStair("stair_concrete", getBlock("block_concrete"), icon("concrete"));
        registerStair("stair_cordwood", getBlock("block_cordwood"), icon("cordwood0"));
        registerStair("stair_dry_stone", getBlock("block_dry_stone"), icon("block_dry_stone"));
        registerStair("stair_gabion_gravel", getBlock("block_gabion_gravel"), icon("gabion_side"));
        registerStair("stair_gabion_sand", getBlock("block_gabion_sand"), icon("gabion_side"));
        registerStair("stair_gabion_dirt", getBlock("block_gabion_dirt"), icon("gabion_side"));
        registerStair("stair_mud", getBlock("block_mud"), icon("block_mud"));
        for (String variant : WOOD_VARIANTS) {
            registerStair("stair_planks_vert_" + variant, getBlock("block_planks_vert"),
                    variant.equals("oak") ? icon("planks_vert/oak/planks_vert_oak") : icon("planks_vert/planks_vert_" + variant));
        }
        registerStair("stair_plaster", getBlock("block_plaster"), icon("plaster"));
        registerStair("stair_rammed_earth", getBlock("block_rammed_earth"), icon("block_rammed_earth"));
        registerStair("stair_slate", getBlock("block_slate"), icon("block_slate"));
        registerStair("stair_slate_green", getBlock("block_slate_green"), icon("slate_green"));
        registerStair("stair_slate_purple", getBlock("block_slate_purple"), icon("slate_purple"));
        registerStair("stair_slate_slab", getBlock("block_slate_slab"), icon("slate_slab"));
        registerStair("stair_slate_slab_green", getBlock("block_slate_slab_green"), icon("slate_slab_green"));
        registerStair("stair_slate_slab_purple", getBlock("block_slate_slab_purple"), icon("slate_slab_purple"));
        registerStair("stair_slate_shingle", getBlock("block_slate_shingle"), icon("slate_shingle"));
        registerStair("stair_slate_shingle_verte", getBlock("block_slate_shingle_verte"), icon("slate_shingle_green"));
        registerStair("stair_slate_shingle_purple", getBlock("block_slate_shingle_purple"), icon("slate_shingle_purple"));
        registerStair("stair_slate_tile", getBlock("block_slate_tile"), icon("slate_tile0"));
        registerStair("stair_slate_tile_verte", getBlock("block_slate_tile_verte"), icon("slate_tile_green"));
        registerStair("stair_slate_tile_purple", getBlock("block_slate_tile_purple"), icon("slate_tile_purple"));
        registerStair("stair_timber", timbers[0], icon("timber_oak"));
        for (int i = 1; i < WOOD_VARIANTS.length; i++) {
            registerStair("stair_timber_" + WOOD_VARIANTS[i], timbers[i], icon("timber_" + (i == 5 ? "big_oak" : WOOD_VARIANTS[i])));
        }
        registerStair("stair_wattle", getBlock("block_wattle"), icon("daub_cob/daub_cob0"));
        registerStair("stair_wicker", getBlock("block_wicker"), icon("block_wicker"));
        for (String variant : WOOD_VARIANTS) {
            registerStair("stair_wood_shingle_" + variant, getBlock("block_wood_shingle"), icon("shingle_" + variant));
        }
    }

    private static void registerWalls(Block[] timbers) {
        registerWall("wall_adobe", getBlock("block_adobe"));
        registerWall("wall_chalk", getBlock("block_chalk"));
        registerWall("wall_cinder", getBlock("block_cinder"));
        registerWall("wall_cob", getBlock("block_cob"));
        registerWall("wall_concrete", getBlock("block_concrete"));
        registerWall("wall_cordwood", getBlock("block_cordwood"));
        registerWall("wall_dry_stone", getBlock("block_dry_stone"));
        registerWall("wall_gabion_gravel", getBlock("block_gabion_gravel"));
        registerWall("wall_gabion_sand", getBlock("block_gabion_sand"));
        registerWall("wall_gabion_dirt", getBlock("block_gabion_dirt"));
        registerWall("wall_mud", getBlock("block_mud"));
        registerWall("wall_plaster", getBlock("block_plaster"));
        registerWall("wall_rammed_earth", getBlock("block_rammed_earth"));
        registerWall("wall_slate", getBlock("block_slate"));
        registerWall("wall_slate_green", getBlock("block_slate_green"));
        registerWall("wall_slate_purple", getBlock("block_slate_purple"));
        registerWall("wall_slate_slab", getBlock("block_slate_slab"));
        registerWall("wall_slate_slab_green", getBlock("block_slate_slab_green"));
        registerWall("wall_slate_slab_purple", getBlock("block_slate_slab_purple"));
        registerWall("wall_slate_shingle", getBlock("block_slate_shingle"));
        registerWall("wall_slate_shingle_verte", getBlock("block_slate_shingle_verte"));
        registerWall("wall_slate_shingle_purple", getBlock("block_slate_shingle_purple"));
        registerWall("wall_slate_tile", getBlock("block_slate_tile"));
        registerWall("wall_slate_tile_verte", getBlock("block_slate_tile_verte"));
        registerWall("wall_slate_tile_purple", getBlock("block_slate_tile_purple"));
        registerWall("wall_timber", timbers[0]);
        for (int i = 1; i < WOOD_VARIANTS.length; i++) {
            registerWall("wall_timber_" + WOOD_VARIANTS[i], timbers[i]);
        }
        registerWall("wall_wattle", getBlock("block_wattle"));
        registerWall("wall_wicker", getBlock("block_wicker"));
        for (String variant : WOOD_VARIANTS) {
            registerWall("wall_wood_shingle_" + variant, getBlock("block_wood_shingle"));
        }
    }

    private static void registerPatterns() {
        String[] tooltip = {
                "Bottom Left Framed Arrow", "Top Left Framed Arrow", "Bottom Right Framed Arrow", "Top Right Framed Arrow",
                "Lower Left Barndoor", "Left Sideways Barndoor", "Right Sideways Barndoor", "Upper Left Barndoor",
                "Lower Right Barndoor", "Left Sideways Barndoor", "Right Sideways Barndoor", "Upper Right Barndoor",
                "Bottom Left Framed", "Bottom Framed", "Bottom Right Framed", "Left Framed",
                "Parallel Horizontals", "Parallel Verticals", "Right Framed", "\\ Diagonal", "/ Diagonal",
                "Square Framed", "Square Framed X", "Top Left Framed", "Top Framed", "Top Right Framed",
                "Bottom Left Triangle", "Top Left Triangle", "Bottom Right Triangle", "Top Right Triangle",
                "Bottomless Framed", "Lower X Framed Barndoor", "Right Sideways X Framed Barndoor",
                "Left Sideways X Framed Barndoor", "Upper X Framed Barndoor", "Left-less Framed", "Frame-less X",
                "Right-less Framed", "Topless Framed"
        };
        for (int i = 0; i < PATTERN_VARIANTS.length; i++) {
            String variant = PATTERN_VARIANTS[i];
            EarthworksBlockTypes.PatternBlock daub = new EarthworksBlockTypes.PatternBlock(
                    "daub_cob_" + variant, true, i, tooltip[i], 1.5F, 10.0F,
                    icon("daub_cob/daub_cob_" + variant));
            EarthworksBlockTypes.PatternBlock plaster = new EarthworksBlockTypes.PatternBlock(
                    "plaster_" + variant, false, i, tooltip[i], 3.0F, 7.5F,
                    icon("plaster/plaster_" + variant));
            DAUB_PATTERNS[i] = daub;
            PLASTER_PATTERNS[i] = plaster;
            registerBlock("daub_cob_" + variant, daub, EarthworksItems.PatternItemBlock.class);
            registerBlock("plaster_" + variant, plaster, EarthworksItems.PatternItemBlock.class);
        }
    }

    private static void registerSlab(String name, Block modelBlock, String iconName) {
        if (modelBlock == null) {
            modelBlock = getBlock("block_adobe");
        }
        EarthworksBlockTypes.SlabBlock slab = new EarthworksBlockTypes.SlabBlock(name, modelBlock, iconName);
        EarthworksBlockTypes.DoubleSlabBlock doubleSlab = new EarthworksBlockTypes.DoubleSlabBlock(
                "double" + name, slab, iconName);
        registerHiddenBlock(name, slab);
        registerHiddenBlock("double" + name, doubleSlab);
        EarthworksItems.SlabItem item = new EarthworksItems.SlabItem(slab, doubleSlab);
        registerItem("item" + name, item);
    }

    private static void registerStair(String name, Block modelBlock, String iconName) {
        if (modelBlock == null) {
            modelBlock = getBlock("block_adobe");
        }
        registerBlock(name, new EarthworksBlockTypes.StairBlock(name, modelBlock, iconName));
    }

    private static void registerWall(String name, Block modelBlock) {
        registerBlock(name, new EarthworksBlockTypes.WallBlock(name, modelBlock));
    }

    private static Block registerBlock(String name, Block block) {
        return registerBlock(name, block, null);
    }

    private static Block registerBlock(String name, Block block, Class<? extends ItemBlock> itemBlockClass) {
        if (itemBlockClass == null) {
            GameRegistry.registerBlock(block, name);
        } else {
            GameRegistry.registerBlock(block, itemBlockClass, name);
        }
        BLOCKS.put(name, block);
        return block;
    }

    private static Block registerHiddenBlock(String name, Block block) {
        GameRegistry.registerBlock(block, (Class<? extends ItemBlock>) null, name);
        BLOCKS.put(name, block);
        return block;
    }

    private static Item registerItem(String name, Item item) {
        GameRegistry.registerItem(item, name);
        ITEMS.put(name, item);
        return item;
    }

    private static Item registerTool(String registryName, String itemName, String iconName, int durability) {
        return registerItem(registryName, new EarthworksItems.ToolItem(itemName, itemIcon(iconName), durability));
    }

    private static void registerOreDictionary() {
        if (ModConfig.earthworksBetterWithMods) {
            OreDictionary.registerOre("pileDirt", getItem("item_dirt"));
            OreDictionary.registerOre("pileSand", getItem("item_sand"));
        }
        for (String variant : WOOD_VARIANTS) {
            String blockName = variant.equals("oak") ? "block_timber" : "block_timber_" + variant;
            OreDictionary.registerOre("logTimber", getBlock(blockName));
        }
        OreDictionary.registerOre("materialBinding", Items.paper);
        OreDictionary.registerOre("materialBinding", Items.reeds);
        OreDictionary.registerOre("materialBinding", Items.string);
        OreDictionary.registerOre("materialBinding", Items.wheat);
        OreDictionary.registerOre("materialBinding", Blocks.cactus);
        OreDictionary.registerOre("materialBinding", Blocks.deadbush);
        OreDictionary.registerOre("materialBinding", Blocks.double_plant);
        OreDictionary.registerOre("materialBinding", Blocks.leaves);
        OreDictionary.registerOre("materialBinding", Blocks.leaves2);
        OreDictionary.registerOre("materialBinding", Blocks.sapling);
        OreDictionary.registerOre("materialBinding", Blocks.tallgrass);
        OreDictionary.registerOre("materialBinding", Blocks.web);
        OreDictionary.registerOre("materialBinding", Blocks.vine);
    }

    private static String icon(String path) {
        // 1.7.10's block TextureMap already prefixes textures/blocks.
        return ORIGINAL_NAMESPACE + ":" + path;
    }

    private static String itemIcon(String path) {
        // 1.7.10's item TextureMap already prefixes textures/items.
        return ORIGINAL_NAMESPACE + ":" + path;
    }

    private static final class EarthworksCraftingHandler {
        @SubscribeEvent
        public void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
            if (event.crafting == null
                    || event.crafting.getItem() != Item.getItemFromBlock(getBlock("block_wood_shingle"))) {
                return;
            }
            for (int slot = 0; slot < event.craftMatrix.getSizeInventory(); slot++) {
                ItemStack ingredient = event.craftMatrix.getStackInSlot(slot);
                if (ingredient != null && ingredient.getItem() == Items.flint) {
                    // 1.12's shapeless_return recipe returns the complete flint stack.
                    // 1.7.10 has no IRecipe remainder API, so restore the one item vanilla removes.
                    ingredient.stackSize++;
                }
            }
        }
    }
}
