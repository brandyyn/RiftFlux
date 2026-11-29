package com.voidsrift.riftflux.occultwhispers;


import java.util.List;

import com.voidsrift.riftflux.riftflux;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.util.StatCollector;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.common.MinecraftForge;

public final class OccultWhispersContent {
    static final Item NETHER_STAR_FRAGMENT = new Item() {
        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.fragment"));
        }
    }.setUnlocalizedName("riftflux.occultwhispers.nether_star_fragment")
            .setTextureName("riftflux:occultwhispers/netherstarfragment")
            .setCreativeTab(CreativeTabs.tabMaterials);

    private OccultWhispersContent() {}

    public static void register() {
        OccultModelBlock.registerTile();
        Item plate = ForgeHammer.register();
        OccultSteam.register(plate);
        OccultMunichMagic.register(OccultSteamGear.register(plate));
        OccultRoboForge.register(plate);
        GameRegistry.registerItem(NETHER_STAR_FRAGMENT, "occultwhispers_nether_star_fragment");
        GameRegistry.addShapelessRecipe(new ItemStack(NETHER_STAR_FRAGMENT, 4), Items.nether_star);
        GameRegistry.addShapelessRecipe(new ItemStack(Items.nether_star),
                NETHER_STAR_FRAGMENT, NETHER_STAR_FRAGMENT, NETHER_STAR_FRAGMENT, NETHER_STAR_FRAGMENT);
        BaphometStatue baphomet = new BaphometStatue();
        registerCult(new PoseidonStatue(baphomet), Items.fish);
        registerCult(new GaiaStatue(baphomet), Blocks.obsidian);
        registerCult(new MolochStatue(), Items.blaze_rod);
        registerCult(new OccultHadesLich.Shrine(), Items.skull);
        AmunRaStatue amunRa = AmunRaStatue.create(OccultSteam.ironCapsule);
        registerCult(amunRa, Items.clock);
        Item gaiaChalk = OccultGaiaChalk.register(amunRa.gypsum(), baphomet.chalkMark());
        GaiaSickle.register(baphomet, amunRa.gypsum());
        OccultWarGear.register();
        registerCult(new ThorStatue(), Items.diamond_sword);
        registerCult(new BoreasStatue(baphomet), Blocks.snow);
        GameRegistry.addShapelessRecipe(new ItemStack(GameRegistry.findItem("riftflux", "occultwhispers_ice_catalyst")),
                Items.flint, gaiaChalk, Items.wooden_axe);
        GameRegistry.addShapelessRecipe(new ItemStack(GameRegistry.findItem("riftflux", "occultwhispers_ice_rod")),
                Items.flint, gaiaChalk, Items.iron_hoe);
        CultStatue cernunnos = new OccultGhostStag.Shrine();
        registerCult(cernunnos, Blocks.sapling);
        OccultSamhain.register(cernunnos, baphomet);
        Item wax = new Item().setUnlocalizedName("riftflux.occultwhispers.wax")
                .setTextureName("riftflux:occultwhispers/wax").setCreativeTab(CreativeTabs.tabMaterials);
        GameRegistry.registerItem(wax, "occultwhispers_wax");
        for (Item ingredient : new Item[]{Items.porkchop, Items.beef, Items.chicken}) {
            GameRegistry.addShapelessRecipe(new ItemStack(wax, 3), ingredient);
        }
        TritonTrident.register(wax);
        OccultSeaRites.register();
        CultStatue zeus = ZeusStatue.create(wax, baphomet);
        registerStatue(zeus);
        GameRegistry.addRecipe(new ItemStack(zeus), " F ", "FSF", " S ", 'S', Blocks.stonebrick, 'F', Items.feather);

        registerStatue(baphomet);
        OccultCultCatalysts.register(baphomet);
        OccultKnifeRites.register(baphomet);
        CernunnosTorc.register();
        OccultFairyContent.register();
        OccultWildFae.register();
        OccultUrns.register();
        GameRegistry.addShapelessRecipe(new ItemStack(GameRegistry.findItem("riftflux", "occultwhispers_runed_goats_foot")),
                gaiaChalk, GameRegistry.findBlock("riftflux", "occultwhispers_goats_foot"));
        OccultAttire.registerRobe();
        OccultLegacyItems.register();
        OccultSoullessOmens.register();
        OccultLegacyBlocks.register();
        OccultLegacyCreatures.register();
        OccultGhostStag.register();
        addLoot(ChestGenHooks.STRONGHOLD_LIBRARY, new ItemStack(baphomet), 15);
        addLoot(ChestGenHooks.DUNGEON_CHEST, new ItemStack(baphomet), 10);
        addLoot(ChestGenHooks.PYRAMID_DESERT_CHEST, new ItemStack(baphomet), 10);
        Picatrix.register();
        VeleTome.register();
        WarpSeer.register();
        VowBook.register();
        WaystoneParchment.register();
        HadesCrook.register(baphomet);
        OccultTaglock.register();
        MeditationMat.register();
        OccultMunich.register(AbrahamicAltar.register(baphomet, wax), wax);
        OccultSatanism.register(wax);
        Item dullGem = OccultMaterials.register();
        SolarAnkh.register(baphomet, dullGem);
        OccultHadesLich.register(dullGem);
        if (OccultWhispersConfig.underworldEnabled) {
            OccultUnderworld.register();
        }
        OccultEntityRegistry.registerModEntity(OccultFrog.class, "occultwhispers.frog", riftflux.instance, 80, 3, true);
        OccultEntityRegistry.registerModEntity(OccultLizard.class, "occultwhispers.lizard", riftflux.instance, 80, 3, true);
        OccultEntityRegistry.registerModEntity(OccultFish.class, "occultwhispers.fish", riftflux.instance, 80, 3, true);
        OccultEntityRegistry.registerModEntity(OccultShark.class, "occultwhispers.shark", riftflux.instance, 80, 3, true);
        OccultEntityRegistry.registerModEntity(OccultOwl.class, "occultwhispers.owl", riftflux.instance, 80, 3, true);
        OccultEntityRegistry.registerModEntity(OccultImp.class, "occultwhispers.imp", riftflux.instance, 80, 3, true);
        OccultEntityRegistry.registerModEntity(OccultRainCloud.class, "occultwhispers.rain_cloud",
                riftflux.instance, 64, 20, false);
        OccultEntityRegistry.registerModEntity(OccultFrostField.class, "occultwhispers.frost_field",
                riftflux.instance, 64, 20, false);
        OccultWhispersPlayerData.Events events = new OccultWhispersPlayerData.Events();
        OccultEntityRegistry.ensureOverridesUsed();
        MinecraftForge.EVENT_BUS.register(events);
        FMLCommonHandler.instance().bus().register(events);
        GaiaOreRite.Events oreRite = new GaiaOreRite.Events();
        MinecraftForge.EVENT_BUS.register(oreRite);
        FMLCommonHandler.instance().bus().register(oreRite);
    }

    public static void loadComplete() {
        OccultStatueRewards.load();
    }

    @SideOnly(Side.CLIENT)
    public static void registerClient() {
        com.voidsrift.riftflux.occultwhispers.client.RenderOccultDecorations.register();
        com.voidsrift.riftflux.occultwhispers.client.RenderOccultProps.register();
        OccultMunich.registerClient();
        TritonTrident.registerClient();
        cpw.mods.fml.client.registry.RenderingRegistry.registerEntityRenderingHandler(OccultSmokeBomb.class,
                new net.minecraft.client.renderer.entity.RenderSnowball(AmunRaStatue.smokeBomb));
        cpw.mods.fml.client.registry.RenderingRegistry.registerEntityRenderingHandler(ThorStatue.DraughtProjectile.class,
                new net.minecraft.client.renderer.entity.RenderSnowball(ThorStatue.DRAUGHT));
        cpw.mods.fml.client.registry.RenderingRegistry.registerEntityRenderingHandler(OccultDemonFireball.class,
                new net.minecraft.client.renderer.entity.RenderSnowball(Items.fire_charge));
        cpw.mods.fml.client.registry.RenderingRegistry.registerEntityRenderingHandler(OccultUrnProjectile.class,
                new net.minecraft.client.renderer.entity.RenderSnowball(OccultUrns.bloodUrn));
        cpw.mods.fml.client.registry.RenderingRegistry.registerEntityRenderingHandler(OccultSailingStone.class,
                new net.minecraft.client.renderer.entity.RenderFallingBlock());
    }

    private static void registerCult(CultStatue statue, Object focus) {
        registerStatue(statue);
        GameRegistry.addRecipe(new ItemStack(statue), " S ", "SFS", 'S', Blocks.stone, 'F', focus);
    }

    private static void registerStatue(CultStatue statue) {
        GameRegistry.registerBlock(statue, StatueItem.class, "occultwhispers_" + statue.id + "_statue");
    }

    static void addLoot(String category, ItemStack stack, int weight) {
        ChestGenHooks.addItem(category, new WeightedRandomChestContent(stack, 1, 1, weight));
    }

    public static final class StatueItem extends ItemBlock {
        private final CultStatue statue;

        public StatueItem(Block block) {
            super(block);
            statue = (CultStatue) block;
        }

        @Override
        @SideOnly(Side.CLIENT)
        public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
            String hint = "tooltip.riftflux.occultwhispers." + statue.id + ".tribute";
            if (!"baphomet".equals(statue.id)) {
                lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.cult_join"));
            }
            if (StatCollector.canTranslate(hint)) {
                lines.add(StatCollector.translateToLocal(hint));
            }
            if (statue instanceof PoseidonStatue) {
                lines.add(StatCollector.translateToLocalFormatted("tooltip.riftflux.occultwhispers.poseidon.rain",
                        PoseidonStatue.RAIN_FAITH_REQUIRED, PoseidonStatue.RAIN_FAITH_COST));
                lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.poseidon.cloud"));
            } else if (statue instanceof ZeusStatue) {
                lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.zeus.cloud"));
            } else if (statue instanceof ThorStatue) {
                lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.thor.rite"));
            } else if (statue instanceof OccultHadesLich.Shrine) {
                lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.hades.lich"));
                lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.hades.lich_materials"));
            } else if (statue instanceof OccultGhostStag.Shrine) {
                lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.cernunnos.stag"));
            }
        }
    }
}
