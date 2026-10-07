package com.voidsrift.riftflux;

import com.voidsrift.riftflux.core.BasicTransformer;
import com.voidsrift.riftflux.dualhotbar.DualHotbarTransformer;
import com.gtnewhorizon.gtnhmixins.IEarlyMixinLoader;
import cpw.mods.fml.relauncher.IFMLLoadingPlugin;
import net.minecraft.launchwrapper.Launch;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;

import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarFile;

@IFMLLoadingPlugin.SortingIndex(1200)
public class RFEarlyMixins implements IFMLLoadingPlugin, IEarlyMixinLoader {
    private static final String ANGELICA_INCOMPATIBLE_TWEAKER =
            "com.gtnewhorizons.angelica.loading.fml.tweakers.IncompatibleModsDisablerTweaker";
    private static final String ANGELICA_FOG_SERVICE =
            "com.gtnewhorizons.angelica.client.rendering.AngelicaFogService";
    private static final String ANGELICA_FOG_STATE =
            "com.gtnewhorizons.angelica.glsm.states.FogState";
    private static final String ANGELICA_VERTEX_SHADER_GENERATOR =
            "com.gtnewhorizons.angelica.glsm.ffp.VertexShaderGenerator";
    private static final String ANGELICA_FRAGMENT_SHADER_GENERATOR =
            "com.gtnewhorizons.angelica.glsm.ffp.FragmentShaderGenerator";
    private static final String ANGELICA_GEOMETRY_SHADER_GENERATOR =
            "com.gtnewhorizons.angelica.glsm.ffp.GeometryShaderGenerator";
    private static final String ANGELICA_RENDER_SECTION_MANAGER =
            "com.gtnewhorizons.angelica.rendering.celeritas.AngelicaRenderSectionManager";
    private static final String ANGELICA_CHUNK_RENDERER =
            "com.gtnewhorizons.angelica.rendering.celeritas.AngelicaChunkRenderer";
    private static final String ANGELICA_CELERITAS_WORLD_RENDERER =
            "com.gtnewhorizons.angelica.rendering.celeritas.CeleritasWorldRenderer";
    private static final String ANGELICA_WORLD_SLICE =
            "com.gtnewhorizons.angelica.rendering.celeritas.world.WorldSlice";
    private static final String ANGELICA_CHUNK_BUILDER_MESHING_TASK =
            "com.gtnewhorizons.angelica.rendering.celeritas.AngelicaChunkBuilderMeshingTask";
    private static final String MCPATCHER_SKY_RENDERER =
            "com.prupe.mcpatcher.sky.SkyRenderer";
    private static final String MCPATCHER_CTM_UTILS =
            "com.prupe.mcpatcher.ctm.CTMUtils";
    private static final String FLUIDLOGGED_FL_UTIL =
            "mega.fluidlogged.internal.FLUtil";
    private static final String BEDDIUM_FOG_STATE_SERVICE =
            "com.ventooth.beddium.modules.TerrainRendering.fog.FogStateService";
    private static final String BEDDIUM_RENDER_SECTION_MANAGER =
            "com.ventooth.beddium.modules.TerrainRendering.ArchaicRenderSectionManager";
    private static final String BEDDIUM_CELERITAS_WORLD_RENDERER =
            "com.ventooth.beddium.modules.TerrainRendering.CeleritasWorldRenderer";
    private static final String BEDDIUM_SWANSONG_CHUNK_RENDERER =
            "com.ventooth.beddium.modules.TerrainRendering.render.SwanSongChunkRenderer";
    private static final String BEDDIUM_SIMPLE_CHUNK_BUILDER_MESHING_TASK =
            "com.ventooth.beddium.api.task.SimpleChunkBuilderMeshingTask";
    private static final String CHROMATIFIXES_FABRICATOR_HANDLER_MIXIN =
            "cc.unilock.chromatifixes.mixin.late.chromaticraft.client.FabricatorHandlerMixin";
    public RFEarlyMixins() {
        // Salamander is merged into this jar; its coremod must be registered before FML finishes loading plugins.
        com.voidsrift.riftflux.core.EmbeddedSalamander.register();
        ModConfig.init(new File("config/riftflux.cfg"));
        if (ModConfig.disableMipmapping
                && cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT) {
            org.spongepowered.asm.mixin.Mixins.addConfiguration("mixins.riftflux.mipmap.json");
        }
        removeAngelicaIncompatibleTweakerIfNeeded();
        if (ModConfig.enableDroppedItemRenderTweaks
                && cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT) {
            // Own config so its plugin can remove Angelica's limiter after both are applied.
            org.spongepowered.asm.mixin.Mixins.addConfiguration("mixins.riftflux.itemrender.json");
        }
    }

    @Override
    public String getMixinConfig() {
        return "mixins." + Constants.MODID + ".early.json";
    }

    @Override
    public List<String> getMixins(Set<String> loadedCoreMods) {
        List<String> mixins = new ArrayList<String>();
        if (ModConfig.disableMipmapping
                && cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT) {
            mixins.add("early.MixinGameSettings_DisableMipmapping");
            mixins.add("early.MixinTextureAtlasSprite_DisableMipmapping");
            mixins.add("early.MixinTextureUtil_DisableMipmapping");
            mixins.add("early.MixinGuiVideoSettings_DisableMipmapping");
            mixins.add("early.MixinGuiOptionsRowList_DisableMipmapping");
            mixins.add("early.GuiOptionsRowAccessor");
            if (hasClass("me.jellysquid.mods.sodium.client.gui.SodiumGameOptionPages")) {
                mixins.add("early.angelica.MixinSodiumGameOptionPages_DisableMipmapping");
            }
        }
        // Detect the normal Battlegear inventory API even when the early
        // launch classloader has not exposed the mod JAR as a resource yet.
        boolean battlegearLoaded = isBattlegearLoaded();
        if (battlegearLoaded) {
            mixins.add("early.battlegear.MixinContainer_BattlegearShiftClick");
        }
        if (ModConfig.disableGeoStrataArcticSpiresFreezing
                && hasClass("Reika.GeoStrata.GeoEvents")) {
            mixins.add("early.geostrata.MixinEventBus_DisableArcticSpiresTick");
            mixins.add("early.geostrata.MixinEntityLivingBase_DisableArcticSpiresAirDrain");
        }
        if (ModConfig.replaceWindowIcon
                && cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT) {
            mixins.add("early.MixinMinecraft_WindowIcon");
            if (hasClass("dk.zlepper.itlt.Itlt")) {
                mixins.add("early.itlt.MixinItlt_WindowIcon");
            }
        }
        if (cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT
                && hasClass("lain.mods.skinport.impl.forge.SkinPortModelPlayer")) {
            mixins.add("early.skinport.MixinSkinPortModelPlayer_ArmPivot");
            mixins.add("early.skinport.MixinSkinPortModelPlayer_LeftArmAccess");
            mixins.add("early.skinport.MixinSkinPortRenderPlayer_LeftArmAccess");
            // This wrapper also redirects Battlegear's empty offhand through
            // SkinPort's actual left-arm pose; backface culling stays config-driven.
            mixins.add("early.skinport.MixinSkinPortRenderPlayer_Backfaces");
            if (ModConfig.skinPortRenderArmBackfaces) {
                mixins.add("early.skinport.MixinSkinPortModelPlayer_Backfaces");
                boolean angelicaEntityBatching =
                        hasClass("com.gtnewhorizons.angelica.rendering.tesr.ModelPartBatcher");
                if (angelicaEntityBatching) {
                    mixins.add("early.skinport.MixinModelRenderer_SkinPortBackfaces_Angelica");
                } else {
                    mixins.add("early.skinport.MixinModelRenderer_SkinPortBackfaces");
                }
                if (angelicaEntityBatching) {
                    mixins.add("early.skinport.MixinAngelicaModelPartBatcher_SkinPortBackfaces");
                }
            }
        }
        if (ModConfig.enableLocalLooksModule
                && cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT) {
            mixins.add("early.locallooks.MixinAbstractClientPlayer_LocalLooks");
            if (hasClass("lain.mods.skinport.impl.forge.SkinPortModelPlayer")) {
                mixins.add("early.locallooks.MixinSkinPortClientProxy_LocalLooks");
                mixins.add("early.locallooks.MixinSkinPortModelPlayer_LocalLooks");
            }
        }
        if (ModConfig.lowTpsTimerCompensationEnabled) {
            mixins.add("early.MixinEntityLivingBase_LowTpsTimers");
            mixins.add("accessor.PotionEffectAccessor");
            mixins.add("early.MixinBlock_LowTpsBreakSpeed");
            mixins.add("early.MixinEntityAgeable_LowTpsTimers");
            mixins.add("early.MixinEntityItem_LowTpsTimers");
            mixins.add("early.MixinEntityPlayer_LowTpsTimers");
            mixins.add("early.MixinEntity_LowTpsPortalTimers");
            mixins.add("early.MixinEntityTNTPrimed_LowTpsFuse");
            if (!ModConfig.enableChronosModule) {
                mixins.add("early.MixinWorldServer_LowTpsTime");
            }
        }
        if (ModConfig.persistentChunkCacheEnabled) {
            mixins.add("early.MixinWorld_PersistentChunkCache");
        }
        if (ModConfig.fastDimensionManagerLookupsEnabled) {
            mixins.add("early.MixinDimensionManager_FastLookups");
        }
        if (ModConfig.fastUuidConstructorsEnabled) {
            mixins.add("early.MixinEntity_FastUuid");
            mixins.add("early.MixinAttributeModifier_FastUuid");
        }
        if (ModConfig.fastUuidStringFormattingEnabled && hasClass("am2.AMEventHandler")) {
            mixins.add("early.MixinAMEventHandler_FastUuidString");
        }
        if (ModConfig.fastMathApproximationsEnabled) {
            mixins.add("early.MixinEntityPlayer_FastMath");
            mixins.add("early.MixinEntityLivingBase_FastMath");
            mixins.add("early.MixinEntityLookHelper_FastMath");
            mixins.add("early.MixinEntityMoveHelper_FastMath");
            mixins.add("early.MixinEntitySquid_FastMath");
            mixins.add("early.MixinEntityMinecart_FastMath");
            mixins.add("early.MixinRiftFluxEntities_FastMath");
            if (hasClass("invmod.common.entity.EntityIMCreeper")) {
                mixins.add("early.MixinInvModEntities_FastMath");
            }
        }
        if (ModConfig.itemDropHorizontalSpreadMultiplier != 1.0F
                || ModConfig.itemDropVerticalSpreadMultiplier != 1.0F) {
            mixins.add("early.MixinBlock_DropSpread");
            mixins.add("early.MixinBlockChest_DropSpread");
        }
        if (ModConfig.itemPickupRange != 1.0D) {
            mixins.add("early.MixinEntityPlayer_ItemPickupRange");
        }
        if (ModConfig.adaptiveServerTickLoopEnabled) {
            mixins.add("early.MixinMinecraftServer_AdaptiveTickLoop");
        }
        if (ModConfig.multithreadedMobPathfindingEnabled && !hasOptimizationsAndTweaks()) {
            mixins.add("early.MixinPathFinder_AsyncMobPathfinding");
            mixins.add("early.MixinPathNavigate_AsyncMobPathfinding");
            if (ModConfig.asyncOptimizationPathRevisionTrackingEnabled) {
                mixins.add("early.MixinWorld_BlockRevisionTracking");
                mixins.add("early.MixinChunk_BlockRevisionTracking");
            }
        }
        if (ModConfig.multithreadedMobTargetSelectionEnabled) {
            mixins.add("early.MixinEntityAITarget_AsyncAccess");
            mixins.add("early.MixinEntityAINearestAttackableTarget_AsyncSelection");
        }
        mixins.add("early.MixinEntityPlayer_AlwaysEat");
        if (ModConfig.restoreEntityPushingPlayer) {
            mixins.add("early.MixinEntityPlayer_RestorePlayerPushing");
        }
        if (ModConfig.milkDoesNotClearPotionEffects) {
            mixins.add("early.MixinEntityLivingBase_NoMilkPotionClear");
        }
        mixins.add("early.MixinWorld_ProtectGravestones");
        if (ModConfig.enableSmallPlatePresser) {
            mixins.add("early.MixinBlockPistonBase_SmallPlatePresser");
        }
        if (ModConfig.twilightForestCharmsRequireBauble
                && hasClass("twilightforest.TFEventListener")
                && hasClass("baubles.api.BaublesApi")) {
            mixins.add("early.twilightforest.MixinTFEventListener_CharmsRequireBauble");
        }
        if (hasClass("twilightforest.TFEventListener")
                && ((!ModConfig.twilightForestCharmsRequireBauble && ModConfig.enableGravestoneModule)
                || (ModConfig.twilightForestCharmsRequireBauble
                && !hasClass("baubles.api.BaublesApi")))) {
            mixins.add("early.twilightforest.MixinTFEventListener_GravestoneCharm");
        }
        if (hasLegendGearClass()) {
            mixins.add("early.legendgear.MixinEntityFallingBlock_StarryOverlay");
            mixins.add("early.legendgear.MixinEntityLightningBolt_StruckGround");
        }
        // This loader is queried before the normal Forge config pass.  Do not
        // gate the book-pile hooks on ModConfig here: the default JVM value is
        // false at that point, so the placement mixin would never load even
        // when EnableBookPiles is true.  The hooks perform their runtime
        // config check after ModConfig has been initialized.
        mixins.add("early.MixinItem_BookPilePlacement");
        if (cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT) {
            mixins.add("early.MixinEntityRenderer_FloatingBookPilePick");
        }
        mixins.add("early.MixinEntityLivingBase_CreepsScale");
        mixins.add("early.MixinEntityWaterMob_Breath");
        mixins.add("early.MixinEntityLivingBase_SuffocationBreath");
        mixins.add("early.MixinEntityLivingBase_EnemyArmor");
        mixins.add("early.MixinArmorProperties_ArmorCap");
        if (com.voidsrift.riftflux.pigs.PigsConfig.enableModule) {
            mixins.add("early.MixinEntityPig_Pet");
            if (cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT) {
                mixins.add("early.MixinRendererLivingEntity_PigHelmet");
                mixins.add("early.MixinModelQuadruped_PigSitting");
            }
        }
        mixins.add("early.MixinEntity_CreepsScaleSize");
        if (ModConfig.enableGravestoneModule) {
            mixins.add("early.MixinBlockSnow_NoGravestoneSnow");
            mixins.add("early.MixinSlotCrafting_GravestoneChisel");
            if (cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT) {
                mixins.add("early.MixinRendererLivingEntity_GhostPets");
                mixins.add("early.MixinModelRenderer_GhostPetPivots");
            }
        }
        if (hasClass("Reika.ChromatiCraft.Block.BlockDecoPlant")) {
            mixins.add("early.chromaticraft.MixinBlockDecoPlant_SafePlantCheck");
        }
        if (ModConfig.allowSugarcaneInWater
                || ModConfig.fixGeoStrataCrystalSpikeWaterlogging
                || ModConfig.enableGravestoneModule && ModConfig.waterlogGravestones
                || ModConfig.enableHeartCrystalModule && ModConfig.waterlogHeartCrystals) {
            mixins.add("early.MixinBlock_LiquidloggedCollision");
            mixins.add("early.MixinRenderBlockFluid_LiquidloggedSides");
            mixins.add("early.MixinBlockFluidClassic_LiquidloggedQuanta");
        }
        if (ModConfig.enableGravestoneModule
                && cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT
                && hasClass("codechicken.nei.NEIServerUtils")) {
            mixins.add("early.nei.MixinNEIServerUtils_GravestoneNBTRecipes");
        }
        if (ModConfig.enableTerraArtsModule
                && cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT) {
            mixins.add("early.MixinEntityRenderer_TerraArtsNightVision");
        }
        if (ModConfig.enableTerraArtsModule) {
            // Walking accessories add a real collision surface to fluid tops;
            // this replaces the old post-movement position snap.
            mixins.add("early.MixinBlock_TerraArtsFluidWalking");
            // Keep Ankh potion effects present and ticking down, but suppress
            // their behaviour while the server-side Ankh latch is active.
            mixins.add("early.MixinPotionEffect_TerraArtsAnkh");
            mixins.add("early.MixinEntityLivingBase_TerraArtsAnkh");
        }
        if (ModConfig.enableClaySoldiersModule
                && cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT
                && hasClass("de.sanandrew.mods.claysoldiers.client.render.EntityRendererClayCam")) {
            mixins.add("early.claysoldiers.MixinEntityRendererClayCam_MatrixStackGuard");
        }
        if (ModConfig.shearsDamageOnAnyBlock) {
            mixins.add("early.MixinItemShears_DamageAnyBlock");
        }
        if (ModConfig.woolRequireShears) {
            mixins.add("early.MixinBlock_WoolShearsOnly");
        }
        if (ModConfig.disableFalseCrashImprover) {
            mixins.add("early.MixinCrashReport_NoFalseCrashImprover");
        }
        if (ModConfig.enableSafeEntityTick) {
            mixins.add("early.MixinEntitySafeTick");
            mixins.add("early.MixinWorldSafeEntityTick");
        }
        if (hasClass("rtg.world.gen.ChunkProviderRTG")
                && hasClass("rtg.config.rtg.ConfigRTG")
                && hasField("rtg.config.rtg.ConfigRTG", "generateVillages", "Z")
                && hasField("rtg.config.rtg.ConfigRTG", "generateScatteredFeatures", "Z")
                && hasMethod("rtg.config.rtg.ConfigRTG", "init", "(Ljava/io/File;)V")) {
            mixins.add("early.rtg.MixinConfigRTG_DiversityFlags");
            mixins.add("early.rtg.MixinChunkProviderRTG_DiversityStructures");
        }
        mixins.add("early.MixinFMLProxyPacket_NullDispatcherReject");
        if (ModConfig.reworkVillageGolems) {
            mixins.add("early.MixinVillageGolemBlock");
            mixins.add("early.MixinStructureStartVillageSpawn");
        }
        if (ModConfig.disableWitchingGadgetsVillageHouseGeneration
                && hasClass("witchinggadgets.WitchingGadgets")) {
            mixins.add("early.witchinggadgets.MixinWitchingGadgets_DisableVillageHouse");
        }
        if (ModConfig.disableSleepRainClear) {
            mixins.add("early.DisableSleepRainClear");
        }
        if (ModConfig.enableChronosModule) {
            mixins.add("early.MixinWorld_ChronosState");
            mixins.add("early.MixinWorldServer_ChronosTime");
            if (cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT) {
                mixins.add("early.MixinWorldClient_ChronosTime");
            }
        }
        mixins.add("early.MixinMobSpawnerBaseLogic_SpawnCap");
        if (ModConfig.mobSpawnerActivationCheckInterval > 1 || ModConfig.mobSpawnerMaxNearbyMobs >= 0) {
            mixins.add("early.MixinMobSpawnerBaseLogic_Performance");
        }
        if (ModConfig.jukeboxAutoLoopEnabled || ModConfig.jukeboxRedstoneRestartEnabled) {
            mixins.add("early.MixinTileEntityJukebox_LoopState");
        }
        if (ModConfig.jukeboxAutoLoopEnabled) {
            mixins.add("early.MixinBlockJukebox_LoopTick");
        }
        if (ModConfig.jukeboxRedstoneRestartEnabled) {
            mixins.add("early.MixinWorld_JukeboxRedstoneRestart");
        }
        if (ModConfig.pulseLockedHoppers) {
            mixins.add("early.MixinTileEntityHopper_PulseLocked");
            mixins.add("early.MixinBlockHopper_PulseLocked");
        }
        if (ModConfig.enableFullExplosionDrops) {
            mixins.add("early.MixinTNT");
        }
        if (ModConfig.protectItemsFromExplosions) {
            mixins.add("early.MixinExplosionKeepItems");
        }
        if (ModConfig.explosionsIgnoreThinPlantsForExposure) {
            mixins.add("early.MixinWorld_ExplosionDensityIgnoresPlants");
        }
        if (ModConfig.disableBonemeal) {
            mixins.add("early.MixinItemDye_DisableBonemeal");
        }
        // Always apply these small mixins. Their runtime config checks keep
        // them inert when disabled and avoid selecting them before the normal
        // mod config has finished loading.
        mixins.add("early.MixinBlockDoublePlant_AnySupport");
        mixins.add("early.MixinBlockBush_AnySupport");
        mixins.add("early.MixinBlockBushSupportOverrides_AnySupport");
        mixins.add("early.MixinBlockBushStayOverrides_AnySupport");
        mixins.add("early.MixinItemSeeds_AnySupport");
        mixins.add("early.MixinBiomeGenBase_WorldGenContext");
        if (ModConfig.enableRiftRoses) {
            mixins.add("early.MixinWorldGenFlowers_RiftRose");
        }
        if (ModConfig.allowPumpkinsOnAnyBlock) {
            mixins.add("early.MixinBlockPumpkin_AnySupport");
        }
        mixins.add("early.MixinBlock_PlayerPlacedBushMarker");
        mixins.add("early.MixinItemBlock_PlayerPlacedBushMarker");
        if (cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT) {
            mixins.add("early.MixinItemBlock_AnySupportPrecheck");
        }
        mixins.add("early.MixinBlockTorch_AnySupport");
        if (ModConfig.deathRespawnDelaySeconds > 0) {
            mixins.add("early.MixinNetHandlerPlayServer_RespawnDelay");
        }
        mixins.add("early.MixinWorldProvider_InitialMoonPhase");
        mixins.add("early.MixinWorldServer_ConfiguredMobDimensions");
        mixins.add("accessor.EntityCustomDataAccessor");
        mixins.add("early.MixinEnumCreatureType_MobCap");
        mixins.add("early.MixinSpawnerAnimals_PassControl");
        if (ModConfig.wrongUseSingleDurability) {
            mixins.add("early.MixinItemStack_WrongUseDurability");
        }
        if (ModConfig.invincibleOwnedMobs ) {
            mixins.add("early.MixinEntityLivingBase_PetInvincibility");
        }
        mixins.add("early.MixinEntityPlayer_AttackDismount");
        mixins.add("early.MixinEntityLivingBase_PlayerAttackDismount");
        mixins.add("early.MixinEntity_TntCarry");
        mixins.add("early.MixinEntityLivingBase_TitanBandCarry");
        mixins.add("early.MixinEntityTNTPrimed_TntCarryInteraction");
        mixins.add("early.MixinEntityAnimal_PetSeatDismount");
        if (ModConfig.enableBetterStorageModule) {
            mixins.add("early.betterstorage.MixinEntityLiving_BackpackWearer");
        }
        // Shared client metadata hook: pet knockdown and ToroHealth healing numbers.
        if (ModConfig.enablePetKnockdownSystem
                || ModConfig.enableToroHealthModule && ModConfig.toroHealthShowDamageParticles) {
            mixins.add("early.MixinDataWatcher_EntitySync");
        }
        if (ModConfig.enablePetKnockdownSystem) {
            mixins.add("early.MixinEntity_PetKnockdownMovement");
            mixins.add("early.MixinEntityLivingBase_PetKnockdown");
            mixins.add("early.MixinEntityLiving_PetKnockdownAI");
            mixins.add("early.MixinEntityAITarget_PetKnockdown");
            mixins.add("early.MixinEntityCreature_PetKnockdownTarget");
            mixins.add("early.MixinEntityLivingBase_PetOwnerMeleeProtection");
            mixins.add("early.MixinEntityTameable_PetKnockdown");
        }
        if (ModConfig.enablePetRosterSystem) {
            mixins.add("early.MixinEntityLivingBase_PetRosterRuntime");
            mixins.add("early.MixinEntityLiving_PetRosterIdentity");
            mixins.add("early.MixinEntityTameable_PetRosterIdentity");
            mixins.add("early.MixinEntityHorse_PetRosterIdentity");
            mixins.add("early.MixinEntityAIFollowOwner_PetBehavior");
            mixins.add("early.MixinEntityAIFollowOwner_LeafTeleport");
            mixins.add("early.MixinEntityAIWander_PetBoundary");
            mixins.add("early.MixinEntityCreature_PetRosterTarget");
        }
        if (ModConfig.enablePetKnockdownSystem) {
            mixins.add("early.MixinEntityWolf_PetKnockdownAnimation");
        }
        if (ModConfig.enableWolfArmourStorageModule) {
            mixins.add("accessor.wolfarmor.EntityTameableAccessor");
            mixins.add("early.wolfarmor.MixinEntityWolf_WolfArmourStorage");
            mixins.add("early.wolfarmor.MixinEntityLivingBase_WolfArmourStorage");
        }
        if (ModConfig.preventLeadsBreaking) {
            mixins.add("early.MixinEntityLiving_NoLeadBreaking");
        }
        if (ModConfig.preventLeashedMobFallDamage) {
            mixins.add("early.MixinEntityLivingBase_LeashedFallDamage");
        }
        if (ModConfig.unsilenceCoveredNoteBlocks) {
            mixins.add("early.MixinTileEntityNote_UncoveredSound");
        }
        mixins.add("early.MixinEntityArrow_NoRandomSpread");
        if (ModConfig.enableThornsArmorTweaks) {
            mixins.add("early.MixinEnchantmentThorns_NoExtraDurability");
            mixins.add("early.MixinEnchantment_ThornsAnyArmorTable");
        }
        if (ModConfig.enablePetRosterSystem || ModConfig.teleportOwnedPetsFromUnloadedChunks) {
            mixins.add("early.MixinChunk_TeleportOwnedPetsOnUnload");
        }
        if (ModConfig.enableMeleeDamageTooltip) {
            mixins.add("early.MixinTooltip");
        }
        if (ModConfig.chromatiCraftNetherBedrockBreakableLikeObsidian) {
            mixins.add("early.MixinBlock_NetherBedrockHardness");
        }
        if (ModConfig.preventBlockBreakingResetOnHeldItemChange) {
            mixins.add("early.MixinItemInWorldManager_LegacyBreakProgress");
        }
        // Placed TNT must be intercepted before ItemInWorldManager removes the
        // block.  The handler itself checks the runtime config and held item.
        mixins.add("early.MixinItemInWorldManager_TntIgnition");
        mixins.add("early.MixinPotionEffect_ReadExtendedIds");
        if (hasClass("Reika.DragonAPI.Instantiable.Event.ApplyPotionEvent")) {
            mixins.add("early.dragonapi.MixinApplyPotionEvent_ValidatePotion");
        }
        if (cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT) {
            if (ModConfig.enableWolfArmourStorageModule) {
                mixins.add("accessor.wolfarmor.ModelWolfAccessor");
                mixins.add("early.wolfarmor.MixinRendererLivingEntity_WolfArmourStorage");
            }
            mixins.add("early.MixinRenderArrow_HideCenteredSpawn");
            mixins.add("early.MixinRender_NameTagBackground");
            mixins.add("early.MixinRendererLivingEntity_NameTagBloomExclusion");
            if (ModConfig.enablePetKnockdownSystem) {
                mixins.add("early.MixinRendererLivingEntity_PetKnockdown");
            }
            mixins.add("early.MixinRenderTNTPrimed_ThrownSpin");
            if (ModConfig.enableBeta18SwampColors) {
                mixins.add("early.MixinBiomeGenSwamp_Beta18Colors");
            }
            if (ModConfig.enableBeta18SwampWaterColor) {
                mixins.add("early.MixinBiomeGenBase_Beta18SwampWater");
            }
            if (ModConfig.fixUnderwaterMobDarkening) {
                mixins.add("early.MixinEntity_RiftFluxUnderwaterBrightness");
            }
            if (ModConfig.enableInvasionModule) {
                mixins.add("early.MixinRendererLivingEntity_InvasionNormals");
            }
            if (ModConfig.enablePostProcessing) {
                mixins.add("early.MixinEntityRenderer_PostProcessBeforeHud");
            }
            if (hasClass("me.kimovoid.tweakimo.Tweakimo")) {
                mixins.add("early.tweakimo.MixinGuiIngameForge_HideMountPromptOverlay");
            }
            if (hasClass("Reika.DragonAPI.Instantiable.Event.Client.RenderBlockAtPosEvent")
                    && ModConfig.optimizeDragonAPIBlockRenderFastPaths) {
                mixins.add("early.dragonapi.MixinRenderBlockAtPosEvent_FastPath");
            }
            if (hasClass("Reika.DragonAPI.Instantiable.Event.Client.EntityRenderingLoopEvent")
                    && ModConfig.optimizeDragonAPIEntityRenderLoopFastPaths) {
                mixins.add("early.dragonapi.MixinEntityRenderingLoopEvent_FastPath");
            }
            if (hasClass("Reika.DragonAPI.Extras.ThrottleableEffectRenderer")
                    && (ModConfig.optimizeDragonAPIParticleRenderFastPaths
                    || ModConfig.limitDragonAPIParticleRenderDistance)) {
                mixins.add("early.dragonapi.MixinThrottleableEffectRenderer_VanillaParticleLoop");
            }
            if (hasClass("Reika.ChromatiCraft.ChromaClientEventController")) {
                if (ModConfig.removeChromatiCraftItemSuffix) {
                    mixins.add("early.chromaticraft.MixinItemStack_RemoveItemSuffix");
                }
                if (ModConfig.optimizeChromatiCraftRenderEventFastPaths) {
                    mixins.add("early.chromaticraft.MixinChromaClientEventController_OptimizeClientRenderHooks");
                }
            }
            if (hasClass("Reika.ChromatiCraft.Auxiliary.Render.WorldRenderIntercept")
                    && ModConfig.optimizeChromatiCraftWorldShaderDispatch) {
                mixins.add("early.chromaticraft.MixinWorldRenderIntercept_FastPath");
                mixins.add("early.chromaticraft.MixinShaderRegistry_ChromatiCraftFastPath");
            }
            if (hasClass("Reika.ChromatiCraft.Auxiliary.Render.FullScreenOverlayRenderer")) {
                mixins.add("early.MixinMinecraft_ClearChromaPylonOverlayOnWorldChange");
            }
        }
        if (hasClass("Reika.ChromatiCraft.Auxiliary.RecipeManagers.RecipesCastingTable")
                && hasClass("Reika.ChromatiCraft.Auxiliary.RecipeManagers.CastingRecipes.Tiles.FabricatorRecipe")) {
            if (ModConfig.disableChromatiCraftItemFabricator) {
                mixins.add("early.chromaticraft.MixinRecipesCastingTable_DisableFabricatorRecipe");
            }
            if (cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT
                    && hasClass("codechicken.nei.api.API")
                    && hasClass("Reika.ChromatiCraft.ModInterface.NEI.NEIChromaConfig")
                    && hasClass("Reika.ChromatiCraft.ModInterface.NEI.FabricatorHandler")) {
                // NEIChromaConfig eagerly constructs FabricatorHandler before a
                // client player exists. Keep its constructor safe on every
                // config setting; the registration redirect below still
                // controls whether the handler is exposed to NEI.
                // ChromatiFixes replaces loadTransferRects() with a safe
                // implementation of its own. Applying both mixins makes the
                // redirect target disappear and turns an optional compatibility
                // optimization into a fatal client startup error.
                if (!hasClass(CHROMATIFIXES_FABRICATOR_HANDLER_MIXIN)) {
                    mixins.add("early.chromaticraft.MixinFabricatorHandler_SafeTransferRects");
                }
                if (ModConfig.disableChromatiCraftItemFabricator) {
                    mixins.add("early.chromaticraft.MixinNEIChromaConfig_DisableFabricatorHandler");
                }
            }
        }
        if (ModConfig.optimizeChromatiCraftCliffsChunkGeneration) {
            if (hasClass("Reika.ChromatiCraft.World.IWG.GlowingCliffsAuxGenerator")) {
                mixins.add("early.chromaticraft.MixinGlowingCliffsAuxGenerator_SkipIrrelevantChunks");
            }
            if (hasClass("Reika.ChromatiCraft.World.IWG.CaveIndicatorGenerator")) {
                mixins.add("early.chromaticraft.MixinCaveIndicatorGenerator_SkipIrrelevantChunks");
            }
        }
        if (hasClass("Reika.ChromatiCraft.Block.Worldgen.BlockStructureShield")
                && ModConfig.chromatiCraftNetherStructureShieldBreakableLikeObsidian) {
            mixins.add("early.chromaticraft.MixinBlockStructureShield_NetherBreakable");
            mixins.add("early.chromaticraft.MixinBlock_ChromatiCraftShieldBreakSpeed");
        }
        if (hasClass("Reika.ChromatiCraft.World.Nether.NetherStructures")) {
            mixins.add("early.chromaticraft.MixinNetherStructures_Configurable");
        }
        if (hasClass("Reika.ChromatiCraft.World.Nether.NetherStructureGenerator")) {
            mixins.add("early.chromaticraft.MixinNetherStructureGenerator_HolesConfig");
        }
        if (hasClass("Reika.ChromatiCraft.World.Nether.LavaRiverGenerator")) {
            mixins.add("early.chromaticraft.MixinLavaRiverGenerator_Configurable");
        }
        if (ModConfig.configurableWaterLakeYLevels) {
            mixins.add("early.MixinChunkProviderGenerate_ConfigurableWaterLakeY");
        }
        if (ModConfig.lapisOnlyUnderOceans) {
            mixins.add("early.MixinBiomeDecorator_LapisOnlyUnderOceans");
        }
        if (ModConfig.enableWheatfieldBiome) {
            mixins.add("early.MixinWorldGenLakes_SkipWheatfield");
            mixins.add("early.MixinMapGenStructure_NoWheatfieldStructures");
        }
        if (ModConfig.enableArmorMixin) {
            mixins.add("early.MixinArmorProperties");
        }
        if (ModConfig.changeArmorBarAmount) {
            mixins.add("early.MixinForgeHooks");
        }
        if (ModConfig.enableBedChill || ModConfig.enableChronosModule) {
            mixins.add("early.MixinBedChill$NoSleepSkip");
        }
        if (ModConfig.enableBedChill) {
            mixins.add("early.MixinBedChill$AnyTimeSleep");
            if (cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT) {
                mixins.add("early.MixinBedChill$NoSleepFade");
            }
        }
        if (ModConfig.enableItemPickupStar) {
            mixins.add("early.MixinItemPickupStar");             // client draw/hover-clear
            mixins.add("early.MixinInventoryPlayer_PickupStar");  // server: tell the client which slots grew
            mixins.add("early.MixinContainer_PickupStar");        // client: server slot updates
            mixins.add("early.MixinPlayerControllerMP_PickupStar"); // client: the player's own clicks
            // Legacy: items starred by older versions still carry the riftflux_new tag; keep them stacking.
            mixins.add("early.MixinItemStackTagEqual");
            mixins.add("early.MixinInventoryPlayerMergeIgnoreStarTags");
        }
        // Satchels
        mixins.add("early.satchels.MixinEntityPlayer");
        mixins.add("early.satchels.MixinInventoryPlayer");
        mixins.add("early.satchels.MixinInventoryBaubles_CarrierChanges");
        mixins.add("early.baubles.MixinEventHandlerEntity_BaublesInventoryRebind");
        mixins.add("early.baubles.MixinPlayerHandler_BaublesInventoryRebind");
        mixins.add("early.satchels.MixinItemInWorldManager");
        if (cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT) {
            mixins.add("early.satchels.MixinPlayerControllerMP");
            // Carrier setter callbacks also rebuild Satchels when inventory
            // mirrors are hidden, so packet mutations must always be queued.
            mixins.add("accessor.baubles.PacketSyncBaubleAccessor");
            if (hasField("baubles.common.network.PacketSyncBauble", "initial", "Z")) {
                mixins.add("early.baubles.MixinPacketSyncBauble_BaublesInventoryRebindLegacy");
            } else {
                mixins.add("early.baubles.MixinPacketSyncBauble_BaublesInventoryRebind");
            }
            if (hasClass("makamys.satchels.gui.GuiSatchelsInventory")) {
                mixins.add("early.satchels.MixinGuiSatchelsInventory_HideCraftingText");
            }
        }
        if (ModConfig.enableNewBlockHighlight) {
            mixins.add("early.MixinBlockHighlight");
        }
        if (ModConfig.enableFistDamageBoost || ModConfig.enableStickDamageBonus) {
            mixins.add("early.MixinEntityPlayer_FistStickDamage");
        }
        if (ModConfig.enableHeartCrystalModule) {
            mixins.add("early.heartcrystal.MixinEntityPlayer_HeartCrystalEatParticles");
        }
        if (ModConfig.disableSpecificPotions) {
            mixins.add("early.MixinEntityLivingBase_DisablePotions");
        }
        if (ModConfig.disableTintedSugarcane
                || ModConfig.allowSugarcaneOnAnyBlock
                || ModConfig.allowSugarcaneInWater
                || ModConfig.sugarcaneMaxHeight != 3
                || ModConfig.sugarcaneMaxHeightAboveTopWaterBlock != 3
                || ModConfig.allowHangingSugarcane
                || ModConfig.hangingSugarcaneGrowsWithWaterAboveSupport
                || ModConfig.sugarcaneGrowsWhenSupportHasBlockBelow) {
            mixins.add("early.MixinBlockReed");
        }
        if (ModConfig.allowSugarcaneOnAnyBlock
                || ModConfig.allowSugarcaneInWater
                || ModConfig.sugarcaneGeneratesOnRiverFloors
                || ModConfig.allowHangingSugarcane
                || ModConfig.sugarcaneGrowsWhenSupportHasBlockBelow) {
            mixins.add("early.MixinWorldGenReed_VanillaRules");
        }
        if (ModConfig.enableNetherrackTweak) {
            mixins.add("early.MixinBlock_NoNetherrackDropsOutsideNether");
        }
        if (ModConfig.enableDoorAirPlacement) {
            mixins.add("early.MixinBlockDoor_AirPlacement");
            mixins.add("early.MixinItemDoor_ReplaceTallGrass");
            mixins.add("early.MixinBlock_DoorShiftOnReplaceable");
        }
        if (ModConfig.protectCircuitryFromWater) {
            mixins.add("early.MixinBlockDynamicLiquid_ProtectCircuitryFromWater");
            mixins.add("early.MixinItemBucket_ProtectCircuitryFromWater");
        }
        if (ModConfig.enablePlaceableGunpowder || ModConfig.enableGlowstoneDust) {
            mixins.add("early.MixinItem_PlaceableDust");
        }
        if (ModConfig.mushroomsIgnoreLight) {
            mixins.add("early.MixinBlockMushroom_IgnoreLight");
        }
        if (ModConfig.spidersNoFallDamage || ModConfig.slimesNoFallDamage || ModConfig.slimesNoDrown) {
            mixins.add("early.MixinEntityLivingBase_MobFallAndBreath");
        }
        if (ModConfig.slimesSwim) {
            mixins.add("early.MixinEntitySlime_Swim");
        }
        if (ModConfig.preventWaterGrassDecay) {
            mixins.add("early.MixinBlockGrass_NoWaterDecay");
        }
        if (ModConfig.enablePodzolDirtTexture && cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT) {
            mixins.add("early.MixinBlockDirt_PodzolTextures");
            mixins.add("early.MixinBlockMycelium_BottomDirtTexture");
        }
        if (ModConfig.enableHangingLadders) {
            mixins.add("early.MixinEntityLivingBase_NoLadderWalkSlowdown");
        }
        if (ModConfig.legacyBoatBuoyancy || ModConfig.boatsFallBreakDistance > 0.0F) {
            mixins.add("early.MixinEntityBoat_WaterClimb");
        }
        if (ModConfig.enableTerraArtsModule && ModConfig.terraArtsGoblinTinkererUndergroundSpawning) {
            mixins.add("early.MixinEntityVillager_TinkererTrade");
        }
        if (ModConfig.optimizeMobDespawning) {
            mixins.add("early.MixinEntityLiving_DespawnInterval");
        }
        if (ModConfig.optimizeMobEquipmentChecks) {
            mixins.add("early.MixinEntityLivingBase_EquipmentCheckInterval");
            mixins.add("early.MixinEntityLiving_EquipmentChanged");
        }
        // Survival tweaks: each hook is only applied when its feature is configured away from vanilla.
        boolean riftfluxXpScaling = ModConfig.experienceScalingEnabled;
        boolean riftfluxRestrictedDrops = ModConfig.restrictedMobDropsEnabled && ModConfig.restrictedMobDrops.length > 0;
        if (riftfluxXpScaling) {
            mixins.add("early.MixinEntityPlayer_ExperienceScale");
            mixins.add("early.MixinBlock_ExperienceSource");
            mixins.add("early.MixinSlotFurnace_ExperienceSource");
            mixins.add("early.MixinEntityFishHook_ExperienceSource");
            mixins.add("early.MixinEntityAIMate_ExperienceSource");
            mixins.add("early.MixinEntityVillager_ExperienceSource");
            mixins.add("early.MixinEntityExpBottle_ExperienceSource");
        }
        if (riftfluxXpScaling || ModConfig.xpOrbLifespan != 6000) {
            mixins.add("early.MixinEntityXPOrb_Tweaks");
        }
        if (riftfluxXpScaling || riftfluxRestrictedDrops) {
            mixins.add("early.MixinEntityLivingBase_DeathContext");
        }
        boolean riftfluxExplosionLifespan = ModConfig.itemLifespanExplosion != 6000
                || ModConfig.itemLifespanTnt != 6000 || ModConfig.itemLifespanCreeper != 6000;
        if (ModConfig.itemLifespanGround != 6000 || riftfluxExplosionLifespan) {
            mixins.add("early.MixinEntityItem_Lifespan");
        }
        if (riftfluxExplosionLifespan) {
            mixins.add("early.MixinExplosion_DropLifespan");
        }
        if (ModConfig.armorSpeedPenaltyPerPoint > 0.0D) {
            mixins.add("early.MixinEntityLivingBase_ArmorWeight");
            mixins.add("early.MixinEntityPlayerMP_ArmorWeightGameMode");
        }
        if (ModConfig.droppedItemDetailDistance > 0
                && cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT) {
            mixins.add("early.MixinRenderItem_DroppedItemDetail");
        }
        mixins.add("early.MixinEntity_NoUnderwaterLivingDismount");
        mixins.add("early.MixinEntityEnderPearl_KeepMount");
        mixins.add("early.MixinCommandTeleport_KeepMount");
        mixins.add("early.MixinNetHandlerPlayServer_TeleportMount");
        mixins.add("early.MixinEntityLivingBase_DismountingState");
        if (ModConfig.playerOnlyHurtSound) {
            mixins.add("early.MixinEntityLivingBase_CustomPlayerHurtSoundServer");
            if (cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT) {
                mixins.add("early.MixinEntityLivingBase_CustomPlayerHurtSound");
            }
        }
        mixins.add("early.MixinEntityPainting_ExtraArt");
        mixins.add("early.MixinS10PacketSpawnPainting_TitleLength");
        if (ModConfig.enablePaintingAirPlacement) {
            mixins.add("early.MixinEntityHanging_PaintingAirPlacement");
        }
        if (ModConfig.enablePaintingSelection) {
            mixins.add("early.MixinItemHangingEntity_PaintingSelection");
        }
        if (ModConfig.enableFenceTextureModule) {
            mixins.add("early.MixinBlockFence_InfdevPlusConnection");
        }
        if (ModConfig.disableFencePumpkinConnections) {
            mixins.add("early.MixinBlockFence_NoPumpkinConnections");
        }
        if (ModConfig.enableJackOLanternHelmet) {
            mixins.add("early.MixinItem_JackOLanternHelmet");
            mixins.add("early.MixinEntityLiving_JackOLanternArmorPosition");
            mixins.add("early.MixinEntityEnderman_JackOLanternNoAggro");
        }
        if (ModConfig.enableRiftExplorerModule) {
            mixins.add("early.MixinEntityLiving_NoRiftChestPickup");
            mixins.add("early.MixinEntity_RiftChestRandomMobState");
        }
        // Invoker only (no injection): used by both Legend Gear loot handlers.
        mixins.add("early.MixinEntityLivingBase_ExperienceInvoker");
        mixins.add("early.MixinEntityArrow_FlightAccessor");
        if (ModConfig.legendGearEnableLegacyLegendGear) {
            mixins.add("early.legendgear.MixinEntityLivingBase_StarbeamJumpAccessor");
            mixins.add("early.legendgear.MixinContainer_MagicMirrorScan");
            mixins.add("early.legendgear.MixinBlockRedstoneComparator_LegacyPedestal");
            if (cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT) {
                mixins.add("early.legendgear.MixinGuiIngame_StarbeamMountPrompt");
            }
        }
        if (cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT) {
            mixins.add("accessor.GuiChatAccessor");
            mixins.add("accessor.GuiNewChatAccessor");
            mixins.add("accessor.GuiIngameHighlightAccessor");
            mixins.add("accessor.GuiScreenAccessor");
            mixins.add("accessor.GuiContainerAccessor");
            mixins.add("accessor.GuiContainerCreativeSlotAccessor");
            mixins.add("accessor.GuiYesNoAccessor");
            mixins.add("accessor.ModelBoxAccessor");
            mixins.add("accessor.PlayerControllerMPAccessor");
            mixins.add("accessor.ChunkCacheAccessor");
            mixins.add("accessor.MinecraftAccessor");
            if (hasClass(ANGELICA_WORLD_SLICE)) {
                mixins.add("accessor.angelica.WorldSliceAccessor");
            }
            if (ModConfig.enableFenceTextureModule) {
                mixins.add("early.MixinBlockFence_InfdevPlusTexture");
            }
            if (ModConfig.enableEarthworksModule) {
                mixins.add("early.MixinRenderBlocks_EarthworksWall");
                if (hasClass(MCPATCHER_CTM_UTILS)) {
                    mixins.add("early.angelica.MixinRenderBlocks_EarthworksWallCTM");
                }
            }
            if (ModConfig.directionalCrossedPlantRenderingByPlacement) {
                mixins.add("early.MixinRenderBlocks_DirectionalCrossedPlants");
            }
            if (ModConfig.allowSugarcaneInWater || ModConfig.fixGeoStrataCrystalSpikeWaterlogging
                    || ModConfig.enableGravestoneModule && ModConfig.waterlogGravestones
                || ModConfig.enableHeartCrystalModule && ModConfig.waterlogHeartCrystals) {
                mixins.add("early.MixinChunkCache_WaterloggedFluidAccess");
                if (hasClass(ANGELICA_WORLD_SLICE)) {
                    mixins.add("early.angelica.MixinWorldSlice_WaterloggedFluidAccess");
                }
                if (hasClass(FLUIDLOGGED_FL_UTIL)) {
                    mixins.add("early.fluidlogged.MixinFLUtil_WaterloggedLookup");
                } else {
                    mixins.add("early.MixinRenderBlocks_WaterloggedFluidLookup");
                }
            }
            if (ModConfig.allowSugarcaneInWater
                    || ModConfig.enableGravestoneModule && ModConfig.waterlogGravestones
                || ModConfig.enableHeartCrystalModule && ModConfig.waterlogHeartCrystals) {
                mixins.add("early.MixinBlock_SugarcaneWaterRenderPass");
                mixins.add("early.MixinWorldRenderer_SugarcaneWaterRenderPass");
                mixins.add("early.MixinRenderBlocks_SugarcaneWaterlogging");
            }
            if (ModConfig.allowSugarcaneInWater || ModConfig.fixGeoStrataCrystalSpikeWaterlogging
                    || ModConfig.enableGravestoneModule && ModConfig.waterlogGravestones
                || ModConfig.enableHeartCrystalModule && ModConfig.waterlogHeartCrystals) {
                mixins.add("early.MixinWorld_SupportedFluidLookup");
            }
            mixins.add("early.MixinRenderBlocks_TorchAllFaces");
            if (ModConfig.betterTorchTexture) {
                mixins.add("early.MixinBlock_TorchTextureOverride");
            }
            if (ModConfig.enableJackOLanternHelmet) {
                mixins.add("early.MixinGuiIngame_JackOLanternBlur");
            }
            mixins.add("early.MixinRenderGlobal_SunriseTint");
            mixins.add("early.MixinRenderGlobal_EntityBloom");
            if (com.voidsrift.riftflux.mist.MistConfig.enabled) {
                mixins.add("early.MixinRenderGlobal_MistSkyFog");
            }
            mixins.add("early.MixinEntityRenderer_BlackNightFog");
            mixins.add("early.MixinEntityRenderer_BetaStyleFogDistance");
            if (com.voidsrift.riftflux.mist.MistConfig.enabled) {
                // Mist.Enabled is the real switch for Mist rendering: with it off none of these hooks (including the
                // ones that rewrite Angelica's fixed-function shaders) are applied.
                mixins.add("early.MixinRenderManager_MistObjectFog");
                mixins.add("early.MixinRenderSpider_MistEyes");
                mixins.add("early.MixinRender_MistShadow");
                mixins.add("early.MixinTileEntityRendererDispatcher_MistObjectFog");
            }
            if (hasClass("thaumcraft.common.lib.world.biomes.BiomeGenEerie")
                    && hasClass("thaumcraft.common.lib.world.biomes.BiomeGenTaint")) {
                mixins.add("early.thaumcraft.MixinBiomeGenEerie_Atmosphere");
                mixins.add("early.thaumcraft.MixinBiomeGenTaint_Atmosphere");
                mixins.add("early.thaumcraft.MixinWorld_ThaumcraftBiomeAtmosphere");
            }
            mixins.add("early.MixinWorld_BetaStyleCloudColor");
            mixins.add("early.MixinRenderGlobal_CloudTimeFade");
            if (!hasClass("com.gtnewhorizons.angelica.render.CloudRenderer")) {
                mixins.add("early.MixinTessellator_CloudStarBrightness");
            }
            mixins.add("early.MixinEntityRenderer_CloudRendering");
            if (hasClass("com.gtnewhorizons.angelica.render.CloudRenderer")) {
                mixins.add("early.angelica.MixinAngelicaCloudRenderer_CloudTimeFade");
            }
            if (hasClass("com.gtnewhorizons.angelica.hudcaching.HUDCaching")) {
                mixins.add("early.angelica.MixinAngelicaHUDCaching_DisplayListSafety");
            }
            if (hasClass(ANGELICA_FOG_SERVICE)) {
                mixins.add("early.angelica.MixinAngelicaFogService_BetaStyleFog");
            }
            if (com.voidsrift.riftflux.mist.MistConfig.enabled && hasClass(ANGELICA_FOG_STATE)) {
                mixins.add("early.angelica.MixinAngelicaFogState_RadialDistance");
            }
            if (com.voidsrift.riftflux.mist.MistConfig.enabled && hasClass(ANGELICA_VERTEX_SHADER_GENERATOR)) {
                mixins.add("early.angelica.MixinAngelicaVertexKey_ObjectFogMode");
                mixins.add("early.angelica.MixinAngelicaVertexShaderGenerator_FogInterpolation");
            }
            if (com.voidsrift.riftflux.mist.MistConfig.enabled && hasClass(ANGELICA_FRAGMENT_SHADER_GENERATOR)) {
                mixins.add("early.angelica.MixinAngelicaFragmentShaderGenerator_FogInterpolation");
            }
            if (com.voidsrift.riftflux.mist.MistConfig.enabled && hasClass(ANGELICA_GEOMETRY_SHADER_GENERATOR)) {
                mixins.add("early.angelica.MixinAngelicaGeometryShaderGenerator_FogInterpolation");
            }
            if (hasClass(BEDDIUM_FOG_STATE_SERVICE)) {
                mixins.add("early.beddium.MixinBeddiumFogStateService_BetaStyleFog");
            }
            if (ModConfig.saveWorldBeforeWindowClose) {
                mixins.add("early.MixinMinecraft_SaveBeforeWindowClose");
            }
            if (ModConfig.preventBlockBreakingResetOnHeldItemChange) {
                mixins.add("early.MixinPlayerControllerMP_NoBreakResetOnHeldItemChange");
            }
            if (ModConfig.asyncWorldSelection) {
                mixins.add("early.MixinGuiSelectWorld_AsyncLoad");
            }
            if (ModConfig.enableBubbleWand) {
                mixins.add("early.MixinEntityPlayerSP_BubbleBlowerMovement");
                mixins.add("early.MixinModelBiped_BubbleBlowerPose");
                mixins.add("early.MixinEntityPlayer_SoapEatParticles");
            }
            if (ModConfig.enableIsometricPhotoMode) {
                mixins.add("early.MixinEntityRenderer_IsometricPhotoMode");
                mixins.add("early.MixinEntityPlayerSP_IsometricPhotoMode");
                mixins.add("early.MixinMinecraft_IsometricPhotoMode");
                mixins.add("early.MixinMovementInputFromOptions_IsometricPhotoMode");
                mixins.add("early.MixinRenderGlobal_IsometricPhotoMode");
                if (hasCeleritasStack()) {
                    mixins.add("early.MixinRenderGlobal_CeleritasPhotoModeDistance");
                }
                if (!hasCeleritasStack()) {
                    mixins.add("early.MixinRenderGlobal_VanillaPhotoModeFallback");
                }
                mixins.add("early.MixinEffectRenderer_IsometricPhotoMode");
                mixins.add("early.MixinBlock_PhotoMode");
                mixins.add("early.MixinBlock_NetherHideBlocks_PhotoMode");
                mixins.add("early.MixinWorldRenderer_PhotoModeBlockFaceCulling");
                mixins.add("early.MixinRenderBlocks_PhotoModeAllFacesBrightness");
                mixins.add("early.MixinRenderBlocks_NetherHideBlocks_PhotoMode");
                if (hasClass(ANGELICA_FOG_SERVICE)) {
                    mixins.add("early.angelica.MixinAngelicaFogService_PhotoMode");
                }
                if (hasClass(BEDDIUM_FOG_STATE_SERVICE)) {
                    mixins.add("early.beddium.MixinBeddiumFogStateService_PhotoMode");
                }
                if (hasClass(ANGELICA_RENDER_SECTION_MANAGER)) {
                    mixins.add("early.angelica.MixinAngelicaRenderSectionManager_PhotoMode");
                }
                if (hasClass(BEDDIUM_RENDER_SECTION_MANAGER)) {
                    mixins.add("early.beddium.MixinBeddiumArchaicRenderSectionManager_PhotoMode");
                }
                if (hasClass("org.embeddedt.embeddium.impl.render.chunk.RenderSectionManager")) {
                    mixins.add("early.angelica.MixinEmbeddiumRenderSectionManager_PhotoMode");
                }
                if (hasClass(ANGELICA_CHUNK_RENDERER)) {
                    mixins.add("early.angelica.MixinAngelicaChunkRenderer_PhotoMode");
                }
                if (hasClass(ANGELICA_CELERITAS_WORLD_RENDERER)) {
                    mixins.add("early.angelica.MixinAngelicaCeleritasWorldRenderer_PhotoMode");
                }
                if (hasClass(BEDDIUM_CELERITAS_WORLD_RENDERER)) {
                    mixins.add("early.beddium.MixinBeddiumCeleritasWorldRenderer_PhotoMode");
                }
                if (hasClass("org.embeddedt.embeddium.impl.render.chunk.DefaultChunkRenderer")) {
                    mixins.add("early.angelica.MixinEmbeddiumDefaultChunkRenderer_PhotoMode");
                }
                if (hasClass(BEDDIUM_SWANSONG_CHUNK_RENDERER)) {
                    mixins.add("early.beddium.MixinBeddiumSwanSongChunkRenderer_PhotoMode");
                }
                if (hasClass(BEDDIUM_SIMPLE_CHUNK_BUILDER_MESHING_TASK)) {
                    mixins.add("early.beddium.MixinBeddiumSimpleChunkBuilderMeshingTask_PhotoModeEdges");
                }
                if (hasClass(ANGELICA_CHUNK_BUILDER_MESHING_TASK)) {
                    mixins.add("early.angelica.MixinAngelicaChunkBuilderMeshingTask_PhotoModeEdges");
                }
                if (hasClass("org.embeddedt.embeddium.impl.render.viewport.frustum.SimpleFrustum")) {
                    mixins.add("early.angelica.MixinEmbeddiumSimpleFrustum_PhotoMode");
                }
                // Angelica 2.2.13 replaced OcclusionCuller#getRenderSection and changed
                // findVisible's signature. Only register the legacy mixin when both
                // bytecode signatures exist; loading it against the new API aborts
                // class transformation before the client can join a world.
                if (hasLegacyEmbeddiumOcclusionCullerApi()) {
                    mixins.add("early.angelica.MixinEmbeddiumOcclusionCuller_PhotoMode");
                }
                if (hasClass("org.embeddedt.embeddium.impl.render.terrain.SimpleWorldRenderer")) {
                    mixins.add("early.angelica.MixinEmbeddiumSimpleWorldRenderer_PhotoMode");
                }
                if (hasClass("org.embeddedt.embeddium.impl.render.chunk.ShaderChunkRenderer")) {
                    mixins.add("early.angelica.MixinEmbeddiumShaderChunkRenderer_PhotoMode");
                }
                if (hasClass("thaumcraft.client.fx.ParticleEngine")) {
                    mixins.add("early.thaumcraft.MixinThaumcraftParticleEngine_PhotoMode");
                }
            }
            mixins.add("early.MixinEntityRenderer_SunriseTint");
            mixins.add("early.MixinEntityRenderer_CreepsCameraShake");
            mixins.add("early.MixinRendererLivingEntity_CreepsScale");
            mixins.add("early.MixinEntityRenderer_VoidFogHeight");
            mixins.add("early.MixinWorldClient_VoidParticleHeight");
            if (ModConfig.enableToroHealthModule && ModConfig.toroHealthShowDamageParticles) {
                mixins.add("early.torohealth.MixinEntityLivingBase_ToroHealth");
            }
            mixins.add("early.MixinRenderPainting_CustomTexture");
            if (ModConfig.enablePaintingSelection) {
                mixins.add("early.MixinPlayerControllerMP_PaintingSelectorOpen");
            }
            if (ModConfig.enableHotbarSelectorTexture) {
                mixins.add("early.MixinGuiIngame_HotbarSelectorTexture");
            }
            if (ModConfig.enableHeldItemTooltipRarityColor) {
                mixins.add("early.MixinGuiIngameForge_HeldItemTooltipColor");
            }
            if (ModConfig.disablePumpkinOverlay) {
                mixins.add("early.MixinGuiIngame_NoPumpkinOverlay");
            }
            if (ModConfig.centerCrosshair) {
                mixins.add("early.MixinGuiIngame_CenteredCrosshair");
            }
            if (ModConfig.disableUnderwaterOverlay) {
                mixins.add("early.MixinItemRenderer_NoUnderwaterOverlay");
            }
            if (ModConfig.enableAsgardShieldModule) {
                mixins.add("early.asgardshield.MixinGuiIngameForge_AsgardAirOffset");
            }
            if (ModConfig.allowChatOnDeathScreen) {
                mixins.add("early.MixinGuiGameOver_AllowChat");
                mixins.add("early.vortex.MixinGuiRuneGameOver_AllowChat");
            }
            if (ModConfig.allowChatOnPauseScreen) {
                mixins.add("early.MixinGuiScreen_AllowPauseMenuChat");
            }
            if (ModConfig.returnToGameOnE
                    && cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT) {
                mixins.add("early.MixinGuiScreen_ReturnToGameOnE");
            }
            if (ModConfig.enableChatSelectionCopy) {
                mixins.add("early.MixinGuiChat_ChatSelection");
            }
            if (ModConfig.enableTerraModule || ModConfig.enableInvasionModule) {
                mixins.add("early.MixinGuiIngame_EyeBossBarColor");
            }
            if (ModConfig.enableCelestialEventTextures || ModConfig.enablePostProcessing) {
                mixins.add("early.MixinRenderGlobal_CelestialEventTextures");
            }
            if (ModConfig.betaStarsEnabled) {
                mixins.add("early.MixinRenderGlobal_BetaStars");
                if (hasClass("jss.notfine.render.RenderStars")) {
                    mixins.add("early.notfine.MixinRenderStars_BetaStars");
                }
            }
            if (ModConfig.betaStarsEnabled || ModConfig.celestialStarColorEvents || ModConfig.clipStarsBelowHorizon) {
                mixins.add("early.mcpatcherforge.MixinRenderGlobal_BetaStarsSkyPass");
            }
            if (ModConfig.betaStarsEnabled) {
                mixins.add("early.mcpatcherforge.MixinSkyRendererLayer_BetaStars");
            }
            if (ModConfig.enablePostProcessing) {
                mixins.add("early.MixinRenderGlobal_PostProcessSkyBloom");
                if (ModConfig.enablePostProcessing && hasClass(MCPATCHER_SKY_RENDERER)) {
                    mixins.add("early.mcpatcherforge.MixinSkyRenderer_PostProcessCelestialExposure");
                }
            }
            if (ModConfig.enablePlacedItem) {
                mixins.add("early.MixinWorld_NoPlacedItemParticles");
                mixins.add("early.MixinWorldClient_NoPlacedItemParticles");
                mixins.add("early.MixinEffectRenderer_PlacedItemDestroyParticles");
                mixins.add("early.MixinEntityLivingBase_NoPlacedItemRunParticles");
            }
            mixins.add("early.MixinNetHandlerPlayClient_WindowItemsClamp");
            mixins.add("early.MixinEffectRenderer_GeoStrataDecoGenParticles");
            boolean hasBackhand = loadedCoreMods.contains("xonin.backhand.coremod.BackhandLoadingPlugin")
                    || hasBackhandClass();
            if (hasBackhand) {
                mixins.add("early.backhand.MixinGuiInventory_BackhandSlot");
                mixins.add("early.backhand.MixinGuiInventoryRucksack_BackhandSlot");
                mixins.add("early.backhand.MixinGuiSatchelsInventory_BackhandSlot");
                mixins.add("early.backhand.MixinGuiContainerCreative_BackhandSlot");
                mixins.add("early.backhand.MixinContainerPlayer_BackhandSlot");
                mixins.add("early.backhand.MixinBackhandUtils_BlockUtilityOffhand");
                if (ModConfig.dualHotbarEnable || battlegearLoaded) {
                    mixins.add("early.backhand.MixinClientEventHandler_DualHotbarSlot");
                }
                if (ModConfig.enableIsometricPhotoMode) {
                    mixins.add("early.backhand.MixinSyncedKeybind_BackhandPhotoMode");
                }
            }
            if (hasLegendGearClass()) {
                mixins.add("early.legendgear.MixinGuiManaBar");
                mixins.add("early.legendgear.MixinRenderBlocks_StarryOverlay");
                mixins.add("early.legendgear.MixinRenderItem_StarryOverlay");
                mixins.add("early.legendgear.MixinItemRenderer_StarryOverlay");
                // Applied Sparklestone needs the second chunk pass even when
                // waterlogging and photo mode are disabled.
                if (!ModConfig.allowSugarcaneInWater
                        && !(ModConfig.enableGravestoneModule && ModConfig.waterlogGravestones)
                        && !(ModConfig.enableHeartCrystalModule && ModConfig.waterlogHeartCrystals)) {
                    mixins.add("early.MixinWorldRenderer_SugarcaneWaterRenderPass");
                }
                if (!ModConfig.enableIsometricPhotoMode && hasClass(ANGELICA_CHUNK_BUILDER_MESHING_TASK)) {
                    mixins.add("early.angelica.MixinAngelicaChunkBuilderMeshingTask_PhotoModeEdges");
                }
            }
            if (ModConfig.dualHotbarEnable && ModConfig.dualHotbarEnablePickBlockImplementation) {
                mixins.add("early.dualhotbar.MixinMinecraft_PickBlock");
            }
        }
        if (ModConfig.dualHotbarEnable && ModConfig.dualHotbarEnablePickBlockImplementation) {
            mixins.add("early.dualhotbar.MixinForgeHooks_PickBlock");
        }
        if (ModConfig.dualHotbarEnable) {
            mixins.add("early.dualhotbar.MixinNetHandlerPlayServer_HeldItemChange");
        }

        if (cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT
                && battlegearLoaded) {
            if ((loadedCoreMods != null
                    && loadedCoreMods.contains("xonin.backhand.coremod.BackhandLoadingPlugin"))
                    || hasBackhandClass()) {
                mixins.add("early.battlegear.MixinBattlegearRenderHelper_Backhand");
                mixins.add("early.battlegear.MixinItemRenderer_BattlegearBackhandSwing");
                mixins.add("early.backhand.AccessorItemRenderer_BattlegearBackhand");
                mixins.add("early.backhand.MixinBackhandItemRendererHooks_BattlegearFirstPerson");
            }
            // Backhand's Battlegear path leaves empty fists to Battlegear, so
            // keep the real-left-arm correction active in the combined setup.
            mixins.add("early.battlegear.MixinBattlegearRenderHelper_LeftArm");
            mixins.add("early.battlegear.MixinBattlegearRenderHelper_ThirdPersonOffhand");
            mixins.add("early.battlegear.MixinBattlegearRenderHelper_ShieldPosition");
            mixins.add("early.battlegear.MixinBowRenderer_InventoryArrows");
            mixins.add("early.battlegear.MixinBattlegearRenderHelper_SheathedDagger");
        }

        // Keep these hooks installed whenever Battlegear is present.  The
        // setting is checked inside the hook, so a config reload can enable
        // the behavior without requiring a different early-mixin set during
        // class transformation (when the config may not have been loaded
        // yet).
        if (cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT
                && battlegearLoaded) {
            mixins.add("early.battlegear.MixinMinecraft_BattlegearNumberKeys");
            mixins.add("early.battlegear.MixinBattlegearClientTick_NumberKeys");
            mixins.add("early.battlegear.MixinBattlegearClientTick_MenuToggle");
            mixins.add("early.battlegear.MixinBattlegearClientTick_ShieldBash");
            mixins.add("early.battlegear.MixinBattlegearClientTick_OffhandAttack");
        }

        // RiftFlux's Battlegear integration targets the normal dedicated-slot
        // API. Battlegear-for-Backhand omits that API, so none of these hooks
        // should be registered for that fork.
        if (battlegearLoaded) {
            if (cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT) {
                mixins.add("early.battlegear.MixinMinecraft_BattlegearShieldBash");
                // Keep hook installed whenever Battlegear is loaded. Config is
                // checked at runtime because early mixin discovery can happen
                // before RiftFlux reads ModConfig.
                mixins.add("early.battlegear.MixinMinecraft_BattlegearOffhandAttack");
                mixins.add("early.battlegear.MixinBattlemodeHookContainerClass_OffhandSwing");
            }
            // Apply the same reduced hurt-immunity window to Battlegear's
            // main-hand and off-hand attacks when both weapon slots are used.
            mixins.add("early.battlegear.MixinEntityPlayer_BattlegearDualWieldIFrames");
            mixins.add("early.battlegear.MixinBattlegearUtils_DualWieldIFrames");
            if ((loadedCoreMods != null
                    && loadedCoreMods.contains("xonin.backhand.coremod.BackhandLoadingPlugin"))
                    || hasBackhandClass()) {
                mixins.add("early.battlegear.MixinNetHandlerPlayServer_BattlegearBackhandSelection");
                mixins.add("early.battlegear.MixinInventoryPlayer_BattlegearBackhandNbt");
            }
            mixins.add("early.battlegear.MixinAbstractMBArrow_InventoryPickup");
            // ItemQuiver stores dye through Battlegear's IDyable contract;
            // keep ordinary inventory icons from falling back to white.
            mixins.add("early.battlegear.MixinItem_DyableQuiverColor");
            // Rogue Dagger uses ability-driven damage rather than vanilla
            // attack attributes. Keep normal RPG shields and accessories out
            // of Battlegear weapon slots.
            mixins.add("early.battlegear.MixinBattlegearUtils_RogueDagger");
            // This mixin must always be present when Battlegear is loaded:
            // RiftFlux's config is read after the early mixin list is built,
            // so checking disable flags here would omit the hook when a
            // config option is true on a fresh launch.
            mixins.add("early.battlegear.MixinBattlegearConfig_DisableItems");
            if (ModConfig.battlegearDisableFlagSystem) {
                mixins.add("early.battlegear.MixinBattlegearPacketHandeler_DisableFlags");
                mixins.add("early.battlegear.MixinBattlemodeHookContainerClass_DisableFlags");
            }
            // Centering must know which dedicated Battlegear slot supplied
            // the bow. Keep this separate from inventory-arrow support so the
            // normal center/longbow/render-distance settings work even when
            // RiftFlux's inventory-arrow option is disabled.
            // Capture at the player release boundary too, so custom bows with
            // their own onPlayerStoppedUsing implementation retain the source.
            mixins.add("early.MixinEntityPlayer_BowCenteringContext");
            mixins.add("early.battlegear.MixinWorld_BattlegearBowCentering");
            mixins.add("early.battlegear.MixinItemBow_CenteringContext");
            mixins.add("early.battlegear.MixinBattlegearBow_CenteringContext");
            mixins.add("early.battlegear.MixinBowHookContainerClass2_CenteringContext");
            mixins.add("early.battlegear.MixinBowHookContainerClass2_InventoryArrows");
            // This core-plugin list is built before Forge has loaded RiftFlux's
            // configuration, so the field still has its Java default here.
            // Install the hooks unconditionally and let their runtime checks
            // honor AllowInventoryArrows; otherwise a true config can never
            // recover from a mixin set built while the value was false.
            mixins.add("early.battlegear.MixinItemBow_InventoryArrows");
            mixins.add("early.battlegear.MixinItemBowIron_InventoryArrows");
            mixins.add("early.battlegear.MixinBattlegearConfig_ExplosiveArrowRecipe");
            mixins.add("early.battlegear.MixinEntityExplossiveArrow_TntPower");
        }

        if (ModConfig.enableBetaLeavesLook) {
            mixins.add("early.MixinBlock_LeafLightOpacity");
        }
        mixins.add("early.baubles.MixinContainerPlayerExpanded_RucksackShiftClick");
        mixins.add("early.baubles.MixinInventoryBaubles_UniversalSlotOnly");
        mixins.add("early.baubles.MixinSlotBauble_UniversalSlotOnly");
        if (hasClass("baubles.api.expanded.BaubleExpandedSlots")) {
            mixins.add("early.baubles.MixinBaubleExpandedSlots_DynamicCapacity");
            mixins.add("early.baubles.MixinInventoryBaubles_DynamicCapacity");
            mixins.add("early.baubles.MixinContainerPlayerExpanded_DynamicSlots");
        }
        if (ModConfig.baublesSlotsInInventoryEnabled && hasClass("baubles.common.container.ContainerPlayerExpanded")) {
            mixins.add("early.baubles.MixinContainer_BaublesSlotBridge");
            mixins.add("early.baubles.MixinContainerPlayer_BaublesSlots");
            if (hasClass("makamys.satchels.inventory.ContainerSatchels")) {
                mixins.add("early.baubles.MixinContainerSatchels_BaublesSlots");
            }
            if (cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT) {
                mixins.add("early.baubles.MixinGuiInventory_BaublesSlots");
                mixins.add("early.baubles.MixinGuiContainerCreative_BaublesSlots");
                mixins.add("early.baubles.MixinContainerCreative_BaublesSlots");
                mixins.add("early.baubles.MixinGuiContainer_BaublesSlotClickBounds");
                mixins.add("early.baubles.MixinGuiEvents_HideBaublesGuiButton");
                mixins.add("early.baubles.MixinKeyHandler_DisableBaublesGuiKey");
                if (ModConfig.battlegearSlotsInInventoryEnabled && battlegearLoaded) {
                    mixins.add("early.battlegear.MixinGuiInventory_BattlegearSlots");
                    mixins.add("early.battlegear.MixinGuiContainerCreative_BattlegearSlots");
                    mixins.add("early.battlegear.MixinContainerCreative_BattlegearSlots");
                    mixins.add("early.battlegear.MixinGuiContainer_BattlegearSlotClickBounds");
                    mixins.add("early.battlegear.MixinGuiContainer_BattlegearSlotBackground");
                    mixins.add("early.battlegear.MixinGuiPlaceableButton_HideInventoryTab");
                    mixins.add("early.battlegear.MixinEquipGearTab_HideInventoryTab");
                    mixins.add("early.battlegear.MixinBattlegearClientEvents_HideInventoryTab");
                }
            }
            if (ModConfig.battlegearSlotsInInventoryEnabled && battlegearLoaded) {
                mixins.add("early.battlegear.MixinContainer_BattlegearSlotBridge");
                mixins.add("early.battlegear.MixinContainerPlayer_BattlegearSlots");
            }
            if (battlegearLoaded) {
                mixins.add("early.battlegear.MixinContainer_BattlegearSlotSync");
                // The combined Backhand/Battlegear selector sends this itself.
                // Install the ordinary selector sync in integrated servers too.
                if (!(loadedCoreMods.contains("xonin.backhand.coremod.BackhandLoadingPlugin") || hasBackhandClass())) {
                    mixins.add("early.battlegear.MixinNetHandlerPlayServer_BattlegearSlotSync");
                }
            }
        }

        if (battlegearLoaded) {
            // The original Ender Arrow directly removes blocks when a player
            // sneaks. Replace that branch on both logical sides; keep the
            // maintained teleport path in Battlegear otherwise.
            mixins.add("early.battlegear.MixinEntityEnderArrow_SafeGroundHit");
            if (cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT) {
                // Battlegear renders QuiverModel twice: a white details pass
                // followed by a dyed IDyable base pass.  The VBO replacement
                // cannot preserve that pass split reliably, so keep the
                // native model path for correct quiver dye rendering.
                mixins.add("early.battlegear.MixinMinecraft_BattlegearClientStateCleanup");
            }
        }

        // RiftFlux owns physics for its fishing hooks on every installation.  This
        // also prevents optional hook-cancellation mixins from replacing the
        // configured-fluid surface behavior.
        if (ModConfig.enableFishingModule) {
            // Jellybean Lace is a real ItemFishingRod for compatibility, but
            // its cast is owned by RiftFlux rather than the native one-hook path.
            mixins.add("early.MixinItemFishingRod_RiftFluxCast");
            mixins.add("early.backhand.MixinEntityFishHook_RiftFluxPhysics");
        }

        if (ModConfig.enableInventoryPetsModule && ModConfig.inventoryPetsDungeonLootChance > 0) {
            mixins.add("early.MixinWeightedRandomChestContent_InventoryPets");
        }

        // vortex mixins (always enabled)
        mixins.add("early.MixinEntity_DssSprintLock");
        mixins.add("early.vortex.MixinArmorProperties");
        mixins.add("early.vortex.MixinBlockLiquid");
        if (!hasClass("mega.fluidlogged.api.FLBlockAccess")) {
            mixins.add("early.vortex.MixinBlockLiquid_FlowDecay");
        }
        mixins.add("early.vortex.MixinChestGenHooksRandomGlint");
        mixins.add("early.vortex.MixinContainer");
        mixins.add("early.vortex.MixinEnchantmentHelper");
        mixins.add("early.vortex.MixinEntityItemRucksackPickup");
        mixins.add("early.vortex.MixinEntityPlayer");
        mixins.add("early.vortex.MixinItemEnchantedBookRandomGlint");
        mixins.add("early.vortex.MixinInventoryPlayerRucksackPickup");
        mixins.add("early.MixinItem_ConfiguredPotionStackLimit");
        mixins.add("early.MixinItemStack_ConfiguredStackLimits");
        mixins.add("early.vortex.MixinItemStackCustomGlint");
        mixins.add("early.vortex.MixinItemStackRandomGlint");
        mixins.add("early.vortex.MixinItemStack_RucksackBreakDrop");
        mixins.add("early.vortex.MixinRenderItem");
        if (cpw.mods.fml.relauncher.FMLLaunchHandler.side() == cpw.mods.fml.relauncher.Side.CLIENT) {
            mixins.add("early.MixinEntityPlayerSP_DssSprintLock");
            mixins.add("early.vortex.MixinGuiContainer");
            mixins.add("early.vortex.MixinGuiInventory");
            mixins.add("early.vortex.MixinGuiScreen");
            mixins.add("early.vortex.MixinItemRenderer");
            mixins.add("early.vortex.MixinModelRendererArmoredArmsGlint");
            if (hasClass("ItemRendererOF")) {
                mixins.add("early.vortex.MixinItemRendererOF");
            }
            mixins.add("early.vortex.MixinMinecraft_ToolbeltFocus");
            mixins.add("early.vortex.MixinRendererLivingEntity");
        }

        return mixins;
    }

    private static boolean hasBackhandClass() {
        try {
            Class.forName("xonin.backhand.Backhand", false, RFEarlyMixins.class.getClassLoader());
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean hasLegendGearClass() {
        if (!ModConfig.enableLegendGearModule) {
            return false;
        }
        try {
            ClassLoader loader = RFEarlyMixins.class.getClassLoader();
            return loader.getResource("net/nmccoy/legendgear/render/GuiManaBar.class") != null;
        } catch (Throwable ignored) {
            return false;
        }
    }


    private static boolean hasClass(String className) {
        if (className == null || className.isEmpty()) {
            return false;
        }
        String resourceName = className.replace('.', '/') + ".class";
        try {
            if (Launch.classLoader != null
                    && Launch.classLoader.getResource(resourceName) != null) {
                return true;
            }
        } catch (Throwable ignored) {
            // Try the loader that loaded RiftFlux below.
        }
        try {
            ClassLoader loader = RFEarlyMixins.class.getClassLoader();
            return loader != null && loader.getResource(resourceName) != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean isBattlegearLoaded() {
        final String inventoryApi = "mods.battlegear2.api.core.IInventoryPlayerBattle";
        if (hasClass(inventoryApi)) {
            return true;
        }

        // Battlegear's core plugin is visible before the rest of its mod JAR is
        // on LaunchClassLoader's resource path. Inspect the plugin JAR directly
        // so normal Battlegear remains enabled while its Backhand fork, which
        // omits this inventory API, leaves every RiftFlux Battlegear hook out.
        try {
            ClassLoader loader = Launch.classLoader != null
                    ? Launch.classLoader
                    : RFEarlyMixins.class.getClassLoader();
            try {
                Class.forName(inventoryApi, false, loader);
                return true;
            } catch (Throwable ignored) {
                // The mod JAR may not be on the active launch path yet.
            }
            Class<?> corePlugin;
            try {
                corePlugin = Class.forName(
                        "mods.battlegear2.asm.loader.BattlegearLoadingPlugin", false, loader);
            } catch (Throwable ignored) {
                corePlugin = Class.forName(
                        "mods.battlegear2.asm.loader.BattlegearLoadingPlugin",
                        false,
                        RFEarlyMixins.class.getClassLoader());
            }
            if (corePlugin.getProtectionDomain() == null
                    || corePlugin.getProtectionDomain().getCodeSource() == null) {
                return false;
            }

            File codeSource = new File(corePlugin.getProtectionDomain().getCodeSource().getLocation().toURI());
            String apiPath = inventoryApi.replace('.', '/') + ".class";
            if (codeSource.isDirectory()) {
                return new File(codeSource, apiPath).isFile();
            }
            try (JarFile jar = new JarFile(codeSource)) {
                return jar.getEntry(apiPath) != null;
            }
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Checks optional renderer API signatures from class bytes without loading the
     * target class. Loading an optional mixin target here would prevent Mixin from
     * transforming it later in the launch sequence.
     */
    private static boolean hasLegacyEmbeddiumOcclusionCullerApi() {
        final String owner = "org.embeddedt.embeddium.impl.render.chunk.occlusion.OcclusionCuller";
        return hasMethod(owner, "getRenderSection",
                "(III)Lorg/embeddedt/embeddium/impl/render/chunk/occlusion/OcclusionNode;")
                && hasMethod(owner, "findVisible",
                "(Lorg/embeddedt/embeddium/impl/render/chunk/occlusion/OcclusionCuller$Visitor;"
                        + "Lorg/embeddedt/embeddium/impl/render/viewport/Viewport;FZIZ)V");
    }

    private static boolean hasMethod(String className, String methodName, String descriptor) {
        if (className == null || methodName == null || descriptor == null) {
            return false;
        }
        try {
            ClassLoader loader = Launch.classLoader != null
                    ? Launch.classLoader
                    : RFEarlyMixins.class.getClassLoader();
            String resourceName = className.replace('.', '/') + ".class";
            InputStream stream = loader.getResourceAsStream(resourceName);
            if (stream == null && loader != RFEarlyMixins.class.getClassLoader()) {
                ClassLoader fallback = RFEarlyMixins.class.getClassLoader();
                if (fallback != null) {
                    stream = fallback.getResourceAsStream(resourceName);
                }
            }
            if (stream == null) {
                return false;
            }
            try {
                ClassNode classNode = new ClassNode();
                new ClassReader(stream).accept(classNode,
                        ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
                for (MethodNode method : classNode.methods) {
                    if (methodName.equals(method.name) && descriptor.equals(method.desc)) {
                        return true;
                    }
                }
                return false;
            } finally {
                stream.close();
            }
        } catch (Throwable ignored) {
            // Optional renderer integration must not prevent the base client from loading.
            return false;
        }
    }

    private static boolean hasField(String className, String fieldName, String descriptor) {
        if (className == null || fieldName == null || descriptor == null) {
            return false;
        }
        try {
            ClassLoader loader = Launch.classLoader != null
                    ? Launch.classLoader
                    : RFEarlyMixins.class.getClassLoader();
            String resourceName = className.replace('.', '/') + ".class";
            InputStream stream = loader.getResourceAsStream(resourceName);
            if (stream == null && loader != RFEarlyMixins.class.getClassLoader()) {
                ClassLoader fallback = RFEarlyMixins.class.getClassLoader();
                if (fallback != null) {
                    stream = fallback.getResourceAsStream(resourceName);
                }
            }
            if (stream == null) {
                return false;
            }
            try {
                ClassNode classNode = new ClassNode();
                new ClassReader(stream).accept(classNode,
                        ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
                for (FieldNode field : classNode.fields) {
                    if (fieldName.equals(field.name) && descriptor.equals(field.desc)) {
                        return true;
                    }
                }
                return false;
            } finally {
                stream.close();
            }
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean hasOptimizationsAndTweaks() {
        return hasClass("fr.iamacat.optimizationsandtweaks.OptimizationsAndTweaks")
                || hasClass("fr.iamacat.optimizationsandtweaks.OptimizationsAndTweaksMod");
    }

    private static boolean hasCeleritasStack() {
        return hasClass(ANGELICA_CELERITAS_WORLD_RENDERER) || hasClass(BEDDIUM_CELERITAS_WORLD_RENDERER);
    }

    @SuppressWarnings("rawtypes")
    private static void removeAngelicaIncompatibleTweakerIfNeeded() {
        if (!hasOptimizationsAndTweaks()) {
            return;
        }
        try {
            Object tweakClasses = Launch.blackboard.get("TweakClasses");
            removeTweakerEntries(tweakClasses);
            Object loadedTweakers = Launch.blackboard.get("Tweaks");
            removeTweakerEntries(loadedTweakers);
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void removeTweakerEntries(Object listObj) {
        if (!(listObj instanceof List)) {
            return;
        }
        List list = (List) listObj;
        for (int i = list.size() - 1; i >= 0; i--) {
            Object entry = list.get(i);
            if (entry == null) {
                continue;
            }
            String className = entry instanceof String ? (String) entry : entry.getClass().getName();
            if (ANGELICA_INCOMPATIBLE_TWEAKER.equals(className)) {
                list.remove(i);
            }
        }
    }

    @Override
    public String[] getASMTransformerClass() {
        return new String[]{
                BasicTransformer.class.getName(),
                DualHotbarTransformer.class.getName()
        };
    }

    @Override
    public String getModContainerClass() { return null; }

    @Override
    public String getSetupClass() { return null; }

    @Override
    public void injectData(Map<String, Object> data) {
        removeAngelicaIncompatibleTweakerIfNeeded();
    }

    @Override
    public String getAccessTransformerClass() { return null; }
}
