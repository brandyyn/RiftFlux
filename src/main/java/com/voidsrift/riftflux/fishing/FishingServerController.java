package com.voidsrift.riftflux.fishing;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.compat.BackhandCompat;
import com.voidsrift.riftflux.mist.CelestialSpawnEvents;
import com.voidsrift.riftflux.net.MsgFishingCatch;
import com.voidsrift.riftflux.net.MsgFishingNotice;
import com.voidsrift.riftflux.net.MsgFishingRodProfile;
import com.voidsrift.riftflux.net.MsgFishingState;
import com.voidsrift.riftflux.net.RFNetwork;
import cpw.mods.fml.common.FMLLog;
import java.util.ArrayList;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.FishingHooks;
import net.minecraft.world.World;

/** Server authority for bobber fishing, shadow placement, and rewards. */
public final class FishingServerController {
    private static final long SHARED_STATE_SYNC_INTERVAL_TICKS = 10L;
    private static final float CAST_SPEED_PER_BLOCK = 0.08F;
    private static final double SHADOW_VERTICAL_TOLERANCE = 0.25D;
    private static final Map<EntityPlayer, Session> SESSIONS = new WeakHashMap<EntityPlayer, Session>();
    private static final Map<EntityPlayer, net.minecraft.item.Item> LAST_PROFILE_ITEMS =
            new WeakHashMap<EntityPlayer, net.minecraft.item.Item>();
    /** Rod selected on the initial press, retained until its release packet arrives. */
    private static final Map<EntityPlayer, net.minecraft.item.Item> PENDING_CAST_RODS =
            new WeakHashMap<EntityPlayer, net.minecraft.item.Item>();
    private static final ConcurrentLinkedQueue<PendingAction> PENDING_ACTIONS =
            new ConcurrentLinkedQueue<PendingAction>();

    private FishingServerController() {
    }

    public static void queueCast(EntityPlayer player, float charge) {
        if (player != null) {
            PENDING_ACTIONS.add(PendingAction.cast(player, charge));
        }
    }

    public static void queuePull(EntityPlayer player, float charge) {
        if (player != null) {
            PENDING_ACTIONS.add(PendingAction.pull(player, charge));
        }
    }

    public static void queueRetract(EntityPlayer player, boolean guiOpen) {
        if (player != null) {
            PENDING_ACTIONS.add(PendingAction.retract(player, guiOpen));
        }
    }

    /** Runs network input on the logical server thread, never on Netty's thread. */
    public static void processPendingActions() {
        PendingAction action;
        while ((action = PENDING_ACTIONS.poll()) != null) {
            EntityPlayer player = action.player;
            if (player == null || player.worldObj == null || player.worldObj.isRemote
                    || player.isDead || !player.worldObj.playerEntities.contains(player)) {
                continue;
            }
            if (action.type == PendingAction.CAST) {
                cast(player, action.charge);
            } else if (action.type == PendingAction.PULL) {
                pull(player, action.charge);
            } else if (action.guiOpen) {
                retract(player);
            } else {
                retractAll(player);
            }
        }
    }

    /**
     * Resolves the rod that owns this player's fishing state. Backhand briefly
     * exposes its offhand as getHeldItem() during the right-click event, but it
     * restores the mainhand immediately afterward, so active sessions retain
     * the selected hand and resolve the live stack here.
     */
    public static ItemStack getActiveRodStack(EntityPlayer player) {
        return getActiveRodStack(player, null);
    }

    /** Resolves the exact interaction stack before a transient hand swap wins. */
    public static ItemStack getActiveRodStack(EntityPlayer player, ItemStack preferred) {
        if (player == null) {
            return null;
        }

        Session session = SESSIONS.get(player);
        if (session != null) {
            ItemStack bound = session.getRodStack(player);
            if (FishingRodCompatibility.isSupported(bound)) {
                return bound;
            }
        }

        if (FishingRodCompatibility.isSupported(preferred)) {
            return preferred;
        }

        return getActiveRodStackWithoutSession(player);
    }

    /** Returns the press-selected rod without making ordinary player ticks use it. */
    public static ItemStack getPendingCastRod(EntityPlayer player) {
        if (player == null) {
            return null;
        }
        net.minecraft.item.Item pendingItem = PENDING_CAST_RODS.get(player);
        ItemStack pending = findEquippedItem(player, pendingItem);
        if (FishingRodCompatibility.isSupported(pending)) {
            return pending;
        }
        if (pendingItem != null) {
            PENDING_CAST_RODS.remove(player);
        }
        return null;
    }

    /** Retains the server-side press selection until the client releases charge. */
    public static void rememberCastRod(EntityPlayer player, ItemStack rodStack) {
        if (player == null || !FishingRodCompatibility.isSupported(rodStack)) {
            return;
        }
        PENDING_CAST_RODS.put(player, rodStack.getItem());
    }

    private static ItemStack findEquippedItem(EntityPlayer player, net.minecraft.item.Item item) {
        if (player == null || item == null) {
            return null;
        }
        ItemStack current = player.getHeldItem();
        if (current != null && current.getItem() == item) {
            return current;
        }
        ItemStack mainhand = BackhandCompat.getMainhandItem(player);
        if (mainhand != null && mainhand.getItem() == item) {
            return mainhand;
        }
        ItemStack offhand = BackhandCompat.getOffhandItem(player);
        return offhand != null && offhand.getItem() == item ? offhand : null;
    }

    private static ItemStack getActiveRodStackWithoutSession(EntityPlayer player) {
        ItemStack current = player.getHeldItem();
        boolean offhandAction = BackhandCompat.isUsingOffhand(player)
                || BackhandCompat.isOffhandItemInUse(player)
                || BackhandCompat.isExecutingOffhandAction();
        if (offhandAction) {
            // Backhand can expose its temporary action stack through
            // getHeldItem(), or leave getHeldItem() unchanged and expose the
            // real stack through its offhand accessor. Prefer either view
            // before allowing the mainhand rod to win.
            if (FishingRodCompatibility.isSupported(current)) {
                return current;
            }
            ItemStack offhand = BackhandCompat.getOffhandItem(player);
            if (FishingRodCompatibility.isSupported(offhand)) {
                return offhand;
            }
        }

        ItemStack mainhand = BackhandCompat.getMainhandItem(player);
        if (FishingRodCompatibility.isSupported(mainhand)) {
            return mainhand;
        }

        ItemStack offhand = BackhandCompat.getOffhandItem(player);
        if (FishingRodCompatibility.isSupported(offhand)) {
            return offhand;
        }

        if (FishingRodCompatibility.isSupported(current)) {
            return current;
        }

        // Preserve the unsupported-rod profile reset path for blacklisted or
        // otherwise potential rods when no supported rod is available.
        if (FishingRodCompatibility.isPotentialRod(current)) {
            return current;
        }
        if (FishingRodCompatibility.isPotentialRod(mainhand)) {
            return mainhand;
        }
        return FishingRodCompatibility.isPotentialRod(offhand) ? offhand : null;
    }

    public static void tick(EntityPlayer player) {
        if (!ModConfig.enableFishingModule || player == null || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }

        Session current = SESSIONS.get(player);
        if (current != null && current.getRodStack(player) == null) {
            // The rod that created this session is no longer equipped.  Do this
            // before resolving the newly held item, otherwise a different
            // ItemFishingRod can inherit the old session and hook state.
            retractAll(player);
            sendInactive(player, current);
            SESSIONS.remove(player);
            LAST_PROFILE_ITEMS.remove(player);
            return;
        }

        ItemStack held = getActiveRodStack(player);
        FishingRodCompatibility.RodProfile profile = FishingRodCompatibility.getProfile(held);
        if (profile == null) {
            syncUnsupportedRodProfile(player, held);
            deactivate(player);
            return;
        }
        LAST_PROFILE_ITEMS.remove(player);

        Session session = ensureSession(player, profile, held);
        if (session == null) {
            return;
        }
        sendRodProfile(player, session);

        boolean hookStateChanged = pruneHooks(player, session);
        long worldTime = player.worldObj.getTotalWorldTime();
        boolean spotStateChanged = updateSpots(player, session, worldTime);
        if (spotStateChanged || hookStateChanged || worldTime >= session.nextSharedSyncAt) {
            if (session.spots.length == 0) {
                sendInactive(player, session);
            } else {
                syncState(player, session);
            }
        }
    }

    /** Runs after the RiftFlux bobber tick; only the custom shadow check runs here. */
    public static void tickHooks(World world) {
        if (!ModConfig.enableFishingModule || world == null || world.isRemote || SESSIONS.isEmpty()) {
            return;
        }

        for (Map.Entry<EntityPlayer, Session> entry : SESSIONS.entrySet()) {
            EntityPlayer player = entry.getKey();
            Session session = entry.getValue();
            if (player == null || session == null || player.worldObj != world) {
                continue;
            }
            ItemStack held = session.getRodStack(player);
            if (!FishingRodCompatibility.isSupported(held)) {
                continue;
            }

            boolean attachedHookBeforeTick = hasAttachedHook(session, player);
            boolean hookStateChanged = pruneHooks(player, session);
            for (int index = 0; index < session.hooks.size();) {
                HookState hookState = session.hooks.get(index);
                EntityFishHook hook = hookState.hook;
                if (hook == null || hook.isDead || hook.worldObj != world) {
                    session.hooks.remove(index);
                    hookStateChanged = true;
                    continue;
                }

                // Keep vanilla bite state disabled; RiftFlux awards only through
                // shadow interception.
                hook.field_146044_a = 0;
                hook.field_146045_ax = 0;
                updateHookAfterEntityTick(player, session, hookState);
                if (index < session.hooks.size() && session.hooks.get(index) == hookState) {
                    index++;
                } else {
                    hookStateChanged = true;
                }
            }
            if (synchronizePlayerFishEntity(player, session)) {
                hookStateChanged = true;
            }
            if (attachedHookBeforeTick != hasAttachedHook(session, player)) {
                hookStateChanged = true;
            }
            if (hookStateChanged) {
                if (session.spots.length == 0) {
                    sendInactive(player, session);
                } else {
                    syncState(player, session);
                }
            }
        }
    }

    private static void updateHookAfterEntityTick(
            EntityPlayer player,
            Session session,
            HookState hookState
    ) {
        if (hookState == null || hookState.hook == null || hookState.hook.isDead) {
            return;
        }

        EntityFishHook hook = hookState.hook;
        World world = player.worldObj;
        long worldTime = world.getTotalWorldTime();
        // A mob hook is an entity interaction, not a fishing cast. It must stay
        // free of the fishable-liquid bait charge even when the mob is in water.
        if (hook.field_146043_c != null && !hook.field_146043_c.isDead) {
            hookState.alignmentTicks = 0;
            return;
        }

        boolean hookInFishableLiquid = isHookInFishableLiquid(hook);
        if (!hookInFishableLiquid) {
            hookState.alignmentTicks = 0;
            return;
        }

        CastState castState = hookState.castState;
        if (castState != null && !castState.baitResolved) {
            castState.baitResolved = true;
            castState.baitAvailable = FishingRodCompatibility.consumeJellybeans(
                    player,
                    castState.jellybeanCost
            );
            if (!castState.baitAvailable) {
                sendFishingNotice(player, "fishing.no_jellybeans");
            }
        }
        if (castState != null && !castState.baitAvailable) {
            retractHook(player, session, hookState);
            return;
        }

        SpotTarget nearest = findNearestSpot(player, world, worldTime, hook);
        boolean targetFound = nearest != null
                && isHookInterceptingShadow(world, worldTime, hook, nearest.spot);
        if (targetFound) {
            hookState.alignmentTicks++;
        } else {
            hookState.alignmentTicks = 0;
        }

        if (hookState.alignmentTicks >= requiredAlignmentTicks()) {
            catchFish(player, session, nearest, hookState);
        }
    }

    public static void cast(EntityPlayer player, float requestedCharge) {
        if (!ModConfig.enableFishingModule || player == null || player.worldObj == null
                || player.worldObj.isRemote) {
            return;
        }

        Session session = SESSIONS.get(player);
        ItemStack held;
        if (session == null) {
            net.minecraft.item.Item pendingItem = PENDING_CAST_RODS.get(player);
            held = pendingItem == null
                    ? getActiveRodStack(player)
                    : findEquippedItem(player, pendingItem);
            if (pendingItem != null && held == null) {
                PENDING_CAST_RODS.remove(player);
                return;
            }
        } else {
            // Never replace a missing session-bound rod with whatever happens
            // to be in another hand.  A late/stale cast packet during a hand
            // swap must not create a vanilla hook or reuse Jellybean Lace's
            // multi-hook profile for a different rod.
            held = session.getRodStack(player);
            if (held == null) {
                retractAll(player);
                return;
            }
        }
        PENDING_CAST_RODS.remove(player);
        FishingRodCompatibility.RodProfile profile = session == null
                ? FishingRodCompatibility.getProfile(held)
                : session.profile;
        if (profile == null || !FishingRodCompatibility.isSupported(held)) {
            return;
        }

        if (session == null) {
            session = ensureSession(
                    player,
                    profile,
                    held
            );
        }
        pruneHooks(player, session);
        if (!session.hooks.isEmpty()) {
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

        int hookCount = profile.getHookCountForCharge(charge);
        int jellybeanCost = profile.getJellybeanCostForCharge(charge);
        CastState castState = new CastState(jellybeanCost);

        float minimumRange = Math.max(1.0F, profile.getMinimumRange());
        float maximumRange = Math.max(minimumRange, profile.getMaximumRange());
        float range = minimumRange + (maximumRange - minimumRange) * charge;
        float yaw = player.rotationYaw * 0.017453292F;
        float pitch = player.rotationPitch * 0.017453292F;
        double directionX = -MathHelper.sin(yaw) * MathHelper.cos(pitch);
        double directionY = -MathHelper.sin(pitch);
        double directionZ = MathHelper.cos(yaw) * MathHelper.cos(pitch);

        if (!FishingRodCompatibility.usesRiftFluxCast(held)) {
            // Let compatible foreign rods perform their own normal cast first so
            // their durability, sound, bait checks, and item-specific setup run.
            // The shared RiftFlux path then retunes the standard hook's range and
            // adds any configured secondary hooks without damaging the rod again.
            final ItemStack castStack = held;
            final EntityFishHook[] nativeHookHolder = new EntityFishHook[1];
            BooleanSupplier nativeCast = new BooleanSupplier() {
                @Override
                public boolean getAsBoolean() {
                    castStack.getItem().onItemRightClick(castStack, player.worldObj, player);
                    nativeHookHolder[0] = player.fishEntity;
                    return true;
                }
            };
            if (session.usesOffhandRod()) {
                BackhandCompat.useOffhandItem(player, nativeCast);
            } else {
                nativeCast.getAsBoolean();
            }
            EntityFishHook nativeHook = nativeHookHolder[0];
            if (nativeHook == null || nativeHook.isDead || nativeHook.worldObj != player.worldObj) {
                return;
            }
            nativeHook.func_146035_c(directionX, directionY, directionZ, range * CAST_SPEED_PER_BLOCK, 1.0F);
            session.hooks.add(new HookState(nativeHook, castState));
            spawnAdditionalHooks(
                    player,
                    session,
                    hookCount - 1,
                    directionX,
                    directionY,
                    directionZ,
                    range,
                    profile.getSecondaryHookRangeReductionPercent(),
                    castState
            );
            synchronizePlayerFishEntity(player, session);
            syncActiveState(player, session);
            return;
        }

        EntityFishHook hook = new EntityFishHook(player.worldObj, player);
        hook.func_146035_c(directionX, directionY, directionZ, range * CAST_SPEED_PER_BLOCK, 1.0F);
        if (player.worldObj.spawnEntityInWorld(hook)) {
            session.hooks.add(new HookState(hook, castState));
            spawnAdditionalHooks(
                    player,
                    session,
                    hookCount - 1,
                    directionX,
                    directionY,
                    directionZ,
                    range,
                    profile.getSecondaryHookRangeReductionPercent(),
                    castState
            );
            synchronizePlayerFishEntity(player, session);
            player.worldObj.playSoundAtEntity(
                    player,
                    "random.bow",
                    0.5F,
                    0.8F + player.getRNG().nextFloat() * 0.4F
            );
            held.damageItem(1, player);
            player.swingItem();
            syncActiveState(player, session);
        } else {
            hook.setDead();
            synchronizePlayerFishEntity(player, session);
        }
    }

    private static void spawnAdditionalHooks(
            EntityPlayer player,
            Session session,
            int additionalHookCount,
            double directionX,
            double directionY,
            double directionZ,
            float mainRange,
            float rangeReductionPercent,
            CastState castState
    ) {
        if (additionalHookCount <= 0) {
            return;
        }

        float reduction = Math.max(0.0F, Math.min(100.0F, rangeReductionPercent)) * 0.01F;
        float secondaryRange = Math.max(1.0F, mainRange * (1.0F - reduction));
        for (int index = 0; index < additionalHookCount; index++) {
            EntityFishHook hook = new EntityFishHook(player.worldObj);
            hook.field_146042_b = player;
            float yawRadians = player.rotationYaw * 0.017453292F;
            hook.setLocationAndAngles(
                    player.posX,
                    player.posY + 1.62D - player.yOffset,
                    player.posZ,
                    player.rotationYaw,
                    player.rotationPitch
            );
            hook.posX -= MathHelper.cos(yawRadians) * 0.16D;
            hook.posY -= 0.1D;
            hook.posZ -= MathHelper.sin(yawRadians) * 0.16D;
            hook.setPosition(hook.posX, hook.posY, hook.posZ);
            hook.yOffset = 0.0F;
            hook.func_146035_c(
                    directionX,
                    directionY,
                    directionZ,
                    secondaryRange * CAST_SPEED_PER_BLOCK,
                    1.0F
            );
            if (player.worldObj.spawnEntityInWorld(hook)) {
                session.hooks.add(new HookState(hook, castState));
            } else {
                hook.setDead();
            }
        }
    }

    public static void clear(EntityPlayer player) {
        if (player != null) {
            Session session = SESSIONS.remove(player);
            LAST_PROFILE_ITEMS.remove(player);
            PENDING_CAST_RODS.remove(player);
            if (session != null) {
                sendInactive(player, session);
            }
        }
    }

    /** Hides shadows when the rod is unequipped without doing repeated work afterward. */
    public static void deactivate(EntityPlayer player) {
        if (player == null) {
            return;
        }
        Session session = SESSIONS.get(player);
        if (session != null) {
            if (!session.hooks.isEmpty()) {
                retractAll(player);
                session = SESSIONS.get(player);
            }
            if (session != null && session.clientActive) {
                session.clientActive = false;
                sendInactive(player, session);
            }
        }
    }

    public static boolean hasActiveHooks(EntityPlayer player) {
        return hasActiveHooks(player, null);
    }

    /**
     * Checks active hooks for the selected rod and discards an orphaned native
     * bobber left by an older Jellybean cast path instead of treating it as a
     * live RiftFlux cast.
     */
    public static boolean hasActiveHooks(EntityPlayer player, ItemStack selectedRod) {
        if (player == null) {
            return false;
        }
        Session session = SESSIONS.get(player);
        if (session != null) {
            pruneHooks(player, session);
            // pruneHooks removes/retracts any orphaned native hook and restores
            // fishEntity to tracked primary hook.  Read state after that repair;
            // the old pre-repair flag made a stale vanilla bobber consume the
            // next right-click instead of starting Jellybean Lace's cast.
            return !session.hooks.isEmpty();
        }
        if (player.fishEntity != null && !player.fishEntity.isDead
                && selectedRod != null
                && selectedRod.getItem() instanceof ItemJellybeanLace) {
            // A Jellybean session always tracks its bobbers.  An untracked
            // player.fishEntity here is a stale vanilla hook; remove it
            // without invoking vanilla's loot/reel method, then permit the
            // requested Jellybean cast to proceed.
            player.fishEntity.setDead();
            player.fishEntity = null;
            return false;
        }
        return player.fishEntity != null && !player.fishEntity.isDead;
    }

    /** True when this exact bobber is tracked by a RiftFlux fishing session. */
    public static boolean ownsHook(EntityFishHook hook) {
        if (hook == null || hook.field_146042_b == null) {
            return false;
        }
        Session session = SESSIONS.get(hook.field_146042_b);
        if (session == null) {
            return false;
        }
        for (HookState hookState : session.hooks) {
            if (hookState != null && hookState.hook == hook) {
                return true;
            }
        }
        return false;
    }

    /** True when at least one live RiftFlux bobber is attached to an entity. */
    public static boolean hasAttachedHook(EntityPlayer player) {
        if (player == null) {
            return false;
        }

        Session session = SESSIONS.get(player);
        if (session != null) {
            pruneHooks(player, session);
            for (HookState hookState : session.hooks) {
                if (isAttachedHook(hookState == null ? null : hookState.hook, player)) {
                    return true;
                }
            }
            return false;
        }

        return isAttachedHook(player.fishEntity, player);
    }

    private static boolean isAttachedHook(EntityFishHook hook, EntityPlayer player) {
        return hook != null
                && !hook.isDead
                && hook.worldObj == player.worldObj
                && hook.field_146042_b == player
                && hook.field_146043_c != null
                && !hook.field_146043_c.isDead;
    }

    /** Reads attachment state without pruning or mutating session/player state. */
    private static boolean hasAttachedHook(Session session, EntityPlayer player) {
        if (session == null || player == null) {
            return false;
        }
        for (HookState hookState : session.hooks) {
            if (isAttachedHook(hookState == null ? null : hookState.hook, player)) {
                return true;
            }
        }
        return false;
    }

    /** Applies vanilla's entity reel impulse, scaled by charged pull strength. */
    public static void pull(EntityPlayer player, float requestedCharge) {
        if (!ModConfig.enableFishingModule || player == null || player.worldObj == null
                || player.worldObj.isRemote) {
            return;
        }

        Session session = SESSIONS.get(player);
        if (session == null || !FishingRodCompatibility.isSupported(session.getRodStack(player))) {
            return;
        }

        pruneHooks(player, session);
        float strength = requestedCharge;
        if (Float.isNaN(strength) || Float.isInfinite(strength)) {
            strength = 0.0F;
        } else if (strength < 0.0F) {
            strength = 0.0F;
        } else if (strength > 1.0F) {
            strength = 1.0F;
        }

        boolean pulled = false;
        ArrayList<Entity> pulledTargets = new ArrayList<Entity>(session.hooks.size());
        for (int index = session.hooks.size() - 1; index >= 0; index--) {
            HookState hookState = session.hooks.get(index);
            EntityFishHook hook = hookState == null ? null : hookState.hook;
            if (hook == null || hook.isDead) {
                continue;
            }

            Entity attached = hook.field_146043_c;
            if (attached == null || attached.isDead) {
                continue;
            }

            if (!containsIdentity(pulledTargets, attached)) {
                // Sum every hook attached to this exact entity. Two hooks on
                // one mob therefore produce two vanilla-strength impulses;
                // hooks on different mobs are processed independently below.
                applyPullImpulse(player, session, attached, strength);
                pulledTargets.add(attached);
            }
            hook.field_146043_c = null;
            hook.field_146044_a = 0;
            hook.setDead();
            session.hooks.remove(index);
            pulled = true;
        }

        if (pulled) {
            synchronizePlayerFishEntity(player, session);
            player.swingItem();
            syncActiveState(player, session);
        }
    }

    private static boolean containsIdentity(ArrayList<Entity> entities, Entity target) {
        for (Entity entity : entities) {
            if (entity == target) {
                return true;
            }
        }
        return false;
    }

    private static void applyPullImpulse(
            EntityPlayer player,
            Session session,
            Entity attached,
            float strength
    ) {
        double distanceX = 0.0D;
        double distanceY = 0.0D;
        double distanceZ = 0.0D;
        double verticalArc = 0.0D;
        for (HookState hookState : session.hooks) {
            EntityFishHook hook = hookState == null ? null : hookState.hook;
            if (hook == null || hook.isDead || hook.field_146043_c != attached) {
                continue;
            }

            double hookDistanceX = player.posX - hook.posX;
            double hookDistanceY = player.posY - hook.posY;
            double hookDistanceZ = player.posZ - hook.posZ;
            double hookDistance = MathHelper.sqrt_double(
                    hookDistanceX * hookDistanceX
                            + hookDistanceY * hookDistanceY
                            + hookDistanceZ * hookDistanceZ
            );
            distanceX += hookDistanceX;
            distanceY += hookDistanceY;
            distanceZ += hookDistanceZ;
            verticalArc += MathHelper.sqrt_double(hookDistance) * 0.08D;
        }

        // Vanilla's reel impulse is 1x.  Charge is normalized green-to-red,
        // so minimum charge remains vanilla strength and maximum charge uses
        // the server-configured multiplier (3x by default).
        double maximumMultiplier = Math.max(1.0D, Math.min(
                16.0D,
                (double) ModConfig.fishingPullMaximumMultiplier
        ));
        double pullMultiplier = 1.0D + (maximumMultiplier - 1.0D) * strength;
        double scaledStrength = 0.1D * pullMultiplier;
        attached.motionX += distanceX * scaledStrength;
        attached.motionY += distanceY * scaledStrength
                + verticalArc * pullMultiplier;
        attached.motionZ += distanceZ * scaledStrength;
    }

    /** Retracts every RiftFlux bobber owned by this player. */
    public static void retractAll(EntityPlayer player) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote) {
            return;
        }

        Session session = SESSIONS.get(player);
        if (session == null) {
            if (player.fishEntity != null && !player.fishEntity.isDead) {
                player.fishEntity.func_146034_e();
                player.swingItem();
            }
            return;
        }

        while (!session.hooks.isEmpty()) {
            retractHook(player, session, session.hooks.get(session.hooks.size() - 1));
        }
        // A native/custom cast can briefly exist outside the session list while
        // the rod hand is changing.  Do not leave that orphan attached to the
        // player, where the next rod can treat it as its own vanilla hook.
        if (player.fishEntity != null && !player.fishEntity.isDead) {
            player.fishEntity.func_146034_e();
        }
        synchronizePlayerFishEntity(player, session);
        syncActiveState(player, session);
    }

    public static void retract(EntityPlayer player) {
        if (!ModConfig.enableFishingModule || !ModConfig.fishingRetractOnGuiOpen
                || player == null || player.worldObj == null
                || player.worldObj.isRemote) {
            return;
        }

        retractAll(player);
    }

    public static void clearAll() {
        SESSIONS.clear();
        LAST_PROFILE_ITEMS.clear();
        PENDING_CAST_RODS.clear();
        PENDING_ACTIONS.clear();
    }

    private static Session ensureSession(
            EntityPlayer player,
            FishingRodCompatibility.RodProfile profile,
            ItemStack rodStack
    ) {
        World world = player.worldObj;
        long worldTime = world.getTotalWorldTime();
        int centerX = MathHelper.floor_double(player.posX);
        int centerZ = MathHelper.floor_double(player.posZ);
        Session current = SESSIONS.get(player);
        if (current != null) {
            if (current.getRodStack(player) == null) {
                if (!current.hooks.isEmpty()) {
                    retractAll(player);
                }
                sendInactive(player, current);
                SESSIONS.remove(player);
                current = null;
            }
        }
        if (current != null) {
            if (!current.profile.sameSettings(profile)) {
                if (!current.hooks.isEmpty()) {
                    retractAll(player);
                }
                sendInactive(player, current);
                SESSIONS.remove(player);
                current = null;
            }
        }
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

        Session refreshed = buildSession(player, centerX, centerZ, worldTime, profile, rodStack);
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
        String sunEventTexture = CelestialSpawnEvents.getActiveSunEventTexture(world);
        String moonEventTexture = CelestialSpawnEvents.getActiveMoonEventTexture(world);
        int shadowCount = FishingEventRules.getShadowCount(
                eventMask,
                session.profile.getShadowCount(),
                sunEventTexture,
                moonEventTexture
        );
        if (session.eventMask != eventMask || session.shadowCount != shadowCount
                || !sameTexture(session.sunEventTexture, sunEventTexture)
                || !sameTexture(session.moonEventTexture, moonEventTexture)) {
            return worldTime >= session.retryAt;
        }
        boolean searchDue = worldTime >= session.retryAt;
        if (session.spots.length == 0) {
            return searchDue;
        }
        if (session.spots.length < shadowCount) {
            return searchDue;
        }
        if (session.searchRadius != effectiveSearchRadius(session.profile)) {
            return searchDue;
        }
        int refreshDistance = Math.max(1, session.searchRadius / 2);
        return square(centerX - session.centerX) + square(centerZ - session.centerZ)
                >= square(refreshDistance) && searchDue;
    }

    private static boolean refreshSession(
            EntityPlayer player,
            Session session,
            int centerX,
            int centerZ
    ) {
        World world = player.worldObj;
        int eventMask = FishingEventRules.getActiveEventMask(world);
        String sunEventTexture = CelestialSpawnEvents.getActiveSunEventTexture(world);
        String moonEventTexture = CelestialSpawnEvents.getActiveMoonEventTexture(world);
        int shadowCount = FishingEventRules.getShadowCount(
                eventMask,
                session.profile.getShadowCount(),
                sunEventTexture,
                moonEventTexture
        );
        int searchRadius = effectiveSearchRadius(session.profile);
        boolean changed = session.eventMask != eventMask
                || session.shadowCount != shadowCount
                || !sameTexture(session.sunEventTexture, sunEventTexture)
                || !sameTexture(session.moonEventTexture, moonEventTexture)
                || session.searchRadius != searchRadius;

        session.centerX = centerX;
        session.centerZ = centerZ;
        session.eventMask = eventMask;
        session.shadowCount = shadowCount;
        session.sunEventTexture = sunEventTexture;
        session.moonEventTexture = moonEventTexture;
        session.searchRadius = searchRadius;

        changed |= removeSpotsOutsideRadius(player, session, world.getTotalWorldTime());

        if (session.spots.length >= shadowCount) {
            session.retryAt = world.getTotalWorldTime() + searchIntervalTicks();
            return changed;
        }

        ArrayList<int[]> candidates = findWaterBlocks(player, centerX, centerZ, searchRadius);
        if (candidates.isEmpty()) {
            session.retryAt = world.getTotalWorldTime() + searchIntervalTicks();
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
            )) {
                available.add(candidate);
            }
        }

        int addCount = Math.min(shadowCount - session.spots.length, available.size());
        if (addCount <= 0) {
            session.retryAt = world.getTotalWorldTime() + searchIntervalTicks();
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
        session.retryAt = world.getTotalWorldTime() + searchIntervalTicks();
        return true;
    }

    private static Session buildSession(
            EntityPlayer player,
            int centerX,
            int centerZ,
            long worldTime,
            FishingRodCompatibility.RodProfile profile,
            ItemStack rodStack
    ) {
        // Fishing rules are parsed once at startup (FishingContent); a session
        // build reads them from memory instead of re-parsing every config list.
        int searchRadius = effectiveSearchRadius(profile);
        int eventMask = FishingEventRules.getActiveEventMask(player.worldObj);
        String sunEventTexture = CelestialSpawnEvents.getActiveSunEventTexture(player.worldObj);
        String moonEventTexture = CelestialSpawnEvents.getActiveMoonEventTexture(player.worldObj);
        int shadowCount = FishingEventRules.getShadowCount(
                eventMask,
                profile.getShadowCount(),
                sunEventTexture,
                moonEventTexture
        );
        ArrayList<int[]> candidates = findWaterBlocks(player, centerX, centerZ, searchRadius);
        Random random = player.getRNG();
        int spotCount = Math.min(shadowCount, candidates.size());
        Session session = new Session(
                player.dimension,
                centerX,
                centerZ,
                random.nextLong(),
                new FishingSpot[0],
                worldTime + searchIntervalTicks(),
                searchRadius,
                eventMask,
                shadowCount,
                sunEventTexture,
                moonEventTexture,
                profile,
                rodStack == null ? null : rodStack.getItem(),
                BackhandCompat.isOffhandStack(player, rodStack)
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
        boolean needsRefill = false;
        FishingSpot[] current = session.spots;
        FishingSpot[] updated = new FishingSpot[current.length];
        int kept = 0;
        Random random = player.getRNG();
        for (FishingSpot spot : current) {
            if (isOutsideRadius(player, spot, worldTime, session.searchRadius)) {
                changed = true;
                needsRefill = true;
                continue;
            }
            if (!isSpotOnFishableSurface(player.worldObj, spot, worldTime)) {
                // A liquid column may have been replaced by terrain after the
                // spot was created. Retire it immediately instead of letting
                // its old route continue through a solid block.
                changed = true;
                needsRefill = true;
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
        }

        if (needsRefill) {
            // Refill on this tick; refreshSession still performs the expensive
            // column scan only when there is an actual deficit.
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

    /** Returns true only while the moving shadow still has a configured fluid below it. */
    private static boolean isSpotOnFishableSurface(World world, FishingSpot spot, long worldTime) {
        int x = spot.getWaterBlockX(worldTime);
        int z = spot.getWaterBlockZ(worldTime);
        // FishingSpot adds a small visual lift above the physical surface. Remove
        // it before converting the continuous surface coordinate to its fluid cell.
        int y = MathHelper.floor_double(spot.getY(world, worldTime) - 0.015D - 0.000001D);
        return FishingWaterRules.isFishable(world, x, y, z)
                && (y >= 255 || !FishingWaterRules.isFishable(world, x, y + 1, z));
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
                        + square(candidate[2] + 0.5D - startZ) > 0.25D
                        && isClearWaterRoute(player, startX, startZ, candidate)) {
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
            int[] surface = findRandomWaterSurface(player.worldObj, player, x, z);
            if (surface != null && isClearWaterRoute(player, startX, startZ, surface)) {
                return surface;
            }
        }
        ArrayList<int[]> fallback = findWaterBlocks(player, centerX, centerZ, radius);
        int fallbackAttempts = Math.min(64, fallback.size());
        for (int attempt = 0; attempt < fallbackAttempts; attempt++) {
            int[] candidate = fallback.get(random.nextInt(fallback.size()));
            if (isClearWaterRoute(player, startX, startZ, candidate)) {
                return candidate;
            }
        }
        return null;
    }

    /**
     * Checks the complete straight route before a shadow is allowed to move.
     * Targets are still selected freely within the radius, but a route is only
     * accepted when every crossed column contains a configured liquid surface.
     */
    private static boolean isClearWaterRoute(
            EntityPlayer player,
            double startX,
            double startZ,
            int[] target
    ) {
        World world = player.worldObj;
        int headY = Math.min(255, MathHelper.floor_double(player.posY + player.getEyeHeight()));
        int downwardDepth = Math.max(1, ModConfig.fishingSearchVerticalRadius);
        int startBlockX = MathHelper.floor_double(startX);
        int startBlockZ = MathHelper.floor_double(startZ);
        int startBlockY = findWaterSurfaceY(world, startBlockX, startBlockZ, headY, downwardDepth);
        if (startBlockY < 0) {
            return false;
        }

        double startSurfaceY = FishingWaterRules.surfaceY(world, startBlockX, startBlockY, startBlockZ);
        double targetX = target[0] + 0.5D;
        double targetZ = target[2] + 0.5D;
        double targetSurfaceY = FishingWaterRules.surfaceY(world, target[0], target[1], target[2]);
        double distance = Math.sqrt(square(startX - targetX) + square(startZ - targetZ));
        int sampleCount = Math.max(1, (int) Math.ceil(distance * 4.0D));
        for (int sample = 0; sample <= sampleCount; sample++) {
            double progress = sample / (double) sampleCount;
            double x = startX + (targetX - startX) * progress;
            double z = startZ + (targetZ - startZ) * progress;
            int blockX = MathHelper.floor_double(x);
            int blockZ = MathHelper.floor_double(z);
            int surfaceBlockY = findWaterSurfaceY(world, blockX, blockZ, headY, downwardDepth);
            if (surfaceBlockY < 0) {
                return false;
            }

            double expectedSurfaceY = startSurfaceY + (targetSurfaceY - startSurfaceY) * progress;
            double actualSurfaceY = FishingWaterRules.surfaceY(world, blockX, surfaceBlockY, blockZ);
            if (Math.abs(actualSurfaceY - expectedSurfaceY) > 0.75D) {
                // Reject steep height changes too; otherwise the interpolated
                // shadow could pass through a bank even when both endpoints are
                // valid fluid cells.
                return false;
            }
        }
        return true;
    }

    private static int[] findRandomWaterSurface(
            World world,
            EntityPlayer player,
            int x,
            int z
    ) {
        int headY = Math.min(255, MathHelper.floor_double(player.posY + player.getEyeHeight()));
        int downwardDepth = Math.max(1, ModConfig.fishingSearchVerticalRadius);
        int surfaceY = findWaterSurfaceY(world, x, z, headY, downwardDepth);
        if (surfaceY >= 0) {
            return new int[]{x, surfaceY, z};
        }
        return null;
    }

    /** Checks only blocks intersecting the hook's current bounding box. */
    private static boolean isHookInFishableLiquid(EntityFishHook hook) {
        if (hook == null || hook.worldObj == null) {
            return false;
        }

        World world = hook.worldObj;
        int minX = MathHelper.floor_double(hook.boundingBox.minX);
        int maxX = MathHelper.floor_double(hook.boundingBox.maxX);
        int minY = MathHelper.floor_double(hook.boundingBox.minY);
        int maxY = MathHelper.floor_double(hook.boundingBox.maxY);
        int minZ = MathHelper.floor_double(hook.boundingBox.minZ);
        int maxZ = MathHelper.floor_double(hook.boundingBox.maxZ);
        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    if (FishingWaterRules.isFishable(world, x, y, z)) {
                        return true;
                    }
                }
            }
        }
        return false;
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

    private static ArrayList<int[]> findWaterBlocks(
            EntityPlayer player,
            int centerX,
            int centerZ,
            int radius
    ) {
        ArrayList<int[]> candidates = new ArrayList<int[]>();
        World world = player.worldObj;
        int headY = Math.min(255, MathHelper.floor_double(player.posY + player.getEyeHeight()));
        int downwardDepth = Math.max(1, ModConfig.fishingSearchVerticalRadius);
        long radiusSquared = (long) radius * radius;
        for (int x = centerX - radius; x <= centerX + radius; x++) {
            for (int z = centerZ - radius; z <= centerZ + radius; z++) {
                if (square(x - centerX) + square(z - centerZ) > radiusSquared) {
                    continue;
                }
                int surfaceY = findWaterSurfaceY(world, x, z, headY, downwardDepth);
                if (surfaceY >= 0) {
                    candidates.add(new int[]{x, surfaceY, z});
                }
            }
        }
        return candidates;
    }

    /** Finds the first fishable surface at or below the player's head in one column. */
    private static int findWaterSurfaceY(
            World world,
            int x,
            int z,
            int headY,
            int downwardDepth
    ) {
        int lowestY = Math.max(0, headY - downwardDepth);
        for (int y = headY; y >= lowestY; y--) {
            if (FishingWaterRules.isFishable(world, x, y, z)
                    && (y >= 255 || !FishingWaterRules.isFishable(world, x, y + 1, z))) {
                return y;
            }
        }
        return -1;
    }

    private static int effectiveSearchRadius(FishingRodCompatibility.RodProfile profile) {
        int configuredRadius = profile == null
                ? Math.max(1, ModConfig.fishingSearchRadius)
                : Math.max(1, profile.getSearchRadius());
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

    private static SpotTarget findNearestSpot(
            EntityPlayer player,
            World world,
            long worldTime,
            EntityFishHook hook
    ) {
        SpotTarget nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (Map.Entry<EntityPlayer, Session> entry : SESSIONS.entrySet()) {
            EntityPlayer owner = entry.getKey();
            Session session = entry.getValue();
            if (owner == null || session == null || !session.clientActive
                    || owner.worldObj != world || session.spots.length == 0) {
                continue;
            }

            int radius = Math.max(1, session.searchRadius);
            double radiusSquared = (double) radius * radius;
            double ownerDistanceX = owner.posX - player.posX;
            double ownerDistanceZ = owner.posZ - player.posZ;
            if (ownerDistanceX * ownerDistanceX + ownerDistanceZ * ownerDistanceZ > radiusSquared) {
                continue;
            }

            for (FishingSpot spot : session.spots) {
                if (!isHookAtShadowHeight(world, worldTime, hook, spot)) {
                    continue;
                }
                double distance = horizontalDistanceSqToHook(spot, world, worldTime, hook);
                if (distance < nearestDistance) {
                    nearestDistance = distance;
                    nearest = new SpotTarget(owner, session, spot);
                }
            }
        }
        return nearest;
    }

    private static boolean isHookInterceptingShadow(
            World world,
            long worldTime,
            EntityFishHook hook,
            FishingSpot spot
    ) {
        if (!isHookAtShadowHeight(world, worldTime, hook, spot)) {
            return false;
        }

        double hitRadius = Math.max(0.1D, ModConfig.fishingShadowHitRadius);
        return horizontalDistanceSqToHook(spot, world, worldTime, hook) <= hitRadius * hitRadius;
    }

    /**
     * Checks the hook's actual vanilla bounding box against the shadow plane.
     * This is a local intersection test; it never searches for or moves toward
     * a fluid surface.
     */
    private static boolean isHookAtShadowHeight(
            World world,
            long worldTime,
            EntityFishHook hook,
            FishingSpot spot
    ) {
        double shadowY = spot.getY(world, worldTime);
        return hook.boundingBox.maxY >= shadowY - SHADOW_VERTICAL_TOLERANCE
                && hook.boundingBox.minY <= shadowY + SHADOW_VERTICAL_TOLERANCE;
    }

    /** Uses the hook's actual horizontal footprint instead of only its center point. */
    private static double horizontalDistanceSqToHook(
            FishingSpot spot,
            World world,
            long worldTime,
            EntityFishHook hook
    ) {
        double shadowX = spot.getX(worldTime);
        double shadowZ = spot.getZ(worldTime);
        double closestX = Math.max(hook.boundingBox.minX, Math.min(shadowX, hook.boundingBox.maxX));
        double closestZ = Math.max(hook.boundingBox.minZ, Math.min(shadowZ, hook.boundingBox.maxZ));
        double dx = shadowX - closestX;
        double dz = shadowZ - closestZ;
        return dx * dx + dz * dz;
    }

    private static void catchFish(
            EntityPlayer player,
            Session session,
            SpotTarget target,
            HookState hookState
    ) {
        if (target == null || target.session == null || target.spot == null || hookState == null) {
            return;
        }

        hookState.alignmentTicks = 0;
        EntityFishHook caughtHook = hookState.hook;
        double catchX = caughtHook.posX;
        double catchY = caughtHook.posY;
        double catchZ = caughtHook.posZ;
        retractHook(player, session, hookState);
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

        int rewardRolls = FishingEventRules.getLootRollCount(
                session.eventMask,
                random,
                session.sunEventTexture,
                session.moonEventTexture
        );
        ArrayList<ItemStack> displayRewards = new ArrayList<ItemStack>(rewardRolls);
        // One slot per roll at most; parallel arrays avoid boxing the counts.
        String[] entityNames = new String[rewardRolls];
        int[] entityCounts = new int[rewardRolls];
        int entityRows = 0;
        for (int roll = 0; roll < rewardRolls; roll++) {
            FishingLootPools.RollResult result = rollReward(player, session, target.spot, random);
            // Entity rewards come out of the water along the item arc and are
            // named in the catch message.
            int spawned = result.spawnEntities(player, catchX, catchY, catchZ);
            if (spawned > 0) {
                entityNames[entityRows] = result.getEntityName();
                entityCounts[entityRows] = spawned;
                entityRows++;
            }
            ItemStack reward = result.getReward();
            if (reward == null) {
                continue;
            }

            ItemStack displayReward = reward.copy();
            spawnCaughtItem(player, reward, catchX, catchY, catchZ);
            displayRewards.add(displayReward);
        }
        if (!displayRewards.isEmpty() || entityRows > 0) {
            sendCatch(
                    player,
                    displayRewards.toArray(new ItemStack[displayRewards.size()]),
                    java.util.Arrays.copyOf(entityNames, entityRows),
                    java.util.Arrays.copyOf(entityCounts, entityRows)
            );
        }
        syncActiveState(player, session);
    }

    /**
     * Mirrors EntityFishHook.func_146034_e's vanilla reel-in arc. The reward
     * begins at the actual hook position, then the normal EntityItem pickup
     * path delivers it to the player instead of inserting it immediately.
     */
    private static void spawnCaughtItem(
            EntityPlayer player,
            ItemStack reward,
            double catchX,
            double catchY,
            double catchZ
    ) {
        if (player == null || player.worldObj == null || reward == null) {
            return;
        }

        double distanceX = player.posX - catchX;
        double distanceY = player.posY - catchY;
        double distanceZ = player.posZ - catchZ;
        double distance = MathHelper.sqrt_double(
                distanceX * distanceX + distanceY * distanceY + distanceZ * distanceZ
        );
        double motionX = distanceX * 0.1D;
        double motionY = distanceY * 0.1D + MathHelper.sqrt_double(distance) * 0.08D;
        double motionZ = distanceZ * 0.1D;
        // A configured count can exceed the item's stack limit (5 hearts that
        // stack to 1); spawn it as several valid stacks on the same arc.
        int maxStack = Math.max(1, reward.getMaxStackSize());
        while (reward.stackSize > 0) {
            ItemStack piece = reward.stackSize > maxStack ? reward.splitStack(maxStack) : reward;
            EntityItem item = new EntityItem(player.worldObj, catchX, catchY, catchZ, piece);
            item.motionX = motionX;
            item.motionY = motionY;
            item.motionZ = motionZ;
            player.worldObj.spawnEntityInWorld(item);
            if (piece == reward) {
                break;
            }
        }
    }

    private static FishingLootPools.RollResult rollReward(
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
                session.lastFishIndex,
                session.profile.getLootPoolId(),
                session.profile.getLootMode()
        );
        if (poolResult.isHandled()) {
            updateLastFishIndex(session, poolResult.getReward());
            return poolResult;
        }

        FishingRodCompatibility.RodProfile.LootMode lootMode = session.profile.getLootMode();
        if (lootMode == FishingRodCompatibility.RodProfile.LootMode.CATALOG) {
            // Catalog mode never consults the global Forge fishing table.
            return FishingLootPools.RollResult.item(chooseCatalogFish(session, random));
        }

        boolean rollForgeLoot = lootMode == FishingRodCompatibility.RodProfile.LootMode.FORGE
                || random.nextFloat() * 100.0F < ModConfig.fishingVanillaLootChancePercent;
        if (rollForgeLoot) {
            ItemStack vanillaReward = rollVanillaLoot(player, random);
            if (vanillaReward != null || lootMode == FishingRodCompatibility.RodProfile.LootMode.FORGE) {
                return FishingLootPools.RollResult.item(vanillaReward);
            }
        }

        return FishingLootPools.RollResult.item(chooseCatalogFish(session, random));
    }

    private static ItemStack chooseCatalogFish(Session session, Random random) {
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
        session.retryAt = owner.worldObj.getTotalWorldTime() + searchIntervalTicks();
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

    private static boolean pruneHooks(EntityPlayer player, Session session) {
        boolean changed = false;
        for (int index = session.hooks.size() - 1; index >= 0; index--) {
            HookState hookState = session.hooks.get(index);
            EntityFishHook hook = hookState == null ? null : hookState.hook;
            if (hook == null || hook.isDead || hook.worldObj != player.worldObj) {
                session.hooks.remove(index);
                changed = true;
            } else {
                hook.field_146044_a = 0;
                hook.field_146045_ax = 0;
            }
        }
        return synchronizePlayerFishEntity(player, session) || changed;
    }

    private static boolean synchronizePlayerFishEntity(EntityPlayer player, Session session) {
        EntityFishHook replacement = null;
        for (HookState hookState : session.hooks) {
            if (hookState != null && hookState.hook != null && !hookState.hook.isDead
                    && hookState.hook.worldObj == player.worldObj) {
                replacement = hookState.hook;
                break;
            }
        }
        EntityFishHook current = player.fishEntity;
        if (current != null && !current.isDead && current != replacement
                && current.field_146042_b == player && !containsHook(session, current)) {
            // A native cast can briefly arrive before its HookState is recorded.
            // Retract that orphan before replacing fishEntity, otherwise a
            // later rod can inherit the live vanilla entity.
            current.func_146034_e();
        }
        if (player.fishEntity == replacement) {
            return false;
        }
        player.fishEntity = replacement;
        return true;
    }

    private static boolean containsHook(Session session, EntityFishHook hook) {
        if (session == null || hook == null) {
            return false;
        }
        for (HookState hookState : session.hooks) {
            if (hookState != null && hookState.hook == hook) {
                return true;
            }
        }
        return false;
    }

    private static void syncActiveState(EntityPlayer player, Session session) {
        if (session.spots.length == 0) {
            sendInactive(player, session);
        } else {
            syncState(player, session);
        }
    }

    private static void retractHook(EntityPlayer player, Session session, HookState hookState) {
        if (hookState == null) {
            return;
        }

        EntityFishHook hook = hookState.hook;
        hookState.alignmentTicks = 0;
        if (hook != null) {
            hook.field_146044_a = 0;
            if (!hook.isDead) {
                // Use the vanilla retract path so an attached entity receives
                // the same pull impulse as a normal fishing rod.
                hook.func_146034_e();
            }
        }
        session.hooks.remove(hookState);
        synchronizePlayerFishEntity(player, session);
        player.swingItem();
    }

    private static final class CastState {
        private final int jellybeanCost;
        private boolean baitResolved;
        private boolean baitAvailable = true;

        private CastState(int jellybeanCost) {
            this.jellybeanCost = Math.max(0, jellybeanCost);
        }
    }

    private static final class HookState {
        private final EntityFishHook hook;
        private final CastState castState;
        private int alignmentTicks;

        private HookState(EntityFishHook hook, CastState castState) {
            this.hook = hook;
            this.castState = castState;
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

    private static long searchIntervalTicks() {
        return Math.max(1L, (long) ModConfig.fishingSearchIntervalTicks);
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

    private static boolean sameTexture(String first, String second) {
        return first == second || first != null && first.equals(second);
    }

    private static void syncState(EntityPlayer player, Session session) {
        broadcastState(
                player,
                true,
                session.seed,
                session.spots,
                session.searchRadius,
                session.hooks.size(),
                hasAttachedHook(session, player),
                session.profile.getHookTexture()
        );
        session.nextSharedSyncAt = player.worldObj.getTotalWorldTime() + SHARED_STATE_SYNC_INTERVAL_TICKS;
    }

    private static void sendInactive(EntityPlayer player, Session session) {
        broadcastState(
                player,
                false,
                0L,
                new FishingSpot[0],
                session == null ? ModConfig.fishingSearchRadius : session.searchRadius,
                session == null ? 0 : session.hooks.size(),
                hasAttachedHook(session, player),
                session == null ? "" : session.profile.getHookTexture()
        );
        if (session != null && player.worldObj != null) {
            session.nextSharedSyncAt = player.worldObj.getTotalWorldTime() + SHARED_STATE_SYNC_INTERVAL_TICKS;
        }
    }

    private static void sendRodProfile(EntityPlayer player, Session session) {
        if (session == null || session.profileSyncSent || RFNetwork.CH == null
                || !(player instanceof EntityPlayerMP)) {
            return;
        }
        FishingRodCompatibility.RodProfile profile = session.profile;
        ItemStack rodStack = session.getRodStack(player);
        if (rodStack == null || rodStack.getItem() == null) {
            return;
        }
        RFNetwork.CH.sendTo(
                new MsgFishingRodProfile(
                        FishingRodCompatibility.getItemId(rodStack.getItem()),
                        true,
                        ModConfig.fishingRequireJellybeans,
                        profile.getJellybeanCost(),
                        profile.getMinimumRange(),
                        profile.getMaximumRange(),
                        profile.getChargeTicks(),
                        profile.getSearchRadius(),
                        profile.getShadowCount(),
                        profile.getLootPoolId(),
                        profile.getMaximumHooks(),
                        profile.getMultiHookChargeThreshold(),
                        profile.getMultiHookJellybeanCost(),
                        profile.getSecondaryHookRangeReductionPercent(),
                        profile.getHookTexture()
                ),
                (EntityPlayerMP) player
        );
        session.profileSyncSent = true;
    }

    private static void syncUnsupportedRodProfile(EntityPlayer player, ItemStack held) {
        if (player == null || held == null || held.getItem() == null
                || RFNetwork.CH == null || !(player instanceof EntityPlayerMP)) {
            return;
        }
        net.minecraft.item.Item item = held.getItem();
        if (LAST_PROFILE_ITEMS.get(player) == item) {
            return;
        }
        RFNetwork.CH.sendTo(
                new MsgFishingRodProfile(
                        FishingRodCompatibility.getItemId(item),
                        false,
                        ModConfig.fishingRequireJellybeans,
                        0,
                        0.0F,
                        0.0F,
                        0,
                        0,
                        0,
                        FishingLootPools.STANDARD_POOL_ID,
                        1,
                        1.0F,
                        0,
                        0.0F,
                        ""
                ),
                (EntityPlayerMP) player
        );
        LAST_PROFILE_ITEMS.put(player, item);
    }

    private static void broadcastState(
            EntityPlayer owner,
            boolean active,
            long seed,
            FishingSpot[] spots,
            int configuredRadius,
            int activeHookCount,
            boolean attachedHook,
            String hookTexture
    ) {
        if (RFNetwork.CH == null || owner == null || owner.worldObj == null) {
            return;
        }

        int radius = Math.max(1, configuredRadius);
        double radiusSquared = (double) radius * radius;
        MsgFishingState message = new MsgFishingState(
                owner.getEntityId(),
                active,
                seed,
                radius,
                activeHookCount,
                attachedHook,
                hookTexture,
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

    private static void sendCatch(
            EntityPlayer player,
            ItemStack[] caughtStacks,
            String[] entityNames,
            int[] entityCounts
    ) {
        if (RFNetwork.CH != null && player instanceof EntityPlayerMP) {
            RFNetwork.CH.sendTo(
                    new MsgFishingCatch(caughtStacks, entityNames, entityCounts),
                    (EntityPlayerMP) player
            );
        }
    }

    private static void sendFishingNotice(EntityPlayer player, String translationKey) {
        if (RFNetwork.CH != null && player instanceof EntityPlayerMP) {
            RFNetwork.CH.sendTo(
                    new MsgFishingNotice(translationKey),
                    (EntityPlayerMP) player
            );
        }
    }

    private static final class PendingAction {
        private static final int CAST = 0;
        private static final int PULL = 1;
        private static final int RETRACT = 2;

        private final EntityPlayer player;
        private final int type;
        private final float charge;
        private final boolean guiOpen;

        private PendingAction(EntityPlayer player, int type, float charge, boolean guiOpen) {
            this.player = player;
            this.type = type;
            this.charge = charge;
            this.guiOpen = guiOpen;
        }

        private static PendingAction cast(EntityPlayer player, float charge) {
            return new PendingAction(player, CAST, charge, false);
        }

        private static PendingAction pull(EntityPlayer player, float charge) {
            return new PendingAction(player, PULL, charge, false);
        }

        private static PendingAction retract(EntityPlayer player, boolean guiOpen) {
            return new PendingAction(player, RETRACT, 0.0F, guiOpen);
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
        private final FishingRodCompatibility.RodProfile profile;
        private FishingSpot[] spots;
        private long retryAt;
        private int searchRadius;
        private int eventMask;
        private int shadowCount;
        private String sunEventTexture;
        private String moonEventTexture;
        private final net.minecraft.item.Item rodItem;
        private final boolean offhandRod;
        private boolean clientActive = true;
        private boolean profileSyncSent;
        private long nextSharedSyncAt = Long.MIN_VALUE;
        private final ArrayList<HookState> hooks = new ArrayList<HookState>(4);
        private int lastFishIndex = -1;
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
                int shadowCount,
                String sunEventTexture,
                String moonEventTexture,
                FishingRodCompatibility.RodProfile profile,
                net.minecraft.item.Item rodItem,
                boolean offhandRod
        ) {
            this.dimensionId = dimensionId;
            this.centerX = centerX;
            this.centerZ = centerZ;
            this.seed = seed;
            this.profile = profile;
            this.spots = spots;
            this.retryAt = retryAt;
            this.searchRadius = searchRadius;
            this.eventMask = eventMask;
            this.shadowCount = shadowCount;
            this.sunEventTexture = sunEventTexture;
            this.moonEventTexture = moonEventTexture;
            this.rodItem = rodItem;
            this.offhandRod = offhandRod;
        }

        private ItemStack getRodStack(EntityPlayer player) {
            if (player == null || this.rodItem == null) {
                return null;
            }

            ItemStack bound = this.offhandRod
                    ? BackhandCompat.getOffhandItem(player)
                    : BackhandCompat.getMainhandItem(player);
            if (bound != null && bound.getItem() == this.rodItem) {
                return bound;
            }

            // During Backhand's right-click swap getHeldItem() is the reliable
            // live reference even before its hand flags are restored.
            ItemStack current = player.getHeldItem();
            if (current != null && current.getItem() == this.rodItem) {
                return current;
            }

            // Backhand can expose neither its bound hand nor getHeldItem for a
            // brief part of a swap.  Confirm the same rod in the other logical
            // hand before treating that transient view as an unequip.
            ItemStack mainhand = BackhandCompat.getMainhandItem(player);
            if (mainhand != null && mainhand.getItem() == this.rodItem) {
                return mainhand;
            }
            ItemStack offhand = BackhandCompat.getOffhandItem(player);
            return offhand != null && offhand.getItem() == this.rodItem ? offhand : null;
        }

        private boolean usesOffhandRod() {
            return this.offhandRod;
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
