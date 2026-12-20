package com.voidsrift.riftflux.client;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.CommonProxy;
import com.voidsrift.riftflux.combat.torohealth.client.particle.DamageParticles;
import com.voidsrift.riftflux.combat.torohealth.mixins.EntityLivingBaseExt;
import com.voidsrift.riftflux.kimchi.KimchiContent;
import com.voidsrift.riftflux.chester.ChesterContent;
import com.voidsrift.riftflux.baubles.BaubleTooltipHandler;
import com.voidsrift.riftflux.baubles.BaublesAlwaysVisibleOverlay;
import com.voidsrift.riftflux.compat.hats.HatsKeybinds;
import com.voidsrift.riftflux.compat.hats.HatsPetClientEvents;
import com.voidsrift.riftflux.compat.chromaticraft.ChromatiCraftItemFabricatorTooltipHandler;
import com.voidsrift.riftflux.dualhotbar.DualHotbarClient;
import com.voidsrift.riftflux.battlegear.BattlegearShieldBarLayout;
import com.voidsrift.riftflux.battlegear.BattlegearNumberKeyHandler;
import com.voidsrift.riftflux.duckling.DucklingContent;
import com.voidsrift.riftflux.fence.FenceOverrideClientState;
import com.voidsrift.riftflux.client.chatcopy.ChatSelectionManager;
import com.voidsrift.riftflux.client.chatbubbles.ChatBubblesClient;
import com.voidsrift.riftflux.client.photomode.IsometricPhotoModeHandler;
import com.voidsrift.riftflux.client.inventory.InventoryShortcutHandler;
import com.voidsrift.riftflux.client.particle.EntityColoredHeartCrystalDiggingFX;
import com.voidsrift.riftflux.client.sky.CelestialFogEventClientState;
import com.voidsrift.riftflux.client.sky.FogDistanceGradientRenderer;
import com.voidsrift.riftflux.glowstonedust.GlowstoneDustContent;
import com.voidsrift.riftflux.inventorypets.InventoryPetsContent;
import com.voidsrift.riftflux.placeablegunpowder.PlaceableGunpowderContent;
import com.voidsrift.riftflux.client.worldtooltips.WorldTooltipClient;
import com.voidsrift.riftflux.terramine.EyeOfCthulhuMusicHandler;
import com.voidsrift.riftflux.terramine.IceRodPlacementPreviewRenderer;
import com.voidsrift.riftflux.terramine.TerrariaContent;
import terraWorld.terraArts.Network.Proxy.ClientProxy.TerraArtsClient;
import com.voidsrift.riftflux.asgardshield.AsgardShieldContent;
import com.voidsrift.riftflux.painting.GuiPaintingSelector;
import com.voidsrift.riftflux.palaria.client.NimatinJumpHud;
import com.voidsrift.riftflux.palaria.PalariaMobContent;
import com.voidsrift.riftflux.axolotl.AxolotlContent;
import com.voidsrift.riftflux.blessings.BlessingContent;
import com.voidsrift.riftflux.bubblewand.BubbleWandContent;
import com.voidsrift.riftflux.bubblewand.client.BubbleWandClientEvents;
import com.voidsrift.riftflux.bookpile.BookPileContent;
import com.voidsrift.riftflux.bubblewand.client.EntityBubblePopFX;
import com.voidsrift.riftflux.bubblewand.client.EntityBubbleSudsFX;
import com.voidsrift.riftflux.furniture.FurnitureContent;
import com.voidsrift.riftflux.offlawn.OffLawnContent;
import com.voidsrift.riftflux.offlawn.client.OffLawnClientContent;
import com.voidsrift.riftflux.pumpkinpastures.PumpkinPasturesContent;
import com.voidsrift.riftflux.specialarmor.SpecialArmorContent;
import com.voidsrift.riftflux.wam.WAMContent;
import com.voidsrift.riftflux.util.RFPlantContext;
import com.voidsrift.riftflux.tweaks.ladder.client.DoubleSidedLadderRenderer;
import com.voidsrift.riftflux.tweaks.ladder.client.RFRenderIds;
import com.voidsrift.riftflux.wheatfield.WheatfieldContent;
import com.voidsrift.riftflux.sparklestone.SparklestoneContent;
import com.voidsrift.riftflux.legendgear.client.ClientStarryBlockState;
import com.voidsrift.riftflux.legendgear.client.StarryOverlayRenderer;
import com.voidsrift.riftflux.legendgear.locallooks.client.LookCustomizationScreen;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.client.particle.EntityReddustFX;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import java.util.Random;
import tk.nukeduck.hearts.HeartColorData;
import tk.nukeduck.hearts.registry.HeartsBlocks;
import tk.nukeduck.hearts.renderer.BakedHeartCrystalTextures;

public class ClientProxy extends CommonProxy {
    private final terraWorld.terraArts.Network.Proxy.ClientProxy terraArtsGuiProxy =
            new terraWorld.terraArts.Network.Proxy.ClientProxy();
    private static boolean clientPreInitFeaturesInitialized;
    private static boolean clientFeaturesInitialized;

    @Override
    public void configureRpgInventoryProxies() {
        rpgInventory.RpgInventoryMod.proxy = new rpgInventory.handlers.proxy.ClientProxy();
        addonBasic.RpgBaseAddon.proxy = new addonBasic.ClientProxy();
        addonArchmage.RpgArchmageAddon.proxy = new addonArchmage.MSClientProxy();
        addonMasters.RpgMastersAddon.proxy = new addonMasters.RBClientProxy();
        addonDread.RpgDreadAddon.proxy = new addonDread.ClientProxy();
        rpgVanillaShields.RpgVanillaShields.proxy = new rpgVanillaShields.ClientProxy();
    }

    @Override
    public net.mcft.copy.betterstorage.proxy.CommonProxy createBetterStorageProxy() {
        return new net.mcft.copy.betterstorage.proxy.ClientProxy();
    }

    @Override
    public boolean isJumpKeyDown() {
        // Client-side: read the jump keybinding directly (no reflection).
        return Minecraft.getMinecraft().gameSettings.keyBindJump.getIsKeyPressed();
    }

    @Override
    public void onHangingLadderContact(EntityPlayer player, net.minecraft.block.Block block, int x, int y, int z, int metadata) {
        com.voidsrift.riftflux.tweaks.ladder.client.HangingLadderMovement.onContact(player, block, x, y, z, metadata);
    }

    @Override
    public void onHangingVineContact(EntityPlayer player, net.minecraft.block.Block block, int x, int y, int z, int ladderMeta) {
        com.voidsrift.riftflux.tweaks.ladder.client.HangingLadderMovement.onVineContact(player, block, x, y, z, ladderMeta);
    }

    @Override
    public boolean beginFishingRodCharge() {
        return com.voidsrift.riftflux.fishing.client.FishingClientController.beginCharge();
    }

    @Override
    public boolean beginFishingRodCharge(ItemStack preferredRod) {
        return com.voidsrift.riftflux.fishing.client.FishingClientController.beginCharge(preferredRod);
    }

    @Override
    public boolean isFishingHookActive(EntityPlayer player) {
        return com.voidsrift.riftflux.fishing.client.FishingClientController.hasActiveHooks(player);
    }

    @Override
    public boolean isFishingHookActive(EntityPlayer player, ItemStack selectedRod) {
        return com.voidsrift.riftflux.fishing.client.FishingClientController.hasActiveHooks(player, selectedRod);
    }

    @Override
    public void applyFishingStateSync(
            int ownerEntityId,
            boolean active,
            long seed,
            int searchRadius,
            int activeHookCount,
            boolean attachedHook,
            String hookTexture,
            com.voidsrift.riftflux.fishing.FishingSpot[] spots
    ) {
        com.voidsrift.riftflux.fishing.client.FishingClientController.applyServerState(
                ownerEntityId,
                active,
                seed,
                searchRadius,
                activeHookCount,
                attachedHook,
                hookTexture,
                spots
        );
    }

    @Override
    public void showFishingCatch(ItemStack[] stacks, String[] entityNames, int[] entityCounts) {
        com.voidsrift.riftflux.fishing.client.FishingClientController.showCatch(stacks, entityNames, entityCounts);
    }

    @Override
    public void showFishingNotice(String translationKey) {
        com.voidsrift.riftflux.fishing.client.FishingClientController.showNotice(translationKey);
    }

    @Override
    public void applyFishingRodProfile(
            int itemId,
            boolean supported,
            boolean requireJellybeans,
            int jellybeanCost,
            float minimumRange,
            float maximumRange,
            int chargeTicks,
            int searchRadius,
            int shadowCount,
            String lootPoolId,
            int maximumHooks,
            float multiHookChargeThreshold,
            int multiHookJellybeanCost,
            float secondaryHookRangeReductionPercent,
            String hookTexture
    ) {
        com.voidsrift.riftflux.fishing.client.FishingClientController.applyServerRodProfile(
                itemId,
                supported,
                requireJellybeans,
                jellybeanCost,
                minimumRange,
                maximumRange,
                chargeTicks,
                searchRadius,
                shadowCount,
                lootPoolId,
                maximumHooks,
                multiHookChargeThreshold,
                multiHookJellybeanCost,
                secondaryHookRangeReductionPercent,
                hookTexture
        );
    }

    @Override
    public Object getTerraArtsClientGui(int id, net.minecraft.entity.player.EntityPlayer player,
            net.minecraft.world.World world, int x, int y, int z) {
        return terraArtsGuiProxy.getClientGuiElement(id, player, world, x, y, z);
    }

    @Override
    public void openPaintingSelectorScreen() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.thePlayer == null) {
            return;
        }
        mc.displayGuiScreen(new GuiPaintingSelector());
    }

    @Override
    public void openMagicMirrorLocalLooksGui(EntityPlayer player, boolean offhand) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc != null && mc.thePlayer == player) {
            mc.displayGuiScreen(new LookCustomizationScreen(offhand));
        }
    }

    @Override
    public void applyBlessingSync(String blessing, boolean hasSource, int x, int y, int z, int dim) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.thePlayer == null) {
            return;
        }
        if (blessing != null && !blessing.isEmpty()) {
            com.voidsrift.riftflux.blessings.BlessingHelper.setBlessing(mc.thePlayer, blessing);
        } else {
            com.voidsrift.riftflux.blessings.BlessingHelper.clearBlessing(mc.thePlayer);
        }
        if (hasSource) {
            mc.thePlayer.getEntityData().setInteger(com.voidsrift.riftflux.blessings.BlessingHelper.NBT_BLESSING_PILLAR_X, x);
            mc.thePlayer.getEntityData().setInteger(com.voidsrift.riftflux.blessings.BlessingHelper.NBT_BLESSING_PILLAR_Y, y);
            mc.thePlayer.getEntityData().setInteger(com.voidsrift.riftflux.blessings.BlessingHelper.NBT_BLESSING_PILLAR_Z, z);
            mc.thePlayer.getEntityData().setInteger(com.voidsrift.riftflux.blessings.BlessingHelper.NBT_BLESSING_PILLAR_DIM, dim);
        } else {
            com.voidsrift.riftflux.blessings.BlessingHelper.clearBlessingSource(mc.thePlayer);
        }
    }

    @Override
    public void applyToroHealthDamage(int entityId, int damage) {
        if (!ModConfig.enableToroHealthModule || !ModConfig.toroHealthShowDamageParticles || damage <= 0) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null) {
            return;
        }

        Entity entity = mc.theWorld.getEntityByID(entityId);
        if (!(entity instanceof EntityLivingBase)) {
            return;
        }

        EntityLivingBase living = (EntityLivingBase) entity;
        DamageParticles.spawnDamageParticle(living, damage);

        if (living instanceof EntityLivingBaseExt) {
            ((EntityLivingBaseExt) living).riftflux$setToroHealthLastDamageParticleTick(living.ticksExisted);
        }
    }

    @Override
    public void applyRespawnDelaySync(long remainingMs) {
        ClientRespawnDelayState.applyRemainingMs(remainingMs);
    }

    @Override
    public void applyFenceOverrideSync(boolean fullSync, int dimensionId, boolean enabled, int[] coordinates) {
        FenceOverrideClientState.applySync(fullSync, dimensionId, enabled, coordinates);
    }

    @Override
    public void applyCrossedPlantFacingSync(int dimensionId, int x, int y, int z, int facing) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null || mc.theWorld.provider == null) {
            return;
        }
        if (mc.theWorld.provider.dimensionId != dimensionId) {
            return;
        }
        RFPlantContext.markCrossedPlantFacing(mc.theWorld, x, y, z, facing);
    }

    @Override
    public void applyCelestialFogEventSync(int dimensionId, boolean dayFog, boolean nightFog, boolean weatherFog, boolean dayMist, boolean nightMist, int mistHeight, long eventSeed, byte sunEventOverride, byte moonEventOverride, String sunEventTextureOverride, String moonEventTextureOverride) {
        CelestialFogEventClientState.applySync(
                dimensionId, dayFog, nightFog, weatherFog, dayMist, nightMist,
                mistHeight, eventSeed, sunEventOverride, moonEventOverride,
                sunEventTextureOverride, moonEventTextureOverride
        );
    }

    @Override
    public void applyStarryBlockSync(
            boolean fullChunk,
            int dimensionId,
            int chunkX,
            int chunkZ,
            boolean enabled,
            int[] coordinates,
            int[] tintCoordinates
    ) {
        ClientStarryBlockState.applySync(
                fullChunk, dimensionId, chunkX, chunkZ, enabled, coordinates, tintCoordinates
        );
    }

    @Override
    public void applySolidLeavesSync(final boolean fullChunk, final boolean solid, final int dimensionId,
            final int chunkX, final int chunkZ, final int[] coordinates) {
        final Minecraft minecraft = Minecraft.getMinecraft();
        minecraft.func_152344_a(new Runnable() {
            @Override public void run() {
                // Drop packets for a dimension the client has already left.
                if (minecraft.theWorld != null && minecraft.theWorld.provider.dimensionId == dimensionId) {
                    com.voidsrift.riftflux.leaves.SolidLeaves.applySync(fullChunk, solid, chunkX, chunkZ, coordinates);
                }
            }
        });
    }

    @Override
    public void applySparkleBlockSync(boolean fullChunk, int dimensionId, int chunkX, int chunkZ,
            boolean enabled, int[] coordinates, int[] tintCoordinates, int[] seedCoordinates) {
        com.voidsrift.riftflux.legendgear.client.ClientStarryBlockState.applySparkleSync(
                fullChunk, dimensionId, chunkX, chunkZ, enabled, coordinates, tintCoordinates, seedCoordinates
        );
    }

    @Override
    public void spawnBubbleWandSuds(
            World world,
            double x,
            double y,
            double z,
            double velocityX,
            double velocityY,
            double velocityZ
    ) {
        Minecraft.getMinecraft().effectRenderer.addEffect(
                new EntityBubbleSudsFX(world, x, y, z, velocityX, velocityY, velocityZ)
        );
    }

    @Override
    public void spawnColoredHeartItemParticle(
            World world,
            double x,
            double y,
            double z,
            double velocityX,
            double velocityY,
            double velocityZ,
            Item item,
            int metadata,
            int color
    ) {
        float brightness = world.rand.nextFloat() * 0.7F + 0.3F;
        float red = (color >> 16 & 255) / 255.0F * brightness;
        float green = (color >> 8 & 255) / 255.0F * brightness;
        float blue = (color & 255) / 255.0F * brightness;
        EntityReddustFX particle = new EntityReddustFX(
                world,
                x,
                y,
                z,
                1.0F,
                red,
                green,
                blue
        );
        particle.motionX = velocityX;
        particle.motionY = velocityY;
        particle.motionZ = velocityZ;
        Minecraft.getMinecraft().effectRenderer.addEffect(particle);
    }

    @Override
    public void spawnColoredHeartBlockParticle(
            World world,
            double x,
            double y,
            double z,
            double velocityX,
            double velocityY,
            double velocityZ,
            ItemStack stack
    ) {
        EntityColoredHeartCrystalDiggingFX particle = new EntityColoredHeartCrystalDiggingFX(
                world,
                x,
                y,
                z,
                velocityX,
                velocityY,
                velocityZ,
                HeartsBlocks.crystal,
                0,
                stack
        );
        Minecraft.getMinecraft().effectRenderer.addEffect(particle);
    }

    @Override
    public void spawnColoredHeartBlockHitParticle(
            World world,
            double x,
            double y,
            double z,
            double velocityX,
            double velocityY,
            double velocityZ,
            int blockX,
            int blockY,
            int blockZ,
            ItemStack stack
    ) {
        EntityColoredHeartCrystalDiggingFX particle = new EntityColoredHeartCrystalDiggingFX(
                world,
                x,
                y,
                z,
                velocityX,
                velocityY,
                velocityZ,
                HeartsBlocks.crystal,
                0,
                stack
        );
        Minecraft.getMinecraft().effectRenderer.addEffect(
                particle.applyColourMultiplier(blockX, blockY, blockZ)
                        .multiplyVelocity(0.2F)
                        .multipleParticleScaleBy(0.6F)
        );
    }

    @Override
    public void spawnColoredHeartEatParticles(
            World world,
            EntityPlayer player,
            ItemStack stack,
            int iterations
    ) {
        if (world == null || player == null || stack == null || !world.isRemote) {
            return;
        }
        Random random = player.getRNG();
        int color = HeartColorData.getParticleColor(HeartColorData.getColor(stack));
        for (int i = 0; i < Math.max(0, iterations); ++i) {
            Vec3 velocity = Vec3.createVectorHelper(
                    ((double)random.nextFloat() - 0.5D) * 0.1D,
                    random.nextDouble() * 0.1D + 0.1D,
                    0.0D
            );
            velocity.rotateAroundX(-player.rotationPitch * (float)Math.PI / 180.0F);
            velocity.rotateAroundY(-player.rotationYaw * (float)Math.PI / 180.0F);
            Vec3 origin = Vec3.createVectorHelper(
                    ((double)random.nextFloat() - 0.5D) * 0.3D,
                    (double)(-random.nextFloat()) * 0.6D - 0.3D,
                    0.6D
            );
            origin.rotateAroundX(-player.rotationPitch * (float)Math.PI / 180.0F);
            origin.rotateAroundY(-player.rotationYaw * (float)Math.PI / 180.0F);
            origin = origin.addVector(player.posX, player.posY + player.getEyeHeight(), player.posZ);
            this.spawnColoredHeartItemParticle(
                    world,
                    origin.xCoord,
                    origin.yCoord,
                    origin.zCoord,
                    velocity.xCoord,
                    velocity.yCoord + 0.05D,
                    velocity.zCoord,
                    stack.getItem(),
                    stack.getItemDamage(),
                    color
            );
        }
    }

    @Override
    public void spawnBubbleBlockParticle(
            World world,
            double x,
            double y,
            double z,
            double velocityX,
            double velocityY,
            double velocityZ
    ) {
        Minecraft.getMinecraft().effectRenderer.addEffect(
                new EntityBubblePopFX(world, x, y, z, velocityX, velocityY, velocityZ)
        );
    }

    @Override
    public void preInitClientFeatures() {
        if (clientPreInitFeaturesInitialized) {
            return;
        }
        clientPreInitFeaturesInitialized = true;
        if (ModConfig.enableBubbleWand) {
            com.voidsrift.riftflux.bubblewand.client.BubbleParticleIcons.bootstrap();
        }
        if (ModConfig.enableHeartCrystalModule) {
            BakedHeartCrystalTextures.bootstrap();
        }
        com.voidsrift.riftflux.geostrata.client.GeoStrataDecoGenTextureEvents.bootstrap();
    }

    @Override
    public void initClientFeatures() {
        if (clientFeaturesInitialized) {
            return;
        }
        clientFeaturesInitialized = true;
        com.voidsrift.riftflux.carvablepumpkins.client.PumpkinClient.init();

        // Register NEI handler tab icon
        com.voidsrift.riftflux.nei.GTNHNeiHandlerInfo.register();

        // Hanging ladders: double-sided renderer (used by Hanging Ladder block)
        if (ModConfig.enableHangingLadders && ModConfig.doubleSidedLadders && RFRenderIds.doubleSidedLadderRenderId < 0) {
            RFRenderIds.doubleSidedLadderRenderId = RenderingRegistry.getNextAvailableRenderId();
            RenderingRegistry.registerBlockHandler(new DoubleSidedLadderRenderer());
        }

        // HUD (item pickup notifications)
        if (ModConfig.enablePickupNotifier) {
            PickupNotifierHud.bootstrap();
        }
        if (ModConfig.enableIsometricPhotoMode) {
            IsometricPhotoModeHandler.bootstrap();
        }
        if (ModConfig.enableFreelook) {
            com.voidsrift.riftflux.client.freelook.FreelookHandler.bootstrap();
        }
        InventoryShortcutHandler.bootstrap();
        if (com.voidsrift.riftflux.compat.BattlegearCompat.isAvailable()) {
            BattlegearNumberKeyHandler.bootstrap();
            BattlegearShieldBarLayout.bootstrap();
        }
        if (ModConfig.enableChatSelectionCopy) {
            ChatSelectionManager.bootstrap();
        }
        if (ModConfig.enableChatBubblesModule) {
            ChatBubblesClient.bootstrap();
        }
        if (ModConfig.enableWorldTooltips) {
            WorldTooltipClient.bootstrap();
        }
        CelestialFogEventClientState.bootstrap();
        com.voidsrift.riftflux.mist.MistRenderer mistRenderer = new com.voidsrift.riftflux.mist.MistRenderer();
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(mistRenderer);
        ((net.minecraft.client.resources.IReloadableResourceManager) net.minecraft.client.Minecraft.getMinecraft().getResourceManager()).registerReloadListener(mistRenderer);
        ((net.minecraft.client.resources.IReloadableResourceManager) net.minecraft.client.Minecraft.getMinecraft().getResourceManager()).registerReloadListener(new RenderClassificationResources());
        PostProcessRenderer.bootstrap();
        BombCarryClientHandler.bootstrap();
        PlayerTicksClient.bootstrap();
        StarbeamRailHud.bootstrap();
        TorchBillboardRenderer.bootstrap();
        MobSpawnerCapLabelRenderer.bootstrap();
        // Stars (tag new items so the GUI mixin can draw)
        if (ModConfig.enableItemPickupStar) {
            PickupStarClientTracker.bootstrap();
            if (ModConfig.itemPickupStarShowHotbarHud) {
                PickupStarHotbarHud.bootstrap();
            }
        }
        com.voidsrift.riftflux.placeditem.PlacedItemContent.initClient();
        PlaceableGunpowderContent.initClient();
        GlowstoneDustContent.initClient();
        DualHotbarClient.init();
        com.voidsrift.riftflux.client.hud.DrowningVisionOverlay.bootstrap();
        com.voidsrift.riftflux.vortex.vortexContent.initClient();
        com.voidsrift.riftflux.avatar.AvatarTLBContent.initClient();
        TerrariaContent.initClient();
        TerraArtsClient.init();
        com.voidsrift.riftflux.earthworks.EarthworksContent.initClient();
        com.voidsrift.riftflux.ferrets.FerretsContent.initClient();
        com.voidsrift.riftflux.amethyst.AmethystContent.initClient();
        com.voidsrift.riftflux.deepresonance.DeepResonanceContent.initClient();
        com.voidsrift.riftflux.foxes.FoxesContent.initClient();
        com.voidsrift.riftflux.notenoughpets.NotEnoughPetsContent.initClient();
        com.voidsrift.riftflux.bundles.BundlesContent.initClient();
        com.voidsrift.riftflux.morecreeps.MoreCreepsContent.initClient();
        com.voidsrift.riftflux.aquaticabyss.AquaticAbyssContent.initClient();
        if (com.voidsrift.riftflux.occultwhispers.OccultWhispersConfig.enabled()) {
            com.voidsrift.riftflux.occultwhispers.client.RenderOccultFrog.register();
            com.voidsrift.riftflux.occultwhispers.client.RenderOccultWildlife.register();
            com.voidsrift.riftflux.occultwhispers.OccultWhispersContent.registerClient();
        }
        SpecialArmorContent.initClient();
        InventoryPetsContent.initClient();
        AsgardShieldContent.initClient();
        BlessingContent.initClient();
        BubbleWandContent.initClient();
        BookPileContent.initClient();
        FurnitureContent.initClient();
        KimchiContent.initClient();
        ChesterContent.initClient();
        AxolotlContent.initClient();
        DucklingContent.initClient();
        WheatfieldContent.initClient();
        WAMContent.initClient();
        OffLawnContent.initClient();
        OffLawnClientContent.initClient();
        PumpkinPasturesContent.initClient();
        com.voidsrift.riftflux.minecart.MinecartContent.initClient();
        com.voidsrift.riftflux.drawncarts.client.DrawnCartsClient.init();
        if (com.voidsrift.riftflux.minecart.MinecartConfig.rails3D() || com.voidsrift.riftflux.ModConfig.render3DLadders
                || com.voidsrift.riftflux.ModConfig.render3DVines
                || com.voidsrift.riftflux.minecart.MinecartConfig.railRoller()) {
            com.voidsrift.riftflux.client.voxel.VoxelShapes.register();
        }
        PalariaMobContent.initClient();
        if (PalariaMobContent.isEnabled()) {
            NimatinJumpHud.bootstrap();
        }
        if (com.voidsrift.riftflux.util.ModPresence.isLoaded("Hats")) {
            HatsKeybinds.ensureRegistered();
            HatsPetClientEvents.bootstrap();
        }
        if (ModConfig.enableFenceTextureModule) {
            MinecraftForge.EVENT_BUS.register(new FenceOverrideClientEvents());
        }
        if (ModConfig.enablePostProcessMasks && ModConfig.celestialFogDistanceGradient) {
            MinecraftForge.EVENT_BUS.register(new FogDistanceGradientRenderer());
        }
        if (ModConfig.enableLocalLooksModule) {
            MinecraftForge.EVENT_BUS.register(
                    new com.voidsrift.riftflux.legendgear.locallooks.client.LocalLooksSkinClient.LifecycleEvents());
        }
        MinecraftForge.EVENT_BUS.register(new LegendGearManaTooltipHandler());
        MinecraftForge.EVENT_BUS.register(new BaubleTooltipHandler());
        BaublesAlwaysVisibleOverlay.bootstrap();
        if (ModConfig.disableChromatiCraftItemFabricator && com.voidsrift.riftflux.util.ModPresence.isLoaded("ChromatiCraft")) {
            MinecraftForge.EVENT_BUS.register(new ChromatiCraftItemFabricatorTooltipHandler());
        }
        // Both run per living entity per frame; register only with the knockdown system (zero cost when off).
        if (ModConfig.enablePetKnockdownSystem) {
            PetKnockdownTimeoutRenderer.bootstrap();
            PetKnockdownDizzyStarRenderer.bootstrap();
        }
        PetTeleportEffectRenderer.bootstrap();
        MinecraftForge.EVENT_BUS.register(new UniversalDurabilityTooltipHandler());
        MinecraftForge.EVENT_BUS.register(new IceRodPlacementPreviewRenderer());
        if (ModConfig.enableBubbleWand) {
            MinecraftForge.EVENT_BUS.register(new BubbleWandClientEvents());
        }
        com.voidsrift.riftflux.geostrata.client.GeoStrataDecoGenTextureEvents.bootstrap();
        SparklestoneContent.initClient();
        StarryOverlayRenderer.bootstrap();
        FMLCommonHandler.instance().bus().register(new EyeOfCthulhuMusicHandler());
        if (ModConfig.enableClientPacketDrain) FMLCommonHandler.instance().bus().register(new ClientPacketDrainEvents());
        com.voidsrift.riftflux.fishing.FishingContent.initClient();
        if (ModConfig.explosionScreenShake) {
            cpw.mods.fml.common.FMLCommonHandler.instance().bus()
                    .register(new com.voidsrift.riftflux.client.ExplosionScreenShake());
        }

    }
}
