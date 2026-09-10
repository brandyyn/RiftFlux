package com.voidsrift.riftflux.fishing;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.net.MsgFishingCatch;
import com.voidsrift.riftflux.net.MsgFishingState;
import com.voidsrift.riftflux.net.RFNetwork;
import cpw.mods.fml.common.FMLLog;
import java.util.ArrayList;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.FishingHooks;
import net.minecraft.world.World;

/** Server authority for vanilla-hook fishing, shadow placement, and rewards. */
public final class FishingServerController {
    private static final long NO_WATER_RETRY_TICKS = 20L;
    private static final long SHARED_STATE_SYNC_INTERVAL_TICKS = 10L;
    private static final float CAST_SPEED_PER_BLOCK = 0.08F;
    private static final Map<EntityPlayer, Session> SESSIONS = new WeakHashMap<EntityPlayer, Session>();

    private FishingServerController() {
    }

    public static void tick(EntityPlayer player) {
        if (!ModConfig.enableFishingModule || player == null || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }

        ItemStack held = player.getHeldItem();
        if (held == null || held.getItem() != Items.fishing_rod) {
            deactivate(player);
            return;
        }

        Session session = ensureSession(player);
        if (session == null) {
            return;
        }

        long worldTime = player.worldObj.getTotalWorldTime();
        boolean spotStateChanged = updateSpots(player, session, worldTime);
        if (spotStateChanged || worldTime >= session.nextSharedSyncAt) {
            if (session.spots.length == 0) {
                sendInactive(player, session);
            } else {
                syncState(player, session);
            }
        }
        EntityFishHook hook = player.fishEntity;
        if (hook == null || hook.isDead || hook.worldObj != player.worldObj) {
            session.hook = null;
            session.alignmentTicks = 0;
            session.catchAwarded = false;
            return;
        }
        if (session.hook != hook) {
            session.hook = hook;
            session.alignmentTicks = 0;
            session.catchAwarded = false;
        }

        // The custom shadow loop replaces vanilla random fish while shadows are active.
        hook.field_146044_a = 0;
        if (session.catchAwarded) {
            return;
        }

        World world = player.worldObj;
        worldTime = world.getTotalWorldTime();
        SpotTarget nearest = findNearestSpot(
                player,
                world,
                worldTime,
                hook.posX,
                hook.posY,
                hook.posZ
        );
        boolean targetFound = isHookOverFishableWater(world, hook)
                && nearest != null
                && nearest.spot.distanceSq(world, worldTime, hook.posX, hook.posY, hook.posZ)
                <= ModConfig.fishingShadowHitRadius * ModConfig.fishingShadowHitRadius;
        if (targetFound) {
            session.alignmentTicks++;
        } else {
            session.alignmentTicks = 0;
        }

        if (session.alignmentTicks >= requiredAlignmentTicks()) {
            catchFish(player, session, nearest);
        }
    }

    public static void cast(EntityPlayer player, float requestedCharge) {
        if (!ModConfig.enableFishingModule || player == null || player.worldObj == null
                || player.worldObj.isRemote) {
            return;
        }

        ItemStack held = player.getHeldItem();
        if (held == null || held.getItem() != Items.fishing_rod
                || (player.fishEntity != null && !player.fishEntity.isDead)) {
            return;
        }

        float charge = requestedCharge;
        if (Float.isNaN(charge) || Float.isInfinite(charge)) {
            charge = 0.0F;
        } else if (charge < 0.0F) {
            charge = 0.0F;
        } else if (charge > 1.0F) {
            charge = 1.0F;
        }

        float minimumRange = Math.max(1.0F, ModConfig.fishingCastMinimumRange);
        float maximumRange = Math.max(minimumRange, ModConfig.fishingCastMaximumRange);
        float range = minimumRange + (maximumRange - minimumRange) * charge;
        float yaw = player.rotationYaw * 0.017453292F;
        float pitch = player.rotationPitch * 0.017453292F;
        double directionX = -MathHelper.sin(yaw) * MathHelper.cos(pitch);
        double directionY = -MathHelper.sin(pitch);
        double directionZ = MathHelper.cos(yaw) * MathHelper.cos(pitch);

        EntityFishHook hook = new EntityFishHook(player.worldObj, player);
        hook.func_146035_c(
                directionX,
                directionY,
                directionZ,
                range * CAST_SPEED_PER_BLOCK,
                1.0F
        );
        if (player.worldObj.spawnEntityInWorld(hook)) {
            player.worldObj.playSoundAtEntity(
                    player,
                    "random.bow",
                    0.5F,
                    0.8F + player.getRNG().nextFloat() * 0.4F
            );
            held.damageItem(1, player);
            player.swingItem();
        } else {
            hook.setDead();
        }
    }

    public static void clear(EntityPlayer player) {
        if (player != null) {
            Session session = SESSIONS.remove(player);
            if (session != null) {
                sendInactive(player);
            }
        }
    }

    /** Hides shadows while the rod is unequipped without destroying the fishing session. */
    private static void deactivate(EntityPlayer player) {
        if (player == null) {
            return;
        }
        Session session = SESSIONS.get(player);
        if (session != null && session.clientActive) {
            session.clientActive = false;
            sendInactive(player, session);
        } else if (session != null && player.worldObj != null
                && player.worldObj.getTotalWorldTime() >= session.nextSharedSyncAt) {
            sendInactive(player, session);
        }
    }

    public static void retract(EntityPlayer player) {
        if (!ModConfig.enableFishingModule || !ModConfig.fishingRetractOnGuiOpen
                || player == null || player.worldObj == null
                || player.worldObj.isRemote) {
            return;
        }

        Session session = SESSIONS.get(player);
        if (session != null) {
            session.alignmentTicks = 0;
            session.catchAwarded = false;
            retractHook(player, session);
        } else if (player.fishEntity != null && !player.fishEntity.isDead) {
            // The cast packet can arrive before the next player tick creates a session.
            // Still honor the GUI retract for that live vanilla hook.
            player.fishEntity.setDead();
            player.swingItem();
        }
    }

    public static void clearAll() {
        SESSIONS.clear();
    }

    private static Session ensureSession(EntityPlayer player) {
        World world = player.worldObj;
        long worldTime = world.getTotalWorldTime();
        int centerX = MathHelper.floor_double(player.posX);
        int centerZ = MathHelper.floor_double(player.posZ);
        Session current = SESSIONS.get(player);
        if (current != null) {
            boolean reactivated = !current.clientActive;
            current.clientActive = true;
            if (!needsRefresh(current, player.dimension, centerX, centerZ, worldTime, world)) {
                if (reactivated) {
                    syncState(player, current);
                }
                return current;
            }

            if (current.dimensionId == player.dimension && current.spots.length > 0) {
                boolean changed = refreshSession(player, current, centerX, centerZ) || reactivated;
                if (changed) {
                    syncState(player, current);
                }
                return current;
            }
        }

        Session refreshed = buildSession(player, centerX, centerZ, worldTime);
        SESSIONS.put(player, refreshed);
        if (refreshed.spots.length == 0) {
            sendInactive(player, refreshed);
        } else {
            syncState(player, refreshed);
        }
        return refreshed;
    }

    private static boolean needsRefresh(
            Session session,
            int dimensionId,
            int centerX,
            int centerZ,
            long worldTime,
            World world
    ) {
        if (session.dimensionId != dimensionId) {
            return true;
        }
        int eventMask = FishingEventRules.getActiveEventMask(world);
        int shadowCount = FishingEventRules.getShadowCount(eventMask, ModConfig.fishingSpotCount);
        if (session.eventMask != eventMask || session.shadowCount != shadowCount) {
            return true;
        }
        if (session.spots.length == 0) {
            return worldTime >= session.retryAt;
        }
        if (session.spots.length < shadowCount) {
            return worldTime >= session.retryAt;
        }
        if (session.searchRadius != effectiveSearchRadius()) {
            return true;
        }
        int refreshDistance = Math.max(1, session.searchRadius / 2);
        return square(centerX - session.centerX) + square(centerZ - session.centerZ)
                >= square(refreshDistance);
    }

    private static boolean refreshSession(EntityPlayer player, Session session, int centerX, int centerZ) {
        return refreshSession(player, session, centerX, centerZ, null);
    }

    private static boolean refreshSession(
            EntityPlayer player,
            Session session,
            int centerX,
            int centerZ,
            FishingSpot excludedSpot
    ) {
        World world = player.worldObj;
        int eventMask = FishingEventRules.getActiveEventMask(world);
        int shadowCount = FishingEventRules.getShadowCount(eventMask, ModConfig.fishingSpotCount);
        int searchRadius = effectiveSearchRadius();
        boolean changed = session.eventMask != eventMask
                || session.shadowCount != shadowCount
                || session.searchRadius != searchRadius;

        session.centerX = centerX;
        session.centerZ = centerZ;
        session.eventMask = eventMask;
        session.shadowCount = shadowCount;
        session.searchRadius = searchRadius;

        changed |= removeSpotsOutsideRadius(player, session, world.getTotalWorldTime());

        if (session.spots.length >= shadowCount) {
            session.retryAt = Long.MAX_VALUE;
            return changed;
        }

        ArrayList<int[]> candidates = findWaterBlocks(player, centerX, centerZ, searchRadius);
        if (candidates.isEmpty()) {
            session.retryAt = world.getTotalWorldTime() + NO_WATER_RETRY_TICKS;
            return changed;
        }

        ArrayList<int[]> available = new ArrayList<int[]>(candidates.size());
        for (int[] candidate : candidates) {
            if (!containsWaterBlock(
                    session.spots,
                    world,
                    world.getTotalWorldTime(),
                    candidate[0],
                    candidate[1],
                    candidate[2]
            )
                    && !isAnchor(excludedSpot, candidate[0], candidate[1], candidate[2])) {
                available.add(candidate);
            }
        }

        int addCount = Math.min(shadowCount - session.spots.length, available.size());
        if (addCount <= 0) {
            session.retryAt = world.getTotalWorldTime() + NO_WATER_RETRY_TICKS;
            return changed;
        }

        Random random = player.getRNG();
        FishingSpot[] expanded = new FishingSpot[session.spots.length + addCount];
        System.arraycopy(session.spots, 0, expanded, 0, session.spots.length);
        int remaining = available.size();
        for (int index = 0; index < addCount; index++) {
            int selected = random.nextInt(remaining);
            int[] position = available.get(selected);
            available.set(selected, available.get(--remaining));
            expanded[session.spots.length + index] = createSpot(
                    session,
                    player,
                    position,
                    random,
                    candidates,
                    world.getTotalWorldTime()
            );
        }
        session.spots = expanded;
        session.retryAt = session.spots.length < shadowCount
                ? world.getTotalWorldTime() + NO_WATER_RETRY_TICKS
                : Long.MAX_VALUE;
        return true;
    }

    private static Session buildSession(EntityPlayer player, int centerX, int centerZ, long worldTime) {
        FishingWaterRules.configure(ModConfig.fishingWaterBlocks);
        FishingCatalog.configure(ModConfig.fishingFish, ModConfig.fishingRarityWeights);
        FishingLootPools.configure(ModConfig.fishingLootPools);
        FishingEventRules.configure(ModConfig.fishingEventRules);

        int searchRadius = effectiveSearchRadius();
        int eventMask = FishingEventRules.getActiveEventMask(player.worldObj);
        int shadowCount = FishingEventRules.getShadowCount(eventMask, ModConfig.fishingSpotCount);
        ArrayList<int[]> candidates = findWaterBlocks(player, centerX, centerZ, searchRadius);
        Random random = player.getRNG();
        int spotCount = Math.min(shadowCount, candidates.size());
        Session session = new Session(
                player.dimension,
                centerX,
                centerZ,
                random.nextLong(),
                new FishingSpot[0],
                spotCount < shadowCount
                        ? worldTime + NO_WATER_RETRY_TICKS
                        : Long.MAX_VALUE,
                searchRadius,
                eventMask,
                shadowCount
        );
        if (spotCount <= 0) {
            return session;
        }

        FishingSpot[] spots = new FishingSpot[spotCount];
        int remaining = candidates.size();
        for (int index = 0; index < spotCount; index++) {
            int selected = random.nextInt(remaining);
            int[] position = candidates.get(selected);
            candidates.set(selected, candidates.get(--remaining));
            spots[index] = createSpot(session, player, position, random, candidates, worldTime);
        }
        session.spots = spots;
        return session;
    }

    private static FishingSpot createSpot(
            Session session,
            EntityPlayer player,
            int[] position,
            Random random,
            ArrayList<int[]> candidates,
            long worldTime
    ) {
        double startX = position[0] + 0.5D;
        double startZ = position[2] + 0.5D;
        boolean moving = true;
        int[] target = chooseWaterTarget(player, session, startX, startZ, random, candidates);
        if (target == null) {
            target = position;
        }
        return createRoute(
                session.nextSpotId(),
                position,
                startX,
                startZ,
                target,
                random,
                worldTime,
                moving
        );
    }

    private static FishingSpot moveSpot(
            Session session,
            EntityPlayer player,
            FishingSpot spot,
            long worldTime,
            Random random
    ) {
        World world = player.worldObj;
        double startX = spot.getX(worldTime);
        double startZ = spot.getZ(worldTime);
        int[] current = new int[]{
                spot.getWaterBlockX(worldTime),
                spot.getWaterBlockY(world, worldTime),
                spot.getWaterBlockZ(worldTime)
        };
        int[] target = chooseWaterTarget(player, session, startX, startZ, random, null);
        if (target == null) {
            target = current;
        }
        return createRoute(
                spot.id,
                current,
                startX,
                startZ,
                target,
                random,
                worldTime,
                true
        );
    }

    private static FishingSpot createRoute(
            int id,
            int[] startBlock,
            double startX,
            double startZ,
            int[] targetBlock,
            Random random,
            long worldTime,
            boolean moving
    ) {
        double targetX = targetBlock[0] + 0.5D;
        double targetZ = targetBlock[2] + 0.5D;
        double distance = Math.sqrt(square(startX - targetX) + square(startZ - targetZ));
        float speed = moving
                ? Math.max(0.0F, ModConfig.fishingSpotMovementSpeed)
                        * (0.65F + random.nextFloat() * 0.7F)
                : 0.0F;
        long movementTicks = moving && speed > 0.0F
                ? Math.max(20L, (long) Math.ceil(distance / speed))
                : 0L;
        long movementEnd = worldTime + movementTicks;
        long minimumPause = Math.max(0L, ModConfig.fishingSpotPauseMinimumTicks);
        long maximumPause = Math.max(minimumPause, ModConfig.fishingSpotPauseMaximumTicks);
        long pauseTicks = maximumPause > minimumPause
                ? minimumPause + random.nextInt((int) Math.min(Integer.MAX_VALUE, maximumPause - minimumPause + 1L))
                : minimumPause;
        long pauseUntil = movementEnd + (moving ? pauseTicks : 0L);
        return new FishingSpot(
                id,
                startBlock[0],
                startBlock[1],
                startBlock[2],
                targetBlock[0],
                targetBlock[1],
                targetBlock[2],
                startX,
                startZ,
                targetX,
                targetZ,
                speed,
                worldTime,
                movementEnd,
                pauseUntil,
                moving && movementTicks > 0L
        );
    }

    /** Advances server routes and retires spots that are no longer inside their owner's radius. */
    private static boolean updateSpots(EntityPlayer player, Session session, long worldTime) {
        boolean changed = false;
        FishingSpot[] current = session.spots;
        FishingSpot[] updated = new FishingSpot[current.length];
        int kept = 0;
        Random random = player.getRNG();
        for (FishingSpot spot : current) {
            if (isOutsideRadius(player, spot, worldTime, session.searchRadius)) {
                changed = true;
                continue;
            }
            if (spot.moving && spot.hasReachedTarget(worldTime)
                    && worldTime >= spot.pauseUntilTick) {
                spot = moveSpot(session, player, spot, worldTime, random);
                changed = true;
            }
            updated[kept++] = spot;
        }
        if (changed) {
            FishingSpot[] compact = new FishingSpot[kept];
            System.arraycopy(updated, 0, compact, 0, kept);
            session.spots = compact;
            session.retryAt = worldTime;
        }

        if (session.spots.length < session.shadowCount && worldTime >= session.retryAt) {
            changed |= refreshSession(
                    player,
                    session,
                    MathHelper.floor_double(player.posX),
                    MathHelper.floor_double(player.posZ)
            );
        }
        return changed;
    }

    private static boolean removeSpotsOutsideRadius(
            EntityPlayer player,
            Session session,
            long worldTime
    ) {
        FishingSpot[] current = session.spots;
        int radius = Math.max(1, session.searchRadius);
        int kept = 0;
        for (FishingSpot spot : current) {
            if (!isOutsideRadius(player, spot, worldTime, radius)) {
                kept++;
            }
        }
        if (kept == current.length) {
            return false;
        }

        FishingSpot[] remaining = new FishingSpot[kept];
        int outputIndex = 0;
        for (FishingSpot spot : current) {
            if (!isOutsideRadius(player, spot, worldTime, radius)) {
                remaining[outputIndex++] = spot;
            }
        }
        session.spots = remaining;
        session.retryAt = worldTime;
        return true;
    }

    private static boolean isOutsideRadius(
            EntityPlayer player,
            FishingSpot spot,
            long worldTime,
            int radius
    ) {
        double dx = spot.getX(worldTime) - player.posX;
        double dz = spot.getZ(worldTime) - player.posZ;
        return dx * dx + dz * dz > (double) radius * radius;
    }

    private static int[] chooseWaterTarget(
            EntityPlayer player,
            Session session,
            double startX,
            double startZ,
            Random random,
            ArrayList<int[]> candidates
    ) {
        int radius = Math.max(1, session.searchRadius);
        int centerX = MathHelper.floor_double(player.posX);
        int centerZ = MathHelper.floor_double(player.posZ);
        if (candidates != null && candidates.size() > 1) {
            for (int attempt = 0; attempt < 8; attempt++) {
                int[] candidate = candidates.get(random.nextInt(candidates.size()));
                if (square(candidate[0] + 0.5D - startX)
                        + square(candidate[2] + 0.5D - startZ) > 0.25D) {
                    return candidate;
                }
            }
        }
        for (int attempt = 0; attempt < 48; attempt++) {
            int x = centerX + randomOffset(random, radius);
            int z = centerZ + randomOffset(random, radius);
            if (square(x - centerX) + square(z - centerZ) > square(radius)) {
                continue;
            }
            int[] surface = findRandomWaterSurface(player.worldObj, player, x, z, random);
            if (surface != null) {
                return surface;
            }
        }
        ArrayList<int[]> fallback = findWaterBlocks(player, centerX, centerZ, radius);
        if (fallback.isEmpty()) {
            return null;
        }
        return fallback.get(random.nextInt(fallback.size()));
    }

    private static int[] findRandomWaterSurface(
            World world,
            EntityPlayer player,
            int x,
            int z,
            Random random
    ) {
        int centerY = MathHelper.floor_double(player.posY);
        int verticalRadius = Math.max(1, ModConfig.fishingSearchVerticalRadius);
        for (int attempt = 0; attempt < verticalRadius * 2 + 1; attempt++) {
            int y = centerY - verticalRadius + random.nextInt(verticalRadius * 2 + 1);
            if (FishingWaterRules.isFishable(world, x, y, z)
                    && (y >= 255 || !FishingWaterRules.isFishable(world, x, y + 1, z))) {
                return new int[]{x, y, z};
            }
        }
        return null;
    }

    private static int randomOffset(Random random, int radius) {
        if (radius >= 1073741823) {
            return random.nextInt(Integer.MAX_VALUE) - 1073741823;
        }
        return random.nextInt(radius * 2 + 1) - radius;
    }

    private static boolean containsWaterBlock(
            FishingSpot[] spots,
            World world,
            long worldTime,
            int blockX,
            int blockY,
            int blockZ
    ) {
        for (FishingSpot spot : spots) {
            if ((spot.blockX == blockX && spot.blockY == blockY && spot.blockZ == blockZ)
                    || (spot.targetBlockX == blockX
                    && spot.targetBlockY == blockY
                    && spot.targetBlockZ == blockZ)
                    || (spot.getWaterBlockX(worldTime) == blockX
                    && spot.getWaterBlockY(world, worldTime) == blockY
                    && spot.getWaterBlockZ(worldTime) == blockZ)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isAnchor(FishingSpot spot, int blockX, int blockY, int blockZ) {
        return spot != null
                && ((spot.blockX == blockX && spot.blockY == blockY && spot.blockZ == blockZ)
                || (spot.targetBlockX == blockX
                && spot.targetBlockY == blockY
                && spot.targetBlockZ == blockZ));
    }

    private static ArrayList<int[]> findWaterBlocks(
            EntityPlayer player,
            int centerX,
            int centerZ,
            int radius
    ) {
        ArrayList<int[]> candidates = new ArrayList<int[]>();
        World world = player.worldObj;
        int centerY = MathHelper.floor_double(player.posY);
        int verticalRadius = Math.max(1, ModConfig.fishingSearchVerticalRadius);
        long radiusSquared = (long) radius * radius;
        for (int x = centerX - radius; x <= centerX + radius; x++) {
            for (int z = centerZ - radius; z <= centerZ + radius; z++) {
                if (square(x - centerX) + square(z - centerZ) > radiusSquared) {
                    continue;
                }
                for (int y = Math.max(0, centerY - verticalRadius);
                        y <= Math.min(255, centerY + verticalRadius); y++) {
                    if (FishingWaterRules.isFishable(world, x, y, z)
                            && (y >= 255 || !FishingWaterRules.isFishable(world, x, y + 1, z))) {
                        candidates.add(new int[]{x, y, z});
                    }
                }
            }
        }
        return candidates;
    }

    private static int effectiveSearchRadius() {
        int configuredRadius = Math.max(1, ModConfig.fishingSearchRadius);
        MinecraftServer server = MinecraftServer.getServer();
        if (server == null || server.getConfigurationManager() == null) {
            return configuredRadius;
        }

        int viewDistanceChunks = server.getConfigurationManager().getViewDistance();
        if (viewDistanceChunks <= 0) {
            return configuredRadius;
        }
        long viewDistanceBlocks = (long) viewDistanceChunks * 16L;
        return (int) Math.min((long) configuredRadius, viewDistanceBlocks);
    }

    private static boolean isHookOverFishableWater(World world, EntityFishHook hook) {
        int x = MathHelper.floor_double(hook.posX);
        int y = MathHelper.floor_double(hook.posY);
        int z = MathHelper.floor_double(hook.posZ);
        return FishingWaterRules.isFishable(world, x, y, z)
                || FishingWaterRules.isFishable(world, x, y - 1, z)
                || FishingWaterRules.isFishable(world, x, y + 1, z);
    }

    private static SpotTarget findNearestSpot(
            EntityPlayer player,
            World world,
            long worldTime,
            double x,
            double y,
            double z
    ) {
        SpotTarget nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        int radius = Math.max(1, effectiveSearchRadius());
        double radiusSquared = (double) radius * radius;
        for (Map.Entry<EntityPlayer, Session> entry : SESSIONS.entrySet()) {
            EntityPlayer owner = entry.getKey();
            Session session = entry.getValue();
            if (owner == null || session == null || !session.clientActive
                    || owner.worldObj != world || session.spots.length == 0) {
                continue;
            }

            double ownerDistanceX = owner.posX - player.posX;
            double ownerDistanceZ = owner.posZ - player.posZ;
            if (ownerDistanceX * ownerDistanceX + ownerDistanceZ * ownerDistanceZ > radiusSquared) {
                continue;
            }

            for (FishingSpot spot : session.spots) {
                double distance = spot.distanceSq(world, worldTime, x, y, z);
                if (distance < nearestDistance) {
                    nearestDistance = distance;
                    nearest = new SpotTarget(owner, session, spot);
                }
            }
        }
        return nearest;
    }

    private static void catchFish(EntityPlayer player, Session session, SpotTarget target) {
        if (target == null || target.session == null || target.spot == null) {
            return;
        }

        session.catchAwarded = true;
        session.alignmentTicks = 0;
        retractHook(player, session);
        player.worldObj.playSoundAtEntity(
                player,
                "random.splash",
                0.75F,
                0.9F + player.getRNG().nextFloat() * 0.2F
        );
        Random random = player.getRNG();
        if (ModConfig.fishingRemoveShadowOnCatch
                && random.nextFloat() * 100.0F < ModConfig.fishingShadowDisappearChancePercent) {
            removeCaughtSpot(target.owner, target.session, target.spot);
        }

        int rewardRolls = FishingEventRules.getLootRollCount(session.eventMask, random);
        ArrayList<ItemStack> displayRewards = new ArrayList<ItemStack>(rewardRolls);
        for (int roll = 0; roll < rewardRolls; roll++) {
            ItemStack reward = rollReward(player, session, target.spot, random);
            if (reward == null) {
                continue;
            }

            ItemStack displayReward = reward.copy();
            if (!player.inventory.addItemStackToInventory(reward)) {
                player.entityDropItem(reward, 0.0F);
            }
            player.inventory.markDirty();
            displayRewards.add(displayReward);
        }
        if (!displayRewards.isEmpty()) {
            sendCatch(player, displayRewards.toArray(new ItemStack[displayRewards.size()]));
        }
    }

    private static ItemStack rollReward(
            EntityPlayer player,
            Session session,
            FishingSpot caughtSpot,
            Random random
    ) {
        FishingLootPools.RollResult poolResult = FishingLootPools.roll(
                player.worldObj,
                player,
                caughtSpot,
                random,
                session.lastFishIndex
        );
        if (poolResult.isHandled()) {
            updateLastFishIndex(session, poolResult.getReward());
            return poolResult.getReward();
        }

        if (random.nextFloat() * 100.0F < ModConfig.fishingVanillaLootChancePercent) {
            ItemStack vanillaReward = rollVanillaLoot(player, random);
            if (vanillaReward != null) {
                return vanillaReward;
            }
        }

        FishingCatch fish = FishingCatalog.choose(random, session.lastFishIndex);
        if (fish == null || FishingContent.toontownFish == null) {
            FMLLog.warning("[RiftFlux] Fishing fish registry produced no fish entry.");
            return null;
        }

        int fishId = indexOf(fish);
        session.lastFishIndex = fishId;
        return new ItemStack(FishingContent.toontownFish, 1, fishId);
    }

    private static void updateLastFishIndex(Session session, ItemStack reward) {
        if (reward != null && reward.getItem() == FishingContent.toontownFish
                && reward.getItemDamage() >= 0 && reward.getItemDamage() < FishingCatalog.size()) {
            session.lastFishIndex = reward.getItemDamage();
        }
    }

    private static void removeCaughtSpot(EntityPlayer owner, Session session, FishingSpot caughtSpot) {
        if (caughtSpot == null) {
            return;
        }

        int caughtIndex = -1;
        for (int index = 0; index < session.spots.length; index++) {
            if (session.spots[index] == caughtSpot) {
                caughtIndex = index;
                break;
            }
        }
        if (caughtIndex < 0) {
            return;
        }

        FishingSpot[] remaining = new FishingSpot[session.spots.length - 1];
        System.arraycopy(session.spots, 0, remaining, 0, caughtIndex);
        System.arraycopy(
                session.spots,
                caughtIndex + 1,
                remaining,
                caughtIndex,
                remaining.length - caughtIndex
        );
        session.spots = remaining;
        int centerX = MathHelper.floor_double(owner.posX);
        int centerZ = MathHelper.floor_double(owner.posZ);
        refreshSession(owner, session, centerX, centerZ, caughtSpot);
        session.retryAt = session.spots.length < session.shadowCount
                ? owner.worldObj.getTotalWorldTime() + NO_WATER_RETRY_TICKS
                : Long.MAX_VALUE;
        if (session.spots.length == 0) {
            sendInactive(owner, session);
        } else {
            syncState(owner, session);
        }
    }

    private static ItemStack rollVanillaLoot(EntityPlayer player, Random random) {
        ItemStack reward = FishingHooks.getRandomFishable(
                random,
                random.nextFloat(),
                EnchantmentHelper.func_151386_g(player),
                EnchantmentHelper.func_151387_h(player)
        );
        return reward;
    }

    private static void retractHook(EntityPlayer player, Session session) {
        if (session.hook != null) {
            session.hook.field_146044_a = 0;
            session.hook.setDead();
            session.hook = null;
            player.swingItem();
        }
    }

    private static int indexOf(FishingCatch fish) {
        for (int index = 0; index < FishingCatalog.size(); index++) {
            if (FishingCatalog.get(index) == fish) {
                return index;
            }
        }
        return 0;
    }

    private static int requiredAlignmentTicks() {
        return Math.max(1, (int) Math.ceil(ModConfig.fishingAlignmentSeconds * 20.0F));
    }

    private static long square(int value) {
        return (long) value * value;
    }

    private static double square(double value) {
        return value * value;
    }

    private static void syncState(EntityPlayer player, Session session) {
        broadcastState(player, true, session.seed, session.spots);
        session.nextSharedSyncAt = player.worldObj.getTotalWorldTime() + SHARED_STATE_SYNC_INTERVAL_TICKS;
    }

    private static void sendInactive(EntityPlayer player) {
        broadcastState(player, false, 0L, new FishingSpot[0]);
    }

    private static void sendInactive(EntityPlayer player, Session session) {
        broadcastState(player, false, 0L, new FishingSpot[0]);
        if (session != null && player.worldObj != null) {
            session.nextSharedSyncAt = player.worldObj.getTotalWorldTime() + SHARED_STATE_SYNC_INTERVAL_TICKS;
        }
    }

    private static void broadcastState(
            EntityPlayer owner,
            boolean active,
            long seed,
            FishingSpot[] spots
    ) {
        if (RFNetwork.CH == null || owner == null || owner.worldObj == null) {
            return;
        }

        int radius = Math.max(1, effectiveSearchRadius());
        double radiusSquared = (double) radius * radius;
        MsgFishingState message = new MsgFishingState(
                owner.getEntityId(),
                active,
                seed,
                spots
        );
        for (Object candidate : owner.worldObj.playerEntities) {
            if (!(candidate instanceof EntityPlayerMP)) {
                continue;
            }
            EntityPlayerMP viewer = (EntityPlayerMP) candidate;
            double distanceX = viewer.posX - owner.posX;
            double distanceZ = viewer.posZ - owner.posZ;
            if (distanceX * distanceX + distanceZ * distanceZ <= radiusSquared) {
                RFNetwork.CH.sendTo(message, viewer);
            }
        }
    }

    private static void sendCatch(EntityPlayer player, ItemStack[] caughtStacks) {
        if (RFNetwork.CH != null && player instanceof EntityPlayerMP) {
            RFNetwork.CH.sendTo(new MsgFishingCatch(caughtStacks), (EntityPlayerMP) player);
        }
    }

    private static final class SpotTarget {
        private final EntityPlayer owner;
        private final Session session;
        private final FishingSpot spot;

        private SpotTarget(EntityPlayer owner, Session session, FishingSpot spot) {
            this.owner = owner;
            this.session = session;
            this.spot = spot;
        }
    }

    private static final class Session {
        private final int dimensionId;
        private int centerX;
        private int centerZ;
        private final long seed;
        private FishingSpot[] spots;
        private long retryAt;
        private int searchRadius;
        private int eventMask;
        private int shadowCount;
        private boolean clientActive = true;
        private long nextSharedSyncAt = Long.MIN_VALUE;
        private EntityFishHook hook;
        private int alignmentTicks;
        private int lastFishIndex = -1;
        private boolean catchAwarded;
        private int nextSpotId = 1;

        private Session(
                int dimensionId,
                int centerX,
                int centerZ,
                long seed,
                FishingSpot[] spots,
                long retryAt,
                int searchRadius,
                int eventMask,
                int shadowCount
        ) {
            this.dimensionId = dimensionId;
            this.centerX = centerX;
            this.centerZ = centerZ;
            this.seed = seed;
            this.spots = spots;
            this.retryAt = retryAt;
            this.searchRadius = searchRadius;
            this.eventMask = eventMask;
            this.shadowCount = shadowCount;
        }

        private int nextSpotId() {
            int result = this.nextSpotId++;
            if (result <= 0) {
                this.nextSpotId = 2;
                return 1;
            }
            return result;
        }
    }
}
