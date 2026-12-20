package com.voidsrift.riftflux;

import net.minecraft.world.World;
import com.voidsrift.riftflux.fishing.FishingSpot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class CommonProxy {
    public void configureRpgInventoryProxies() {
        rpgInventory.RpgInventoryMod.proxy = new rpgInventory.handlers.proxy.CommonProxy();
        addonBasic.RpgBaseAddon.proxy = new addonBasic.ServerProxy();
        addonArchmage.RpgArchmageAddon.proxy = new addonArchmage.MSCommonProxy();
        addonMasters.RpgMastersAddon.proxy = new addonMasters.RBCommonProxy();
        addonDread.RpgDreadAddon.proxy = new addonDread.ServerProxy();
        rpgVanillaShields.RpgVanillaShields.proxy = new rpgVanillaShields.CommonProxy();
    }

    public net.mcft.copy.betterstorage.proxy.CommonProxy createBetterStorageProxy() {
        return new net.mcft.copy.betterstorage.proxy.CommonProxy();
    }

    public void preInitClientFeatures() { /* no-op on server */ }

    public void initClientFeatures() { /* no-op on server */ }

    public Object getTerraArtsClientGui(int id, EntityPlayer player, World world, int x, int y, int z) {
        return null;
    }

    public boolean isJumpKeyDown() {
        return false;
    }

    public void onHangingLadderContact(EntityPlayer player, net.minecraft.block.Block block, int x, int y, int z, int metadata) {
    }

    /** @param ladderMeta ladder metadata (2..5) whose shape matches the touched vine face */
    public void onHangingVineContact(EntityPlayer player, net.minecraft.block.Block block, int x, int y, int z, int ladderMeta) {
    }

    public boolean beginFishingRodCharge() {
        return false;
    }

    /** Starts a fishing charge for the exact stack that caused the interaction. */
    public boolean beginFishingRodCharge(ItemStack preferredRod) {
        return beginFishingRodCharge();
    }

    public boolean isFishingHookActive(EntityPlayer player) {
        return player != null && player.fishEntity != null && !player.fishEntity.isDead;
    }

    public boolean isFishingHookActive(EntityPlayer player, ItemStack selectedRod) {
        return isFishingHookActive(player);
    }

    public void applyFishingStateSync(
            int ownerEntityId,
            boolean active,
            long seed,
            int searchRadius,
            int activeHookCount,
            boolean attachedHook,
            String hookTexture,
            FishingSpot[] spots
    ) {
        // no-op on server
    }

    public void showFishingCatch(ItemStack[] stacks, String[] entityNames, int[] entityCounts) {
        // no-op on server
    }

    public void showFishingNotice(String translationKey) {
        // no-op on server
    }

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
        // no-op on server
    }

    public void openPaintingSelectorScreen() {
        // no-op on server
    }

    public void openMagicMirrorLocalLooksGui(EntityPlayer player, boolean offhand) {
        // no-op on server
    }

    public void applyBlessingSync(String blessing, boolean hasSource, int x, int y, int z, int dim) {
        // no-op on server
    }

    public void applyToroHealthDamage(int entityId, int damage) {
        // no-op on server
    }

    public void applyRespawnDelaySync(long remainingMs) {
        // no-op on server
    }

    public void applyFenceOverrideSync(boolean fullSync, int dimensionId, boolean enabled, int[] coordinates) {
        // no-op on server
    }

    public void applyCrossedPlantFacingSync(int dimensionId, int x, int y, int z, int facing) {
        // no-op on server
    }

    public void applyCelestialFogEventSync(int dimensionId, boolean dayFog, boolean nightFog, boolean weatherFog, boolean dayMist, boolean nightMist, int mistHeight, long eventSeed, byte sunEventOverride, byte moonEventOverride, String sunEventTextureOverride, String moonEventTextureOverride) {
        // no-op on server
    }

    public void applyStarryBlockSync(
            boolean fullChunk,
            int dimensionId,
            int chunkX,
            int chunkZ,
            boolean enabled,
            int[] coordinates,
            int[] tintCoordinates
    ) {
        // no-op on server
    }

    public void applySolidLeavesSync(boolean fullChunk, boolean solid, int dimensionId, int chunkX, int chunkZ,
            int[] coordinates) {
        // no-op on server
    }

    public void applySparkleBlockSync(boolean fullChunk, int dimensionId, int chunkX, int chunkZ,
            boolean enabled, int[] coordinates, int[] tintCoordinates, int[] seedCoordinates) {
        // no-op on server
    }

    public void spawnBubbleWandSuds(
            World world,
            double x,
            double y,
            double z,
            double velocityX,
            double velocityY,
            double velocityZ
    ) {
        // no-op on server
    }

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
        // no-op on server
    }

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
        // no-op on server
    }

    public void spawnColoredHeartEatParticles(
            World world,
            EntityPlayer player,
            ItemStack stack,
            int iterations
    ) {
        // no-op on server
    }

    public void spawnBubbleBlockParticle(
            World world,
            double x,
            double y,
            double z,
            double velocityX,
            double velocityY,
            double velocityZ
    ) {
        // no-op on server
    }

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
        // no-op on server
    }
}
