package com.voidsrift.riftflux;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import com.gtnewhorizon.gtnhmixins.ILateMixinLoader;
import com.gtnewhorizon.gtnhmixins.LateMixin;
import cpw.mods.fml.relauncher.FMLLaunchHandler;
import cpw.mods.fml.relauncher.Side;
import com.voidsrift.riftflux.compat.BattlegearCompat;
import com.voidsrift.riftflux.network.StartupNetworkConfig;

@LateMixin
public class RFLateMixins implements ILateMixinLoader {

    @Override
    public String getMixinConfig() {
        return "mixins." + Constants.MODID + ".late.json";
    }

    @Override
    public List<String> getMixins(Set<String> loadedMods) {
        List<String> mixins = new ArrayList<>();
        if (hasAnyMod(loadedMods, "millenaire") && ModConfig.millenaireServerThreadWorldInfo) {
            mixins.add("late.millenaire.MixinMillWorldInfo_ServerThread");
        }
        if (loadedMods.contains("MovingWorld") && ModConfig.indexLargeEntities) {
            mixins.add("late.movingworld.MixinMovingWorldHandlerCommon_EntityRadius");
        }
        if (hasAnyMod(loadedMods, "Highlands", "highlands")) {
            mixins.add("late.highlands.MixinInitializer_SlabRegistration");
        }
        if (loadedMods.contains("erc") && FMLLaunchHandler.side() == Side.CLIENT) {
            mixins.add("late.erc.MixinERCInputEventHandler");
        }
        if (loadedMods.contains("SmartMoving") && FMLLaunchHandler.side() == Side.CLIENT
                && ((ModConfig.enableHangingLadders && ModConfig.useVanillaHangingLadders
                        && ModConfig.ladderContactClimbing)
                        || (ModConfig.enableHangingVines && ModConfig.vineContactClimbing))) {
            mixins.add("late.smartmoving.MixinOrientation_RiftFluxLadderContact");
        }
        if (loadedMods.contains("MouseTweaks") && FMLLaunchHandler.side() == Side.CLIENT
                && (ModConfig.baublesSlotsInInventoryEnabled || ModConfig.battlegearSlotsInInventoryEnabled)) {
            mixins.add("late.mousetweaks.MixinMouseTweaksContainerContext_AppendedSlotTail");
        }
        if (loadedMods.contains("MoCreatures") && FMLLaunchHandler.side() == Side.CLIENT
                && ModConfig.showExperienceWhileRidingHorse) {
            mixins.add("late.mocreatures.MixinMoCRenderHorseJumpBarEvent_ExperienceBar");
        }
        if (loadedMods.contains("aether_legacy") && ModConfig.optimizeAetherJumpStateAccess) {
            mixins.add("late.aether.MixinPlayerAether_JumpStateAccess");
        }
        if (hasAnyMod(loadedMods, "dpu", "DPU")) {
            mixins.add("late.network.MixinDpuOptionalVersionHandler");
        }
        if (loadedMods.contains("unilib") && !StartupNetworkConfig.uniLibVersions) {
            mixins.add("late.network.MixinUniLibVersions");
        }
        if (hasAnyMod(loadedMods, "Automagy")) {
            if (!StartupNetworkConfig.automagyVersions) {
                mixins.add("late.network.MixinAutomagyVersions");
            }
            if (FMLLaunchHandler.side() == Side.CLIENT && ModConfig.optimizeAutomagyJarXPRenderer) {
                mixins.add("late.automagy.MixinAutomagyJarXPRenderer_ReuseRenderBlocks");
            }
        }
        if (FMLLaunchHandler.side() == Side.CLIENT
                && hasAnyMod(loadedMods, "Techguns", "techguns")
                && ModConfig.optimizeTechgunsDeathTypeLookup) {
            mixins.add("late.techguns.MixinTechgunsClientProxy_FastEmptyDeathTypes");
        }
        if (hasAnyMod(loadedMods, "BiblioCraft") && !StartupNetworkConfig.biblioVersions) {
            mixins.add("late.network.MixinBiblioVersions");
        }
        if (hasAnyMod(loadedMods, "BuildCraft|Core", "BuildCraft|Builders", "BuildCraft|Energy", "BuildCraft|Factory", "BuildCraft|Silicon", "BuildCraft|Transport", "BuildCraft|Robotics") && !StartupNetworkConfig.buildcraftVersions) {
            mixins.add("late.network.MixinBuildcraftVersions");
        }
        if (hasAnyMod(loadedMods, "chococraft") && !StartupNetworkConfig.chocoVersions) {
            mixins.add("late.network.MixinChocoVersions");
        }
        if (hasAnyMod(loadedMods, "divinerpg") && !StartupNetworkConfig.divineVersions) {
            mixins.add("late.network.MixinDivineVersions");
        }
        if (hasAnyMod(loadedMods, "doggystyle") && !StartupNetworkConfig.doggyVersions) {
            mixins.add("late.network.MixinDoggyVersions");
        }
        if (hasAnyMod(loadedMods, "ForgottenRelics") && !StartupNetworkConfig.relicVersions) {
            mixins.add("late.network.MixinRelicVersions");
        }
        if (hasAnyMod(loadedMods, "notenoughpets") && !StartupNetworkConfig.nepVersions) {
            mixins.add("late.network.MixinNepVersions");
        }
        if (!StartupNetworkConfig.mclibVersions) {
            mixins.add("late.network.MixinMclibVersions");
        }

        if (hasAnyMod(loadedMods, "DragonAPI") && !StartupNetworkConfig.dragonDonors) {
            mixins.add("late.network.MixinDragonDonors");
        }
        if (hasAnyMod(loadedMods, "DragonAPI") && !StartupNetworkConfig.dragonPatrons) {
            mixins.add("late.network.MixinDragonPatrons");
        }
        if (hasAnyMod(loadedMods, "Mekanism") && !StartupNetworkConfig.developerCapes && FMLLaunchHandler.side() == Side.CLIENT) {
            mixins.add("late.network.MixinDeveloperCapes");
        }
        if (hasAnyMod(loadedMods, "Mekanism") && !StartupNetworkConfig.mekanismVersions) {
            mixins.add("late.network.MixinMekanismNews");
        }
        if (hasAnyMod(loadedMods, "ActuallyAdditions") && !StartupNetworkConfig.aaVersions) {
            mixins.add("late.network.MixinActuallyAdditionsUpdates");
        }
        if (hasAnyMod(loadedMods, "ActuallyAdditions") && !StartupNetworkConfig.aaSpecial && FMLLaunchHandler.side() == Side.CLIENT) {
            mixins.add("late.network.MixinActuallyAdditionsSpecial");
        }
        if (hasAnyMod(loadedMods, "reauth") && !StartupNetworkConfig.reauthVersions && FMLLaunchHandler.side() == Side.CLIENT) {
            mixins.add("late.network.MixinReAuthUpdates");
        }
        if (hasAnyMod(loadedMods, "Your Records Mod") && !StartupNetworkConfig.recordsVersions) {
            mixins.add("late.network.MixinYourRecordsUpdates");
        }
        if (hasAnyMod(loadedMods, "millenaire") && !StartupNetworkConfig.millenaireBonus) {
            mixins.add("late.network.MixinMillenaireBonus");
        }
        if (hasAnyMod(loadedMods, "millenaire") && ModConfig.millenaireAsyncPathfindingEnabled
                && ModConfig.multithreadedMobPathfindingEnabled) {
            mixins.add("late.millenaire.MixinAStarPathPlanner");
        }
        if (hasAnyMod(loadedMods, "dpu", "DPU") && !StartupNetworkConfig.dpuVersions) {
            mixins.add("late.network.MixinDpuUpdates");
        }
        if (hasAnyMod(loadedMods, "evilcraft") && !StartupNetworkConfig.evilVersions) {
            mixins.add("late.network.MixinEvilCraftVersions");
        }
        if (hasAnyMod(loadedMods, "arsmagica2") && !StartupNetworkConfig.am2Names) {
            mixins.add("late.network.MixinAm2SpellNames");
        }
        if (hasAnyMod(loadedMods, "nevermine") && !StartupNetworkConfig.aoaVersions) {
            mixins.add("late.network.MixinAoaUpdates");
        }
        if (hasAnyMod(loadedMods, "nevermine") && !StartupNetworkConfig.aoaDonors) {
            mixins.add("late.network.MixinAoaDonors");
        }
        if (hasAnyMod(loadedMods, "alfheim", "Alfheim") && !StartupNetworkConfig.alfheimContributors) {
            mixins.add("late.network.MixinAlfheimContributors");
        }
        if (hasAnyMod(loadedMods, "SignPicture", "signpic") && !StartupNetworkConfig.signpicInfo && FMLLaunchHandler.side() == Side.CLIENT) {
            mixins.add("late.network.MixinSignPictureInformation");
        }
        if (hasAnyMod(loadedMods, "necromancy") && !StartupNetworkConfig.necroDonors) {
            mixins.add("late.network.MixinNecromancySpecialFolk");
        }

        if (hasAnyMod(loadedMods, "alfheim", "Alfheim")
                && !StartupNetworkConfig.alfheimNames) {
            mixins.add("late.alfheim.MixinAttributionNameChecker_OfflineNames");
        }
        if (loadedMods.contains("notenoughpets")
                && (ModConfig.enableWolfArmourStorageModule || ModConfig.enablePetRosterSystem)) {
            mixins.add("late.pets.MixinEntityWolfNEP_HealthLimits");
        }
        if (loadedMods.contains("notenoughpets")) {
            mixins.add("late.pets.MixinEventHandlerNEP_VillageTickCounter");
        }
        if (loadedMods.contains("ThaumicHorizons") && ModConfig.enablePetRosterSystem
                && ModConfig.petRosterInstilledLoyalty) {
            mixins.add("late.thaumichorizons.MixinEntityInfusionProperties_PetRoster");
            mixins.add("late.thaumichorizons.MixinFollowOwner_PetRoster");
            mixins.add("late.thaumichorizons.MixinSit_PetRoster");
            mixins.add("late.thaumichorizons.MixinInfusionAI_PetRoster");
        }
        if (loadedMods.contains("IronChest") && ModConfig.enableChestLaunch) {
            mixins.add("late.ironchest.MixinTileEntityIronChest_ChestLaunch");
        }
        if (loadedMods.contains("potioncore")) {
            mixins.add("late.potioncore.MixinPotionCoreHelper_PreserveExtendedRegistry");
        }
        if (loadedMods.contains("inventorytweaks") && FMLLaunchHandler.side() == Side.CLIENT) {
            mixins.add("late.inventorytweaks.MixinInvTweaks_SatchelsButtons");
        }
        if (loadedMods.contains("Railcraft") && FMLLaunchHandler.side() == Side.CLIENT
                && com.voidsrift.riftflux.minecart.MinecartConfig.patterns()) {
            mixins.add("late.railcraft.MixinCartModelRenderer_Pattern");
        }
        if (loadedMods.contains("Railcraft") && com.voidsrift.riftflux.minecart.MinecartConfig.enableModule) {
            // Grass and flowers no longer block Railcraft's check that a player can see the cart they click.
            mixins.add("late.railcraft.MixinMinecartHooks_InteractSight");
            if (com.voidsrift.riftflux.minecart.MinecartConfig.floatingRails) {
                mixins.add("late.railcraft.MixinTrackInstanceBase_Floating");
                mixins.add("late.railcraft.MixinItemTrack_Floating");
            }
            if (FMLLaunchHandler.side() == Side.CLIENT) {
                mixins.add("late.railcraft.MixinCartModelRenderer_Ghost");
            }
        }
        if (loadedMods.contains("Waila")
                && cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT) {
            mixins.add("late.waila.MixinHUDHandlerVanilla_SpawnerName");
        }
        if (loadedMods.contains("HardcoreEnderExpansion") && ModConfig.preventDragonBlockDestruction) {
            mixins.add("late.hee.MixinEntityBossDragon_NoBlockDestruction");
        }
        if(loadedMods.contains("aether") && (ModConfig.DisableAether2Portal))
           mixins.add("late.MixinAetherPortal");
        if (loadedMods.contains("aether")) {
            mixins.add("late.aether.MixinPlayerAether_ReachWriteOnChange");
        }
        if(loadedMods.contains("ChromatiCraft")) {
            mixins.add("late.MixinChromaOptions");
            mixins.add("late.chromaticraft.MixinCrystalGenerator_DimensionFilter");
            if (ModConfig.optimizeDragonAPICanSeeSkyEvent) {
                com.voidsrift.riftflux.optimization.FakeSkyCacheState.skyCacheMixinInstalled = true;
                mixins.add("late.chromaticraft.MixinBlockFakeSkyCache_FastEmpty");
            }
            if (FMLLaunchHandler.side() == Side.CLIENT) {
                mixins.add("late.MixinFullScreenOverlayRendererAccessor");
                if (ModConfig.optimizeChromatiCraftHudElementDispatch) {
                    mixins.add("late.chromaticraft.MixinChromaOverlays_SkipUnusedElements");
                }
                if (ModConfig.optimizeChromaHelpHudTickThrottle) {
                    mixins.add("late.chromaticraft.MixinChromaHelpHUD_ThrottlePerTick");
                }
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
            if (!StartupNetworkConfig.dragonVersions) {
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
                if (ModConfig.optimizeHatsBrightnessConfigCache) {
                    mixins.add("late.hats.MixinEntityHat_CacheBrightnessConfig");
                }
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
                mixins.add("late.divinerpg.MixinMessageArcanaBar_InitialSync");
                if (ModConfig.divineRpgDisableHaliteExtraArmorPieceRender) {
                    mixins.add("late.divinerpg.MixinGUIOverlay_DisableHaliteArmorPiece");
                }
            }
        }
        if (loadedMods.contains("NotEnoughItems") && FMLLaunchHandler.side() == Side.CLIENT) {
            if (ModConfig.asyncWorldSelection && ModConfig.asyncNeiWorldSaveReload) {
                mixins.add("late.nei.MixinNEIClientConfig_AsyncSaveReload");
            }
            if (ModConfig.skipInactiveNeiWorldOverlay) {
                mixins.add("late.nei.MixinNEIClientHandler_SkipInactiveOverlay");
            }
            if (ModConfig.cacheNeiHotSettings) {
                mixins.add("late.nei.MixinNEIClientConfig_CacheHotSettings");
            }
        }
        if (loadedMods.contains("Mekanism") && FMLLaunchHandler.side() == Side.CLIENT
                && ModConfig.optimizeMekanismRenderTickRaytrace) {
            mixins.add("late.mekanism.MixinMekanismRenderTickHandler_SkipUnusedDebugRaytrace");
        }
        if (loadedMods.contains("VillageNames") && ModConfig.optimizeVillageNamesEntityMonitor) {
            mixins.add("late.villagenames.MixinVillageNamesEntityMonitorHandler_FastFilter");
        }
        if (loadedMods.contains("fairylights") && FMLLaunchHandler.side() == Side.CLIENT
                && ModConfig.optimizeFairyLightsConnectionRenderer) {
            mixins.add("late.fairylights.MixinTileEntityConnectionFastener_Index");
            mixins.add("late.fairylights.MixinConnectionRenderer_FastEmpty");
        }
        if (FMLLaunchHandler.side() == Side.CLIENT
                && hasAnyMod(loadedMods, "skinport", "SkinPort")
                && ModConfig.optimizeSkinPortTextureLookup) {
            mixins.add("late.skinport.MixinSkinPortClientProxy_FastTextureCache");
        }
        if (hasAnyMod(loadedMods, "alfheim", "Alfheim")) {
            if (ModConfig.optimizeAlfheimLeashingCheck) {
                mixins.add("late.alfheim.MixinAlfheimLeashingHandler_FastPeek");
            }
            if (FMLLaunchHandler.side() == Side.CLIENT && ModConfig.skipEmptyAlfheimParticleRender) {
                mixins.add("late.alfheim.MixinAlfheimEventHandlerClient_SkipEmptyParticles");
            }
            if (FMLLaunchHandler.side() == Side.CLIENT && ModConfig.optimizeAlfheimToolbeltAndPriorityTargetRender) {
                mixins.add("late.alfheim.MixinAlfheimToolbeltEventHandler_TickCache");
                mixins.add("late.alfheim.MixinAlfheimPotionPriorityTarget_TickCache");
            }
            if (FMLLaunchHandler.side() == Side.CLIENT && ModConfig.optimizeAlfheimRenderHandlers) {
                mixins.add("late.alfheim.MixinAlfheimItemOrgans_FastRender");
                mixins.add("late.alfheim.MixinAlfheimSunSlash_SkipEmpty");
                mixins.add("late.alfheim.MixinAlfheimThrym_SkipEmpty");
            }
        }
        if (FMLLaunchHandler.side() == Side.CLIENT
                && hasAnyMod(loadedMods, "ProjRed|Illumination")
                && ModConfig.optimizeProjectRedLampLightCache) {
            mixins.add("late.projred.MixinProjectRedLampLightCache_FastFind");
        }
        if (FMLLaunchHandler.side() == Side.CLIENT
                && hasAnyMod(loadedMods, "thejungle")
                && ModConfig.optimizeJungleFogBiomeLookup) {
            mixins.add("late.thejungle.MixinJungleFogEvent_CacheBiome");
        }
        if (hasAnyMod(loadedMods, "Your Records Mod")
                && ModConfig.optimizeYourRecordsWorldTick) {
            mixins.add("late.yourrecords.MixinYourRecordsEventUpdate_NoEntityScan");
        }
        if (hasAnyMod(loadedMods, "stattweaker")
                && ModConfig.optimizeStatTweakerHealLookup) {
            mixins.add("late.stattweaker.MixinStatTweakerStatHandler_FastHeal");
        }
        if (FMLLaunchHandler.side() == Side.CLIENT
                && hasAnyMod(loadedMods, "etfuturum", "EtFuturum", "etfuturumrequiem", "EtFuturumRequiem")
                && ModConfig.optimizeEtFuturumSpectatorRender) {
            mixins.add("late.etfuturum.MixinSpectatorModeClient_FastEmpty");
        }
        if (FMLLaunchHandler.side() == Side.CLIENT
                && hasAnyMod(loadedMods, "Satisforestry", "satisforestry")
                && ModConfig.optimizeSatisforestryShaderHud) {
            mixins.add("late.satisforestry.MixinSatisforestryShaderActivation_FastPoisonCheck");
        }
        if (FMLLaunchHandler.side() == Side.CLIENT
                && hasAnyMod(loadedMods, "psychedelicraft", "Psychedelicraft")
                && ModConfig.optimizePsychedelicraftSoberOverlay) {
            mixins.add("late.psychedelicraft.MixinPsychedelicraftDrugRenderer_FastSoberOverlay");
        }
        if (FMLLaunchHandler.side() == Side.CLIENT
                && hasAnyMod(loadedMods, "Botania", "botania")) {
            if (ModConfig.skipEmptyBotaniaBoundTileRender) {
                mixins.add("late.botania.MixinBotaniaBoundTileRenderer_SkipEmpty");
            }
            if (ModConfig.skipEmptyBotaniaParticleRender) {
                mixins.add("late.botania.MixinBotaniaParticleDispatcher_SkipEmpty");
                mixins.add("late.botania.MixinBotaniaLightningHandler_SkipEmpty");
            }
        }
        if (FMLLaunchHandler.side() == Side.CLIENT
                && loadedMods.contains("Thaumcraft")
                && ModConfig.skipEmptyThaumcraftParticleRender) {
            mixins.add("late.thaumcraft.MixinThaumcraftParticleEngine_SkipEmpty");
        }
        if (FMLLaunchHandler.side() == Side.CLIENT
                && loadedMods.contains("Thaumcraft")
                && ModConfig.fixThaumcraftParticleBlendLeak) {
            mixins.add("late.thaumcraft.MixinThaumcraftParticleEngine_RestoreBlendFunc");
        }
        if (FMLLaunchHandler.side() == Side.CLIENT
                && hasAnyMod(loadedMods, "lidar", "LIDAR")
                && ModConfig.optimizeLidarParticleDispatcher) {
            mixins.add("late.lidar.MixinLidarParticleDispatcher_SkipEmptyAndRestoreBlend");
        }
        if (FMLLaunchHandler.side() == Side.CLIENT
                && hasAnyMod(loadedMods, "cybersus", "CyberSus")
                && ModConfig.skipEmptyCyberSusParticleRender) {
            mixins.add("late.cybersus.MixinCyberSusParticleDispatcher_SkipEmpty");
        }
        if (loadedMods.contains("serverutilities") && ModConfig.asyncServerUtilitiesBackupScan && FMLLaunchHandler.side() == Side.CLIENT) {
            mixins.add("late.serverutilities.MixinGuiRestoreBackup_AsyncBackupScan");
        }
        if (loadedMods.contains("musicchoices") && FMLLaunchHandler.side() == Side.CLIENT) {
            mixins.add("late.musicchoices.MixinMusicChoicesEventHandler_NullSound");
        }
        if(loadedMods.contains("chocolateQuest")) {
            if (ModConfig.optimizeChocolateQuestStamina) {
                mixins.add("late.chocolatequest.MixinPlayerInfo_StaminaClock");
                mixins.add("late.chocolatequest.MixinPlayerManager_LazyStamina");
                mixins.add("late.chocolatequest.MixinEventHandlerCQ_LazyStamina");
                if (FMLLaunchHandler.side() == Side.CLIENT) {
                    mixins.add("late.chocolatequest.MixinGuiInGameStats_IdleStamina");
                }
            }
            if (ModConfig.fixChocolateQuestPlayerInfoResetRace) {
                mixins.add("late.chocolatequest.MixinPlayerManager_ResetRace");
            }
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
            if (FMLLaunchHandler.side() == Side.CLIENT && ModConfig.optimizeLambdaLibAuxGuiDispatch) {
                mixins.add("late.lambdalib.MixinAuxGuiHandler_ExperienceOnly");
            }
            mixins.add("late.MixinRenderImagPhaseLiquid_Optimize");
            mixins.add("late.MixinPhaseLiquidGenerator_ChunkAligned");
        }

        if (loadedMods.contains("lightsabers") && ModConfig.optimizeLightsabersLivingUpdate) {
            mixins.add("late.lightsabers.MixinCommonEventHandler_IdleSpeedModifiers");
        }

        if (loadedMods.contains("TragicMC") && ModConfig.optimizeTragicMCAmuletTick) {
            mixins.add("late.tragicmc.MixinAmuletEvents_Optimize");
            mixins.add("late.tragicmc.MixinPropertyAmulets_SyncState");
        }

        if (loadedMods.contains("netherlicious")) {
            mixins.add("late.netherlicious.MixinNetherliciousBush_AnySupport");
            mixins.add("late.netherlicious.MixinNetherWorldProvider_CustomHeight");
            mixins.add("late.netherlicious.MixinMaxHeightNetherChunkProvider_CustomHeight");
            if (FMLLaunchHandler.side() == Side.CLIENT && ModConfig.optimizeNetherliciousFogColour) {
                mixins.add("late.netherlicious.MixinColorEventHandler_NetherOnlyFog");
            }
        }

        // --- Optional third-party network checks ---
        if (loadedMods.contains("iChunUtil")) {
            if (!StartupNetworkConfig.ichunPatrons) mixins.add("late.ichun.ichunutil.MixinThreadGetPatrons");
            if (cpw.mods.fml.relauncher.FMLLaunchHandler.side().isClient()) mixins.add("late.ichun.ichunutil.MixinObfHelper_RenderCallback");
            if (!StartupNetworkConfig.ichunVersions) mixins.add("late.ichun.ichunutil.MixinModVersionChecker");
        }

        if (loadedMods.contains("XaeroMinimap") || loadedMods.contains("XaeroWorldMap")) {
            if (!StartupNetworkConfig.xaeroPatrons) mixins.add("late.xaero.patreon.MixinPatreon7");
        }
        if (loadedMods.contains("XaeroMinimap")) {
            if (!StartupNetworkConfig.xaeroVersions) mixins.add("late.xaero.minimap.MixinInternet");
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
            if (!StartupNetworkConfig.xaeroVersions) mixins.add("late.xaero.worldmap.MixinInternet");
            if (FMLLaunchHandler.side() == Side.CLIENT && ModConfig.xaeroWorldMapThrottleVramQuery) {
                mixins.add("late.xaero.worldmap.MixinMapLimiter_ThrottleVramQuery");
            }
            if (FMLLaunchHandler.side() == Side.CLIENT && ModConfig.optimizeXaeroWorldMapRenderTick) {
                mixins.add("late.xaero.worldmap.MixinXaeroWorldMapFMLEvents_FastQueuePrepend");
                mixins.add("late.xaero.MixinXaeroMapProcessor_SkipIdleGL");
                mixins.add("late.xaero.MixinXaeroMapWriter_ThrottleIdleRender");
            }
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
        if (ModConfig.disableEtFuturumElytraFireworkBoost
                && hasAnyMod(loadedMods, "etfuturum", "EtFuturum", "etfuturumrequiem", "EtFuturumRequiem")) {
            mixins.add("late.etfuturum.MixinServerEventHandler_NoElytraFireworkBoost");
        }
        if (ModConfig.enableLushTreeCaves
                && hasAnyMod(loadedMods, "etfuturum", "EtFuturum", "etfuturumrequiem", "EtFuturumRequiem")) {
            mixins.add("late.etfuturum.MixinDeepslateOreRegistry_ProtectLushCaveWalls");
        }
        if (com.voidsrift.riftflux.enchanting.EnchantingPowerConfig.areaPower
                && hasAnyMod(loadedMods, "etfuturum", "EtFuturum", "etfuturumrequiem", "EtFuturumRequiem")) {
            mixins.add("late.etfuturum.MixinEtFuturumContainerEnchantment_AreaPower");
        }
        if (com.voidsrift.riftflux.goldgear.GoldGearConfig.overcapEnabled()
                && hasAnyMod(loadedMods, "etfuturum", "EtFuturum", "etfuturumrequiem", "EtFuturumRequiem")) {
            mixins.add("late.etfuturum.MixinEtFuturumContainerEnchantment_GoldGear");
        }
        if (com.voidsrift.riftflux.enchanting.EnchantingPowerConfig.takeOverTable
                && hasAnyMod(loadedMods, "etfuturum", "EtFuturum", "etfuturumrequiem", "EtFuturumRequiem")) {
            mixins.add("late.etfuturum.MixinEtFuturumEnchantmentTable_TakeOver");
        }
        if (com.voidsrift.riftflux.amethyst.AmethystConfig.disableEtFuturumGeodes
                && hasAnyMod(loadedMods, "etfuturum", "EtFuturum", "etfuturumrequiem", "EtFuturumRequiem")) {
            mixins.add("late.etfuturum.MixinEtFuturumWorldGenerator_NoGeodes");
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

        if (ModConfig.hbmBulletsDetonateExplosives && hasAnyMod(loadedMods, "hbm", "HBM")) {
            mixins.add("late.hbm.MixinHbmEntityBulletBaseMK4_DetonateExplosives");
            mixins.add("late.hbm.MixinHbmEntityBulletBaseNT_DetonateExplosives");
            if (ModConfig.enableLegendGearModule) {
                mixins.add("late.hbm.MixinHbmEntityBulletBaseMK4_SweepBombFlowers");
                mixins.add("late.hbm.MixinHbmEntityBulletBaseNT_SweepBombFlowers");
            }
        }
        if (ModConfig.flansBulletsDetonateExplosives && hasAnyMod(loadedMods, "flansmod")) {
            mixins.add("late.flans.MixinFlansEntityBullet_DetonateExplosives");
            if (ModConfig.enableLegendGearModule) {
                mixins.add("late.flans.MixinFlansEntityBullet_SweepBombFlowers");
            }
        }

        // vortex mixins
        if (hasAnyMod(loadedMods, "armoredarms", "ArmoredArms") && FMLLaunchHandler.side() == Side.CLIENT) {
            mixins.add("late.vortex.MixinArmoredArmsItemGlint");
            mixins.add("late.vortex.MixinArmoredArmsArmorGlintTexture");
            mixins.add("late.vortex.MixinArmoredArmsArmorModelManager");
        }
        if (loadedMods.contains("Thaumcraft")) {
            if (ModConfig.thaumcraftSkinPortThaumometerCompat
                    && FMLLaunchHandler.side() == Side.CLIENT && loadedMods.contains("skinport")) {
                mixins.add("late.thaumcraft.MixinItemThaumometerRenderer_SkinPortHands");
            }
            if (ModConfig.battlegearBlacklistThaumometer && loadedMods.contains("battlegear2")) {
                mixins.add("late.thaumcraft.MixinWeaponSlot_ThaumometerBlacklist");
            }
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
                    && com.voidsrift.riftflux.mist.MistConfig.enabled) {
                mixins.add("late.thaumcraft.MixinTileEldritchObeliskRenderer_MistFog");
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
        if (loadedMods.contains("BiomesOPlenty")
                && com.voidsrift.riftflux.cardinal.CardinalBiomesConfig.worldTypeEnabled()) {
            mixins.add("late.cardinal.MixinBopBiomePools");
        }
        if (loadedMods.contains("climatecontrol") && com.voidsrift.riftflux.cardinal.CardinalBiomesConfig.worldTypeEnabled()) {
            mixins.add("late.climatecontrol.MixinDimensionManager_CardinalWorldType");
        }
        if (loadedMods.contains("climatecontrol") && com.voidsrift.riftflux.cardinal.CardinalBiomesConfig.enableModule) {
            mixins.add("late.climatecontrol.ClimateControlSettingsAccessor");
        }
        if (loadedMods.contains("clayium")
                && FMLLaunchHandler.side() == Side.CLIENT
                && ModConfig.optimizeClayiumIdleRayTrace) {
            mixins.add("late.clayium.MixinClayiumClientProxy_SkipIdleRayTrace");
        }
        if (FMLLaunchHandler.side() == Side.CLIENT && ModConfig.optimizeIdleWorldRenderHooks) {
            if (loadedMods.contains("ProjRed|Core")) {
                mixins.add("late.projectred.MixinProjectRedParticleManagement_SkipEmpty");
                mixins.add("late.projectred.MixinProjectRedRenderHalo_SkipEmpty");
            }
            if (loadedMods.contains("gadomancy")) {
                mixins.add("late.gadomancy.MixinGadomancyFXFlow_SkipEmpty");
                mixins.add("late.gadomancy.MixinGadomancyCheckpointingSet_SkipEmpty");
            }
            if (loadedMods.contains("cybersus")) {
                mixins.add("late.cybersus.MixinCyberSusImplantStorage_FastForEach");
                mixins.add("late.cybersus.MixinCyberSusClientImplantEvents_SkipEmpty");
            }
            if (loadedMods.contains("ImmersiveEngineering")) {
                mixins.add("late.immersiveengineering.MixinIEParticleRenderer_SkipEmpty");
            }
            if (loadedMods.contains("falsepatternlib")) {
                mixins.add("late.falsepatternlib.MixinFalsePatternGuiToast_SkipEmpty");
            }
            if (loadedMods.contains("MrTJPCoreMod")) {
                mixins.add("late.mrtjp.MixinMrTJPFXEngine_SkipEmpty");
            }
            if (loadedMods.contains("MagicCookie")) {
                mixins.add("late.magiccookies.MixinMagicCookiesParticleEngine_SkipEmpty");
            }
            if (loadedMods.contains("witchery")) {
                mixins.add("late.witchery.MixinWitcheryDrawBlockHighlight_FastDefaultSize");
                mixins.add("late.witchery.MixinWitcheryPlayerRender_CacheScaledResolution");
            }
            if (loadedMods.contains("modularui2")) {
                mixins.add("late.modularui.MixinModularUIClientScreenHandler_SkipIdleStencil");
            }
            if (loadedMods.contains("megaping")) {
                mixins.add("late.ping.MixinPingHandler_SkipEmpty");
            }
            if (loadedMods.contains("skinport")) {
                mixins.add("late.skinport.MixinSkinBundle_FastFind");
            }
            if (loadedMods.contains("signpic")) {
                mixins.add("late.signpic.MixinSignPicChatHook_CacheLines");
            }
            if (loadedMods.contains("iChunUtil")) {
                mixins.add("late.ichun.MixinIChunTrailTicker_SkipEmpty");
            }
            if (loadedMods.contains("PneumaticCraft")) {
                mixins.add("late.pneumaticcraft.MixinClientSemiBlockManager_SkipEmpty");
                mixins.add("late.pneumaticcraft.MixinAreaShowManager_SkipEmpty");
                mixins.add("late.pneumaticcraft.MixinClientEventHandler_SkipEmpty");
                mixins.add("late.pneumaticcraft.MixinHUDHandler_SkipNoHelmet");
            }
            if (loadedMods.contains("ExtraUtilities")) {
                mixins.add("late.extrautils.MixinExtraUtilsEventHandlerClient_FastEntityColor");
            }
            if (loadedMods.contains("Hats")) {
                mixins.add("late.hats.MixinHatsTickHandlerClient_FastMobLookup");
            }
            if (loadedMods.contains("netherlicious")) {
                mixins.add("late.netherlicious.MixinNetherliciousBiomeParticle_FastBiomeCheck");
            }
            if (loadedMods.contains("Mekanism")) {
                mixins.add("late.mekanism.MixinMekanismRenderTickHandler_SkipIdleWork");
            }
            if (loadedMods.contains("Thaumcraft")) {
                mixins.add("late.thaumcraft.MixinThaumcraftPlayerNotifications_FastEmpty");
            }
            if (loadedMods.contains("ArmorStatusHUD")) {
                mixins.add("late.armorstatushud.MixinArmorStatusHUD_FastIdle");
            }
            if (loadedMods.contains("RedstonePasteMod")) {
                mixins.add("late.redstonepaste.MixinRedstonePasteHighlighter_FastSkip");
            }
            if (loadedMods.contains("appliedenergistics2")) {
                mixins.add("late.ae2.MixinAE2HighlighterManager_FastEmpty");
            }
            if (loadedMods.contains("nevermine")) {
                mixins.add("late.aoa.MixinAoASkillRenderer_SkipIdle");
            }
            if (loadedMods.contains("erebus")) {
                mixins.add("late.erebus.MixinErebusGogglesClientTickHandler_SkipIdle");
            }
            if (loadedMods.contains("mo")) {
                mixins.add("late.matteroverdrive.MixinMORenderParticlesHandler_SkipEmpty");
            }
        }
        if (ModConfig.optimizeEntityTickAndConstructHooks) {
            if (loadedMods.contains("llibrary")) {
                mixins.add("late.llibrary.MixinLLibraryServerEventHandler_FastConstruct");
            }
            if (loadedMods.contains("alfheim")) {
                mixins.add("late.alfheim.MixinAlfheimStepupItem_FastUpdate");
                if (FMLLaunchHandler.side() == Side.CLIENT) {
                    mixins.add("late.alfheim.MixinAlfheimHeimdallRing_CachePlayerCheck");
                }
            }
            if (loadedMods.contains("Satisforestry")) {
                mixins.add("late.satisforestry.MixinSatisforestryPointSpawnSystem_FastTag");
            }
            if (loadedMods.contains("DummyCore")) {
                mixins.add("late.dummycore.MixinDummyEventHandler_FastPlayerTick");
            }
            if (loadedMods.contains("OpenComputers")) {
                mixins.add("late.opencomputers.MixinOCHoverBootsHandler_FastPlayerTick");
            }
            if (loadedMods.contains("Thaumcraft")) {
                mixins.add("late.thaumcraft.MixinThaumcraftItemApi_CacheLookup");
            }
            if (loadedMods.contains("HungerOverhaul")) {
                mixins.add("late.hungeroverhaul.MixinIguanaEventHook_NoRandomAlloc");
            }
            if (loadedMods.contains("etfuturum")) {
                mixins.add("late.etfuturum.MixinEtFuturumModEnchantments_FastEmptyCache");
            }
            if (loadedMods.contains("TragicMC")) {
                mixins.add("late.tragicmc.MixinTragicMiscEvents_CacheUuid");
            }
        }
        if (FMLLaunchHandler.side() == Side.CLIENT && ModConfig.optimizeStatusEffectHUDIdle
                && loadedMods.contains("StatusEffectHUD")) {
            mixins.add("late.statuseffecthud.MixinStatusEffectHUD_FastIdle");
        }
        if (ModConfig.optimizeRequiemVibrationTracking && loadedMods.contains("requiem")) {
            mixins.add("late.requiem.MixinRequiemVibrationHandler_NoBoxing");
        }
        addCampfireMixins(loadedMods, mixins);

        return mixins;
    }

    private static void addCampfireMixins(Set<String> loadedMods, List<String> mixins) {
        if (loadedMods.contains("witchery")) {
            String[] witchery = {null, "late.campfire.witchery.MixinTileEntityCauldron",
                    "late.campfire.witchery.MixinTileEntityKettle", "late.campfire.witchery.brews.MixinEntitySplatter",
                    "late.campfire.witchery.brews.MixinExtinguish", "late.campfire.witchery.symbols.MixinAguamenti",
                    "late.campfire.witchery.symbols.MixinIncendio"};
            for (int i = 1; i < witchery.length; i++) {
                if (com.voidsrift.riftflux.campfire.CampfiresConfig.witcheryMixin(i)) {
                    mixins.add(witchery[i]);
                }
            }
        }
        if (loadedMods.contains("Thaumcraft")) {
            if (com.voidsrift.riftflux.campfire.CampfiresConfig.thaumcraftMixin(1)) {
                mixins.add("late.campfire.thaumcraft.MixinTileCrucible");
            }
            if (com.voidsrift.riftflux.campfire.CampfiresConfig.thaumcraftMixin(2)) {
                mixins.add("late.campfire.thaumcraft.MixinTileThaumatorium");
            }
        }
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
