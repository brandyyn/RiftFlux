package com.voidsrift.riftflux.terramine;

import com.voidsrift.riftflux.Constants;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.entity.RiftFluxEntityRegistry;
import com.voidsrift.riftflux.riftflux;
import com.voidsrift.riftflux.util.LegacyRegistryAliasHelper;
import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.init.Items;
import net.minecraftforge.client.MinecraftForgeClient;
import cpw.mods.fml.client.registry.ClientRegistry;
import terraWorld.terraArts.Common.Tile.TileEntityTAChest;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public final class TerrariaContent {
    /** GUI id for the TerraMine chest variants (kept separate from TerraArts). */
    public static final int TERRA_MINE_CHEST_GUI_ID = 374437;

    public static Item lens;
    public static Item blackLens;
    public static Item suspiciousLookingEye;
    public static Item iceRod;
    public static Item caneOfSomaria;
    public static Item demonEyeSpawnEgg;
    public static Item destroyerSpawnEgg;
    public static Item whoopieCushion;
    public static Block magicIceBlock;
    public static Block iceRodBlock;
    public static Block somariaBlock;
    public static Block terraMushroomBlock;
    public static Block daybloomBlock;
    public static Block blinkrootBlock;
    public static Block waterleafBlock;
    public static Block deathweedBlock;
    public static Block fireblossomBlock;
    public static Block jungleSporeBlock;
    public static Block moonglowBlock;
    public static Block demonAltarBlock;
    public static Block terraMineChestBlock;
    public static Block terraMineGoldChestBlock;
    public static Block terraMineDiamondChestBlock;
    public static Block terraMineGemstoneChestBlock;
    public static Block terraMineDarknessChestBlock;

    /** Selects the TerraMine appearance for a TerraArts key/loot tier. */
    public static Block getTerraArtsChestBlock(int rarity) {
        if (!ModConfig.enableTerraModule) {
            return null;
        }
        switch (TerraMineChestLockInfo.clampTier(rarity)) {
            case 1:
                return terraMineGoldChestBlock;
            case 2:
                return terraMineDiamondChestBlock;
            case 3:
                return terraMineGemstoneChestBlock;
            case 4:
                return terraMineDarknessChestBlock;
            default:
                return terraMineChestBlock;
        }
    }

    /** Creates the correctly sized/default-tier tile for a chest variant. */
    public static TileEntityTAChest createTerraMineChestTile(int rarity) {
        switch (TerraMineChestLockInfo.clampTier(rarity)) {
            case 1:
                return new TileEntityTerraMineGoldChest();
            case 2:
                return new TileEntityTerraMineDiamondChest();
            case 3:
                return new TileEntityTerraMineGemstoneChest();
            case 4:
                return new TileEntityTerraMineDarknessChest();
            default:
                return new TileEntityTerraMineWoodChest();
        }
    }

    private static boolean preInited;
    private static boolean initialized;
    private static boolean clientInited;
    private static boolean destroyerEntitiesRegistered;
    private static boolean destroyerRenderersRegistered;

    private TerrariaContent() {
    }

    public static void preInit(FMLPreInitializationEvent event) {
        if (preInited) {
            return;
        }
        preInited = true;

        if (!ModConfig.enableTerraModule) {
            if (isDestroyerRequiredByInvasion()) {
                registerDestroyerEntities();
            }
            return;
        }

        lens = new ItemLens().setUnlocalizedName("lens");
        blackLens = new ItemBlackLens().setUnlocalizedName("black_lens");
        suspiciousLookingEye = new ItemSuspiciousLookingEye().setUnlocalizedName("suspicious_looking_eye");
        iceRod = new ItemIceRod().setUnlocalizedName("ice_rod");
        caneOfSomaria = new ItemCaneOfSomaria().setUnlocalizedName("cane_of_somaria");
        demonEyeSpawnEgg = new ItemDemonEyeSpawnEgg(0xFFFFFF, 0xB52525).setUnlocalizedName("demon_eye_spawn_egg");
        destroyerSpawnEgg = new ItemDestroyerSpawnEgg(0x4D4D4D, 0xD8B237).setUnlocalizedName("destroyer_spawn_egg");
        whoopieCushion = new ItemWhoopieCushion().setUnlocalizedName("whoopie_cushion");
        magicIceBlock = new BlockMagicIce();
        iceRodBlock = new BlockIceRodIce();
        somariaBlock = new BlockSomariaBlock();
        terraMushroomBlock = new BlockTerraPlant("terra_mushroom", "terra_mushroom", BlockTerraPlant.PlacementRule.SURFACE_ONLY);
        daybloomBlock = new BlockTerraPlant("daybloom", "daybloom", BlockTerraPlant.PlacementRule.SURFACE_ONLY);
        blinkrootBlock = new BlockTerraPlant("blinkroot", "blinkroot", BlockTerraPlant.PlacementRule.ANY_SOLID);
        waterleafBlock = new BlockTerraPlant("waterleaf", "waterleaf", BlockTerraPlant.PlacementRule.ANY_SOLID);
        deathweedBlock = new BlockTerraPlant("deathweed", "deathweed", BlockTerraPlant.PlacementRule.ANY_SOLID);
        fireblossomBlock = new BlockTerraPlant("fireblossom", "fireblossom", BlockTerraPlant.PlacementRule.ANY_SOLID);
        jungleSporeBlock = new BlockTerraPlant("jungle_spore", "jungle_spore", BlockTerraPlant.PlacementRule.ANY_SOLID);
        moonglowBlock = new BlockTerraPlant("moonglow", "moonglow", BlockTerraPlant.PlacementRule.ANY_SOLID);
        demonAltarBlock = new BlockDemonAltar();
        terraMineChestBlock = new BlockTerraMineChest(false, 0, "terramine_chest", "terramine:Chest");
        terraMineGoldChestBlock = new BlockTerraMineChest(true, 1, "terramine_gold_chest", "terramine:GoldChest");
        terraMineDiamondChestBlock = new BlockTerraMineChest(
                true, 2, "terramine_diamond_chest", "terramine:DiamondChest");
        terraMineGemstoneChestBlock = new BlockTerraMineChest(
                true, 3, "terramine_gemstone_chest", "terramine:GemChest");
        terraMineDarknessChestBlock = new BlockTerraMineChest(
                true, 4, "terramine_darkness_chest", "terramine:DarknessChest");

        GameRegistry.registerItem(lens, "lens");
        GameRegistry.registerItem(blackLens, "black_lens");
        GameRegistry.registerItem(suspiciousLookingEye, "suspicious_looking_eye");
        GameRegistry.registerItem(iceRod, "ice_rod");
        GameRegistry.registerItem(caneOfSomaria, "cane_of_somaria");
        GameRegistry.registerItem(demonEyeSpawnEgg, "demon_eye_spawn_egg");
        GameRegistry.registerItem(destroyerSpawnEgg, "destroyer_spawn_egg");
        GameRegistry.registerItem(whoopieCushion, "whoopie_cushion");
        GameRegistry.registerBlock(magicIceBlock, "magic_ice");
        GameRegistry.registerBlock(iceRodBlock, "ice_rod_block");
        GameRegistry.registerBlock(somariaBlock, "somaria_block");
        GameRegistry.registerBlock(terraMushroomBlock, "terra_mushroom");
        GameRegistry.registerBlock(daybloomBlock, "daybloom");
        GameRegistry.registerBlock(blinkrootBlock, "blinkroot");
        GameRegistry.registerBlock(waterleafBlock, "waterleaf");
        GameRegistry.registerBlock(deathweedBlock, "deathweed");
        GameRegistry.registerBlock(fireblossomBlock, "fireblossom");
        GameRegistry.registerBlock(jungleSporeBlock, "jungle_spore");
        GameRegistry.registerBlock(moonglowBlock, "moonglow");
        GameRegistry.registerBlock(demonAltarBlock, "demon_altar");
        GameRegistry.registerBlock(terraMineChestBlock, terraWorld.terraArts.Common.Block.ItemBlockTAChest.class,
                "terramine_chest");
        GameRegistry.registerBlock(terraMineGoldChestBlock, terraWorld.terraArts.Common.Block.ItemBlockTAChest.class,
                "terramine_gold_chest");
        GameRegistry.registerBlock(terraMineDiamondChestBlock, terraWorld.terraArts.Common.Block.ItemBlockTAChest.class,
                "terramine_diamond_chest");
        GameRegistry.registerBlock(terraMineGemstoneChestBlock, terraWorld.terraArts.Common.Block.ItemBlockTAChest.class,
                "terramine_gemstone_chest");
        GameRegistry.registerBlock(terraMineDarknessChestBlock, terraWorld.terraArts.Common.Block.ItemBlockTAChest.class,
                "terramine_darkness_chest");
        GameRegistry.registerTileEntity(TileEntityDemonAltar.class, Constants.MODID + ":demon_altar");
        GameRegistry.registerTileEntity(TileEntityTerraMineWoodChest.class, Constants.MODID + ":terramine_chest");
        GameRegistry.registerTileEntity(TileEntityTerraMineGoldChest.class, Constants.MODID + ":terramine_gold_chest");
        GameRegistry.registerTileEntity(
                TileEntityTerraMineDiamondChest.class, Constants.MODID + ":terramine_diamond_chest");
        GameRegistry.registerTileEntity(
                TileEntityTerraMineGemstoneChest.class, Constants.MODID + ":terramine_gemstone_chest");
        GameRegistry.registerTileEntity(
                TileEntityTerraMineDarknessChest.class, Constants.MODID + ":terramine_darkness_chest");
        iceRod.setHarvestLevel("sword", 0);
        caneOfSomaria.setHarvestLevel("sword", 0);

        registerEntities();
        registerRecipes();
    }

    public static void init(FMLInitializationEvent event) {
        if (initialized) {
            return;
        }
        initialized = true;

        if (!ModConfig.enableTerraModule) {
            return;
        }

        GameRegistry.registerWorldGenerator(new TerraPlantWorldGenerator(), 0);
    }

    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    public static void initClient() {
        if (clientInited) {
            return;
        }
        clientInited = true;

        if (!ModConfig.enableTerraModule && !isDestroyerRequiredByInvasion()) {
            return;
        }

        if (ModConfig.enableTerraModule) {
            RenderingRegistry.registerEntityRenderingHandler(EntityDemonEye.class, new RenderDemonEye(new ModelDemonEye(), 0.5F));
            RenderEyeOfCthulhu eyeRenderer = new RenderEyeOfCthulhu(new ModelEyeOfCthulhu(), 0.5F);
            RenderingRegistry.registerEntityRenderingHandler(EntityEyeOfCthulhu.class, eyeRenderer);
            FMLCommonHandler.instance().bus().register(eyeRenderer);
        }
        if (ModConfig.enableTerraModule || isDestroyerRequiredByInvasion()) {
            registerDestroyerRenderers();
        }

        if (!ModConfig.enableTerraModule) {
            return;
        }

        ResourceLocation demonAltarTexture = new ResourceLocation(Constants.MODID, "textures/models/demon_altar.png");

        ClientRegistry.bindTileEntitySpecialRenderer(
                TileEntityDemonAltar.class,
                new RenderDemonNecromancyAltar(demonAltarTexture)
        );
        ResourceLocation terraMineChestTexture = BlockTerraMineChest.getModelTextureForTier(0);
        ResourceLocation terraMineGoldChestTexture = BlockTerraMineChest.getModelTextureForTier(1);
        ResourceLocation terraMineDiamondChestTexture = BlockTerraMineChest.getModelTextureForTier(2);
        ResourceLocation terraMineGemstoneChestTexture = BlockTerraMineChest.getModelTextureForTier(3);
        ResourceLocation terraMineDarknessChestTexture = BlockTerraMineChest.getModelTextureForTier(4);
        ClientRegistry.bindTileEntitySpecialRenderer(
                TileEntityTerraMineWoodChest.class,
                new RenderTerraMineChestTileEntity(BlockTerraMineChest.getModelTextureForTier(0))
        );
        ClientRegistry.bindTileEntitySpecialRenderer(
                TileEntityTerraMineGoldChest.class,
                new RenderTerraMineChestTileEntity(BlockTerraMineChest.getModelTextureForTier(1))
        );
        ClientRegistry.bindTileEntitySpecialRenderer(
                TileEntityTerraMineDiamondChest.class,
                new RenderTerraMineChestTileEntity(BlockTerraMineChest.getModelTextureForTier(2))
        );
        ClientRegistry.bindTileEntitySpecialRenderer(
                TileEntityTerraMineGemstoneChest.class,
                new RenderTerraMineChestTileEntity(BlockTerraMineChest.getModelTextureForTier(3))
        );
        ClientRegistry.bindTileEntitySpecialRenderer(
                TileEntityTerraMineDarknessChest.class,
                new RenderTerraMineChestTileEntity(BlockTerraMineChest.getModelTextureForTier(4))
        );

        if (demonAltarBlock != null) {
            MinecraftForgeClient.registerItemRenderer(
                    Item.getItemFromBlock(demonAltarBlock),
                    new RenderTerraModelItem(demonAltarTexture, new ModelDemonAltar(), 225.0F)
            );
        }
        if (terraMineChestBlock != null) {
            MinecraftForgeClient.registerItemRenderer(
                    Item.getItemFromBlock(terraMineChestBlock),
                    new RenderTerraModelItem(terraMineChestTexture, new ModelTerraMineChest(0), 225.0F)
            );
        }
        if (terraMineGoldChestBlock != null) {
            MinecraftForgeClient.registerItemRenderer(
                    Item.getItemFromBlock(terraMineGoldChestBlock),
                    new RenderTerraModelItem(terraMineGoldChestTexture, new ModelTerraMineChest(1), 225.0F)
            );
        }
        if (terraMineDiamondChestBlock != null) {
            MinecraftForgeClient.registerItemRenderer(
                    Item.getItemFromBlock(terraMineDiamondChestBlock),
                    new RenderTerraModelItem(terraMineDiamondChestTexture, new ModelTerraMineChest(2), 225.0F)
            );
        }
        if (terraMineGemstoneChestBlock != null) {
            MinecraftForgeClient.registerItemRenderer(
                    Item.getItemFromBlock(terraMineGemstoneChestBlock),
                    new RenderTerraModelItem(terraMineGemstoneChestTexture, new ModelTerraMineChest(3), 225.0F)
            );
        }
        if (terraMineDarknessChestBlock != null) {
            MinecraftForgeClient.registerItemRenderer(
                    Item.getItemFromBlock(terraMineDarknessChestBlock),
                    new RenderTerraModelItem(terraMineDarknessChestTexture, new ModelTerraMineChest(4), 225.0F)
            );
        }
    }

    /** Keep old TerraMine names resolvable when worlds or scripts use them. */
    public static void registerLegacyAliases() {
        if (!ModConfig.enableTerraModule) {
            return;
        }
        LegacyRegistryAliasHelper.registerBlockAliases(terraMineChestBlock, "terramine:TerraChest");
        LegacyRegistryAliasHelper.registerItemAliases(Item.getItemFromBlock(terraMineChestBlock), "terramine:TerraChest");
        LegacyRegistryAliasHelper.registerBlockAliases(terraMineGoldChestBlock, "terramine:GoldenChest");
        LegacyRegistryAliasHelper.registerItemAliases(Item.getItemFromBlock(terraMineGoldChestBlock), "terramine:GoldenChest");
        LegacyRegistryAliasHelper.registerBlockAliases(terraMineDiamondChestBlock, "terramine:DiamondChest");
        LegacyRegistryAliasHelper.registerItemAliases(Item.getItemFromBlock(terraMineDiamondChestBlock), "terramine:DiamondChest");
        LegacyRegistryAliasHelper.registerBlockAliases(terraMineGemstoneChestBlock, "terramine:GemChest");
        LegacyRegistryAliasHelper.registerItemAliases(Item.getItemFromBlock(terraMineGemstoneChestBlock), "terramine:GemChest");
        LegacyRegistryAliasHelper.registerBlockAliases(terraMineDarknessChestBlock, "terramine:DarknessChest");
        LegacyRegistryAliasHelper.registerItemAliases(Item.getItemFromBlock(terraMineDarknessChestBlock), "terramine:DarknessChest");
    }

    public static Block resolveLegacyBlockAlias(String fullName) {
        if (!ModConfig.enableTerraModule || !isTerraMineName(fullName)) {
            return null;
        }
        String key = fullName.substring(fullName.indexOf(':') + 1);
        if ("TerraChest".equalsIgnoreCase(key) || "terramine_chest".equalsIgnoreCase(key)) {
            return terraMineChestBlock;
        }
        if ("GoldenChest".equalsIgnoreCase(key) || "terramine_gold_chest".equalsIgnoreCase(key)) {
            return terraMineGoldChestBlock;
        }
        if ("DiamondChest".equalsIgnoreCase(key) || "terramine_diamond_chest".equalsIgnoreCase(key)) {
            return terraMineDiamondChestBlock;
        }
        if ("GemChest".equalsIgnoreCase(key) || "GemstoneChest".equalsIgnoreCase(key)
                || "terramine_gemstone_chest".equalsIgnoreCase(key)) {
            return terraMineGemstoneChestBlock;
        }
        if ("DarknessChest".equalsIgnoreCase(key) || "terramine_darkness_chest".equalsIgnoreCase(key)) {
            return terraMineDarknessChestBlock;
        }
        return null;
    }

    public static Item resolveLegacyItemAlias(String fullName) {
        Block block = resolveLegacyBlockAlias(fullName);
        return block == null ? null : Item.getItemFromBlock(block);
    }

    private static boolean isTerraMineName(String fullName) {
        return fullName != null
                && fullName.regionMatches(true, 0, "terramine:", 0, "terramine:".length());
    }

    private static void registerEntities() {
        RiftFluxEntityRegistry.registerModEntity(EntityDemonEye.class, "DemonEye", riftflux.instance, 80, 3, true);
        RiftFluxEntityRegistry.registerModEntity(EntityEyeOfCthulhu.class, "EyeOfCthulhu", riftflux.instance, 128, 3, true);
        registerDestroyerEntities();
    }

    private static void registerDestroyerEntities() {
        if (destroyerEntitiesRegistered) {
            return;
        }
        destroyerEntitiesRegistered = true;
        RiftFluxEntityRegistry.registerModEntity(EntityDestroyerHead.class, "DestroyerHead", riftflux.instance, 160, 3, true);
        RiftFluxEntityRegistry.registerModEntity(EntityDestroyerBody.class, "DestroyerBody", riftflux.instance, 160, 3, true);
        RiftFluxEntityRegistry.registerModEntity(EntityDestroyerProbe.class, "DestroyerProbe", riftflux.instance, 96, 3, true);
        RiftFluxEntityRegistry.registerModEntity(EntityDestroyerLaser.class, "DestroyerLaser", riftflux.instance, 96, 10, true);
    }

    @cpw.mods.fml.relauncher.SideOnly(cpw.mods.fml.relauncher.Side.CLIENT)
    private static void registerDestroyerRenderers() {
        if (destroyerRenderersRegistered) {
            return;
        }
        destroyerRenderersRegistered = true;
        RenderingRegistry.registerEntityRenderingHandler(EntityDestroyerBase.class, new RenderDestroyerSegment(new ModelDestroyer(true), 2.0F));
        RenderingRegistry.registerEntityRenderingHandler(EntityDestroyerProbe.class, new RenderDestroyerSegment(new ModelDestroyer(false), 1.5F));
        RenderingRegistry.registerEntityRenderingHandler(EntityDestroyerLaser.class, new RenderDestroyerLaser());
    }

    private static boolean isDestroyerRequiredByInvasion() {
        return ModConfig.enableInvasionModule && ModConfig.invasionFinalWaveEnabled;
    }

    private static void registerRecipes() {
        GameRegistry.addShapelessRecipe(
                new ItemStack(suspiciousLookingEye, 1),
                new ItemStack(Items.ender_eye, 1),
                new ItemStack(lens, 1),
                new ItemStack(lens, 1),
                new ItemStack(lens, 1),
                new ItemStack(lens, 1),
                new ItemStack(lens, 1),
                new ItemStack(lens, 1)
        );
    }

    public static int getIceRodLifetimeTicks() {
        return Math.max(1, Math.round(ModConfig.iceRodBlockLifetimeSeconds * 20.0F));
    }

    public static int getSomariaBlockLifetimeTicks() {
        return Math.max(1, Math.round(ModConfig.caneOfSomariaBlockLifetimeSeconds * 20.0F));
    }

    // Parsed on first drop (other mods' items are registered by then) and re-parsed only when the
    // config array instance changes, so a config reload is still picked up.
    private static String[] eyeDropSource;
    private static EyeDrop[] eyeDrops;
    private static String[] destroyerDropSource;
    private static EyeDrop[] destroyerDrops;

    public static void dropConfiguredEyeLoot(Entity source, Random rand) {
        if (source == null || source.worldObj == null || source.worldObj.isRemote) {
            return;
        }
        String[] config = ModConfig.eyeOfCthulhuDrops;
        if (eyeDrops == null || eyeDropSource != config) {
            eyeDrops = parseEyeDrops(config);
            eyeDropSource = config;
        }
        dropAll(source, rand, eyeDrops);
    }

    public static void dropConfiguredDestroyerLoot(Entity source, Random rand) {
        if (source == null || source.worldObj == null || source.worldObj.isRemote) {
            return;
        }
        String[] config = ModConfig.destroyerDrops;
        if (destroyerDrops == null || destroyerDropSource != config) {
            destroyerDrops = parseEyeDrops(config);
            destroyerDropSource = config;
        }
        dropAll(source, rand, destroyerDrops);
    }

    private static void dropAll(Entity source, Random rand, EyeDrop[] drops) {
        for (EyeDrop drop : drops) {
            if (rand.nextFloat() <= drop.chance) {
                dropStack(source, drop.stack.copy());
            }
        }
    }

    private static void dropStack(Entity source, ItemStack stack) {
        if (stack == null || stack.stackSize <= 0) {
            return;
        }
        while (stack.stackSize > 0) {
            int size = Math.min(stack.stackSize, stack.getMaxStackSize());
            ItemStack piece = stack.splitStack(size);
            if (piece != null && piece.stackSize > 0) {
                source.entityDropItem(piece, 0.0F);
            }
        }
    }

    private static EyeDrop[] parseEyeDrops(String[] entries) {
        List<EyeDrop> out = new ArrayList<EyeDrop>();
        if (entries == null || entries.length == 0) {
            return new EyeDrop[0];
        }

        for (String rawEntry : entries) {
            if (rawEntry == null) {
                continue;
            }

            String entry = rawEntry.trim();
            if (entry.isEmpty()) {
                continue;
            }

            String itemPart = entry;
            String chancePart = null;
            int pipe = entry.indexOf('|');
            if (pipe >= 0) {
                itemPart = entry.substring(0, pipe).trim();
                chancePart = entry.substring(pipe + 1).trim();
            }

            float chance = parseChance(chancePart, 1.0F);
            if (chance <= 0.0F) {
                continue;
            }

            int count = 1;
            int meta = 0;

            int star = itemPart.indexOf('*');
            if (star >= 0) {
                count = parseInt(itemPart.substring(star + 1), 1);
                itemPart = itemPart.substring(0, star).trim();
            }

            int at = com.voidsrift.riftflux.util.ConfigItemId.metadataSeparator(itemPart);
            if (at >= 0) {
                meta = parseInt(itemPart.substring(at + 1), 0);
                itemPart = itemPart.substring(0, at).trim();
            }

            String[] id = itemPart.split(":", 2);
            if (id.length != 2) {
                continue;
            }

            String modid = id[0].toLowerCase(Locale.ROOT);
            String name = id[1];
            Item item = GameRegistry.findItem(modid, name);
            if (item == null) {
                Object registryObj = Item.itemRegistry.getObject(itemPart);
                if (registryObj instanceof Item) {
                    item = (Item) registryObj;
                }
            }
            if (item == null) {
                continue;
            }

            ItemStack stack = new ItemStack(item, Math.max(1, count), Math.max(0, meta));
            out.add(new EyeDrop(stack, chance));
        }

        return out.toArray(new EyeDrop[0]);
    }

    private static float parseChance(String value, float fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        try {
            float chance = Float.parseFloat(value.trim());
            if (chance > 1.0F) {
                chance /= 100.0F;
            }
            if (chance < 0.0F) {
                chance = 0.0F;
            }
            if (chance > 1.0F) {
                chance = 1.0F;
            }
            return chance;
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static int parseInt(String value, int fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static final class EyeDrop {
        private final ItemStack stack;
        private final float chance;

        private EyeDrop(ItemStack stack, float chance) {
            this.stack = stack;
            this.chance = chance;
        }
    }
}
