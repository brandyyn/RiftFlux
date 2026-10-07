package com.voidsrift.riftflux;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import com.gtnewhorizon.gtnhmixins.ILateMixinLoader;
import com.gtnewhorizon.gtnhmixins.LateMixin;
import cpw.mods.fml.relauncher.FMLLaunchHandler;
import cpw.mods.fml.relauncher.Side;
import com.voidsrift.riftflux.compat.BattlegearCompat;

@LateMixin
public class RFLateMixins implements ILateMixinLoader {

    @Override
    public String getMixinConfig() {
        return "mixins." + Constants.MODID + ".late.json";
    }

    @Override
    public List<String> getMixins(Set<String> loadedMods) {
        List<String> mixins = new ArrayList<>();
        if (loadedMods.contains("inventorytweaks") && FMLLaunchHandler.side() == Side.CLIENT) {
            mixins.add("late.inventorytweaks.MixinInvTweaks_SatchelsButtons");
        }
        if (loadedMods.contains("Waila")
                && cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT) {
            mixins.add("late.waila.MixinHUDHandlerVanilla_SpawnerName");
        }
        if(loadedMods.contains("aether") && (ModConfig.DisableAether2Portal))
           mixins.add("late.MixinAetherPortal");
        if(loadedMods.contains("ChromatiCraft")) {
            mixins.add("late.MixinChromaOptions");
            mixins.add("late.chromaticraft.MixinCrystalGenerator_DimensionFilter");
            if (FMLLaunchHandler.side() == Side.CLIENT) {
                mixins.add("late.MixinFullScreenOverlayRendererAccessor");
            }
            if (FMLLaunchHandler.side() == Side.CLIENT
                    && ModConfig.disableChromatiCraftPylonProximityOverlay) {
                mixins.add("late.MixinFullScreenOverlayRenderer_NoPylonProximityOverlay");
            }
            if(ModConfig.enableChromatiCraftMixin)
                mixins.add("late.MixinProgressOverlayRenderer");
        }
        if(loadedMods.contains("GeoStrata") && loadedMods.contains("DragonAPI")) {
            mixins.add("late.MixinGeoOptions");
            mixins.add("late.MixinRetroGenController");
            if (ModConfig.disableGeoStrataArcticSpiresFreezing) {
                mixins.add("late.geostrata.MixinGeoEvents_DisableArcticSpiresFreezing");
            }
            mixins.add("late.geostrata.MixinBlockDecoGen_CrystalSpikeOrientation");
            mixins.add("late.geostrata.MixinMetadataItemBlock_DecoGenItems");
            if (FMLLaunchHandler.side() == Side.CLIENT) {
                if (ModConfig.stabilizeGeoStrataDecoGenShapes) {
                    mixins.add("late.geostrata.MixinDecoGenRenderer_DeterministicShapes");
                }
                if (ModConfig.disableGeoStrataArcticSpiresFreezing) {
                    mixins.add("late.geostrata.MixinGeoEvents_DisableArcticSpiresAirOverlay");
                }
                mixins.add("late.geostrata.MixinDecoGenRenderer_CrystalSpikeWater");
                mixins.add("late.geostrata.MixinBlockCreepvine_VanillaCutoutPass");
                mixins.add("late.geostrata.MixinGeoClient_DecoGenItemRenderer");
                mixins.add("late.geostrata.MixinBlockDecoGen_ParticleIcons");
            }
        }
        if(loadedMods.contains("DragonAPI")) {
            mixins.add("late.FixNullCrash");
            mixins.add("late.MixinMTInteractionManager");
            if (ModConfig.disableDragonAPIUpdateChecks) {
                mixins.add("late.dragonapi.MixinCommandableUpdateChecker_DisableOnlineChecks");
            }
            if (ModConfig.enablePlacedItem && FMLLaunchHandler.side() == Side.CLIENT) {
                mixins.add("late.dragonapi.MixinItemSpriteSheetRenderer_PlacedItem");
                mixins.add("late.dragonapi.MixinMultiSheetItemRenderer_PlacedItem");
            }
        }
        if (loadedMods.contains("BuildCraft|Compat") && ModConfig.fixBuildCraftNEIEmptyOreInputs) {
            mixins.add("late.buildcraft.MixinNEIIntegrationBC_EmptyOreInputs");
        }
        if(loadedMods.contains("Hats")) {
            mixins.add("late.MixinHatsEventHandler");
            if (FMLLaunchHandler.side() == Side.CLIENT) {
                mixins.add("late.MixinHatsKeybind");
                mixins.add("late.MixinHatsGuiHatSelection_PetTarget");
                mixins.add("late.MixinHatsHatHandler_PetHelpers");
                mixins.add("late.MixinHatsRenderHat_EntityScale");
            }
        }
        if (loadedMods.contains("armourersWorkshop")
                && FMLLaunchHandler.side() == Side.CLIENT
                && ModConfig.armourersWorkshopDisableWardrobeDisplaySettingsTab) {
            mixins.add("late.armourersworkshop.MixinGuiTabPanel_ArmourersWorkshop");
            mixins.add("late.armourersworkshop.GuiTabbedAccessor");
            mixins.add("late.armourersworkshop.MixinGuiWardrobe_DisableDisplaySettingsTab");
        }
        if (loadedMods.contains("divinerpg")) {
            mixins.add("late.divinerpg.MixinArcanaTickHandler_FullOnLogin");
            if (FMLLaunchHandler.side() == Side.CLIENT) {
                mixins.add("late.divinerpg.MixinArcanaRenderer_HideFullArcana");
                if (ModConfig.divineRpgDisableHaliteExtraArmorPieceRender) {
                    mixins.add("late.divinerpg.MixinGUIOverlay_DisableHaliteArmorPiece");
                }
            }
        }
        if (loadedMods.contains("musicchoices") && FMLLaunchHandler.side() == Side.CLIENT) {
            mixins.add("late.musicchoices.MixinMusicChoicesEventHandler_NullSound");
        }
        if(loadedMods.contains("chocolateQuest")) {
            if (ModConfig.fixChocolateQuestDivideByZero) {
                mixins.add("late.chocolatequest.MixinWorldGeneratorNew_CatchBuilderArithmetic");
            }
            if (FMLLaunchHandler.side() == Side.CLIENT && ModConfig.hideChocolateQuestGeneratingStructureOverlay) {
                mixins.add("late.chocolatequest.MixinGuiInGameStats_HideStructureOverlay");
            }
        }
        if (loadedMods.contains("battlegear2") && BattlegearCompat.isAvailable()) {
            mixins.add("late.battlegear.MixinBattlegearClientEventsBridge");
            if (FMLLaunchHandler.side() == Side.CLIENT) {
                mixins.add("late.battlegear.MixinContainerBattle_ClientSync");
                if (ModConfig.enableHotbarSelectorTexture) {
                    mixins.add("late.battlegear.MixinBattlegearInGameGUI_HotbarSelector");
                }
            }
        }
        if (hasAnyMod(loadedMods, "Botania", "botania")) {
            mixins.add("late.botania.MixinMysticShrub_HornHarvest");
            if (FMLLaunchHandler.side() == Side.CLIENT) {
                mixins.add("late.botania.MixinHUDHandler_ManaBarOffset");
            }
        }
        if(loadedMods.contains("LambdaLib")) {
            mixins.add("late.MixinRenderImagPhaseLiquid_Optimize");
            mixins.add("late.MixinPhaseLiquidGenerator_ChunkAligned");
        }

        if (loadedMods.contains("netherlicious")) {
            mixins.add("late.netherlicious.MixinNetherliciousBush_AnySupport");
            mixins.add("late.netherlicious.MixinNetherWorldProvider_CustomHeight");
            mixins.add("late.netherlicious.MixinMaxHeightNetherChunkProvider_CustomHeight");
        }

        // --- Unconfigurable late mixins (disable third-party network checks / log spam) ---
        if (loadedMods.contains("iChunUtil")) {
            mixins.add("late.ichun.ichunutil.MixinThreadGetPatrons");
            mixins.add("late.ichun.ichunutil.MixinModVersionChecker");
        }

        if (loadedMods.contains("XaeroMinimap") || loadedMods.contains("XaeroWorldMap")) {
            mixins.add("late.xaero.patreon.MixinPatreon7");
        }
        if (loadedMods.contains("XaeroMinimap")) {
            mixins.add("late.xaero.minimap.MixinInternet");
            if (FMLLaunchHandler.side() == Side.CLIENT) {
                if (ModConfig.enableIsometricPhotoMode) {
                    mixins.add("late.xaero.minimap.MixinWaypointsIngameRenderer_IsometricPhotoMode");
                }
                if (ModConfig.xaeroMinimapImmediateWaypointDelete) {
                    mixins.add("late.xaero.minimap.MixinGuiWaypoints_ImmediateDelete");
                }
                mixins.add("late.xaero.minimap.XaeroWaypointsManagerInvoker");
                mixins.add("late.xaero.minimap.MixinWaypointsManager_GravestoneDeathpoint");
            }
        }
        if (loadedMods.contains("XaeroWorldMap")) {
            mixins.add("late.xaero.worldmap.MixinInternet");
        }

        if (loadedMods.contains("ExtraUtilities")) {
            mixins.add("late.extrautilities.MixinEnderConstructorRecipesHandler");
        }

        if (loadedMods.contains("mod_Invasion")) {
            mixins.add("late.invasion.MixinTerrainModifier_ProtectGravestones");
        }

        if (loadedMods.contains("NotEnoughItems") && FMLLaunchHandler.side() == Side.CLIENT) {
            mixins.add("late.nei.MixinShapedRecipeHandler_DartInfusionOutputCycle");
            mixins.add("late.nei.MixinTemplateRecipeHandler_CycleDartResult");
            mixins.add("late.nei.MixinGuiRecipeTab_SmallPlatePresserIcon");
            mixins.add("late.nei.MixinNEIRecipeWidget_SmallPlatePresserPiston");
            mixins.add("late.nei.MixinGuiRecipe_SmallPlatePresserCatalyst");
            mixins.add("late.nei.MixinGuiRecipeCatalystItemStackWidget_SmallPlatePresserPiston");
        }

        if (loadedMods.contains("modtweaker2") && loadedMods.contains("TConstruct")) {
            mixins.add("late.modtweaker.MixinSmelteryMeltingRecipe_SafeRenderer");
        }
        if (loadedMods.contains("TConstruct") && FMLLaunchHandler.side() == Side.CLIENT) {
            mixins.add("late.tconstruct.MixinHealthBarRenderer_DisableWhenZeldaHearts");
        }

        if (ModConfig.blockEtFuturumElytraWhileAvatarGliding
                && hasAnyMod(loadedMods, "etfuturum", "EtFuturum", "etfuturumrequiem", "EtFuturumRequiem")) {
            mixins.add("late.etfuturum.MixinStartElytraFlyingHandler_NoAvatarGlider");
            if (hasAnyMod(loadedMods, "OpenBlocks", "openblocks")) {
                mixins.add("late.openblocks.MixinItemHangGlider_NoElytra");
            }
        }
        if (ModConfig.enableLushTreeCaves
                && hasAnyMod(loadedMods, "etfuturum", "EtFuturum", "etfuturumrequiem", "EtFuturumRequiem")) {
            mixins.add("late.etfuturum.MixinDeepslateOreRegistry_ProtectLushCaveWalls");
        }

        if (loadedMods.contains("ThermalDynamics") && ModConfig.disableThermalDynamicsFacades) {
            mixins.add("late.thermaldynamics.MixinThermalDynamics_NoFacadeCreativeTab");
            mixins.add("late.thermaldynamics.MixinCoverHelper_NoFacades");
            mixins.add("late.thermaldynamics.MixinItemCover_NoFacades");
            mixins.add("late.thermaldynamics.MixinTDCrafting_NoFacadeRecipe");
            mixins.add("late.thermaldynamics.MixinTileTDBase_NoFacades");
        }

        if (ModConfig.enableFenceTextureModule
                && FMLLaunchHandler.side() == Side.CLIENT
                && hasAnyMod(loadedMods, "Forestry", "forestry")) {
            mixins.add("late.forestry.MixinRenderFenceItem_FenceTextures");
        }
        if (loadedMods.contains("TwilightForest")) {
            if (ModConfig.disableTwilightForestEnforcedProgression) {
                mixins.add("late.twilightforest.MixinTFEventListener_DisableEnforcedProgression");
                mixins.add("late.twilightforest.MixinTFTickHandler_DisableEnforcedProgression");
                mixins.add("late.twilightforest.MixinTFTeleporter_DisableEnforcedProgression");
                mixins.add("late.twilightforest.MixinBlockTFTrophyPedestal_DisableEnforcedProgression");
                if (FMLLaunchHandler.side() == Side.CLIENT) {
                    mixins.add("late.twilightforest.MixinTFWeatherRenderer_DisableEnforcedProgression");
                }
            }
            if (FMLLaunchHandler.side() == Side.CLIENT) {
                mixins.add("late.twilightforest.MixinTFSkyRenderer_SuppressStars");
            }
        }

        if (ModConfig.enablePostProcessing
                && FMLLaunchHandler.side() == Side.CLIENT
                && hasAnyMod(loadedMods, "hbm", "HBM")) {
            mixins.add("late.hbm.MixinRenderNTMSkyboxChainloader_PostProcessSkyBloom");
            mixins.add("late.hbm.MixinRenderNTMSkyboxImpact_PostProcessSkyBloom");
        }

        // vortex mixins
        if (hasAnyMod(loadedMods, "armoredarms", "ArmoredArms") && FMLLaunchHandler.side() == Side.CLIENT) {
            mixins.add("late.vortex.MixinArmoredArmsItemGlint");
            mixins.add("late.vortex.MixinArmoredArmsArmorGlintTexture");
            mixins.add("late.vortex.MixinArmoredArmsArmorModelManager");
        }
        if (loadedMods.contains("Thaumcraft")) {
            mixins.add("late.vortex.MixinInfusionEnchantmentRecipe");
            mixins.add("late.thaumcraft.MixinThaumcraft_WarpSyncSafeLogin");
            mixins.add("late.thaumcraft.MixinResearchManager_LogEarlyWarpResearch");
            if (ModConfig.thaumcraftCrucibleExplodesWhenOverflowBlocked) {
                mixins.add("late.thaumcraft.MixinTileCrucible_ExplodeWhenOverflowBlocked");
            }
            if (ModConfig.thaumcraftDisableCrucibleDuplication) {
                mixins.add("late.thaumcraft.MixinThaumcraftCraftingManager_DisableCrucibleDuplication");
                mixins.add("late.thaumcraft.MixinTileThaumatorium_DisableCrucibleDuplication");
            }
            if (FMLLaunchHandler.side() == Side.CLIENT
                    && ModConfig.thaumcraftEssentiaTrailIgnoresBlocks) {
                mixins.add("late.thaumcraft.MixinFXEssentiaTrail_IgnoreBlocks");
            }
            if (ModConfig.thaumcraftOnlyWarpResearchRequiresMinigame) {
                mixins.add("late.thaumcraft.AccessorPacketPlayerCompleteToServer");
                mixins.add("late.thaumcraft.MixinPacketPlayerCompleteToServer_WarpOnlyResearchNotes");
                if (FMLLaunchHandler.side() == Side.CLIENT) {
                    mixins.add("late.thaumcraft.MixinGuiResearchBrowser_WarpOnlyResearchText");
                }
            }
        }

        // AlternativeChunkloading compatibility fixes port
        if (hasAnyMod(loadedMods, "erebus", "Erebus")) {
            mixins.add("late.erebus.MixinSpawnerErebus");
        }

        if (hasAnyMod(loadedMods, "DimDoors", "dimdoors", "DimensionalDoors", "dimensionaldoors")) {
            mixins.add("late.dimdoors.legacy.MixinChunkBlockSetter");
            mixins.add("late.dimdoors.legacy.MixinDungeonSchematic");
            mixins.add("late.dimdoors.legacy.MixinWorldBlockSettings");
            mixins.add("late.dimdoors.legacy.MixinPocketBuilder");

            mixins.add("late.dimdoors.modern.MixinChunkBlockSetter");
            mixins.add("late.dimdoors.modern.MixinDungeonSchematic");
            mixins.add("late.dimdoors.modern.MixinWorldBlockSettings");
            mixins.add("late.dimdoors.modern.MixinPocketBuilder");
        }

        if (loadedMods.contains("Satisforestry")
                && (ModConfig.satisforestryLizardDoggoAllowNametagRename
                || ModConfig.satisforestryLizardDoggoDisableRandomItemFinding)) {
            mixins.add("late.satisforestry.MixinEntityLizardDoggo");
        }

        return mixins;
    }

    private static boolean hasAnyMod(Set<String> loadedMods, String... modIds) {
        for (String modId : modIds) {
            if (loadedMods.contains(modId)) {
                return true;
            }
        }
        return false;
    }
}
