package terraWorld.terraArts.Utils;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.ConfiguredPotionEffectHelper;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.block.material.Material;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import terraWorld.terraArts.Common.Inventory.AccessoryLoadout;
import terraWorld.terraArts.Common.Inventory.IArtifactInventoryHolder;
import terraWorld.terraArts.Common.Inventory.InventoryArtifacts;
import terraWorld.terraArts.Common.Inventory.TAPlayerState;
import net.nmccoy.legendgear.PlayerStarstatsExtension;

public final class TAUtils {
    /** Persisted compound holding only Sun Stone absorption ownership. */
    private static final String STATE_NBT = "RiftFluxTerraArtsState";
    private static final String ACCESSORY_ABSORPTION = "AccessoryAbsorption";
    private static final String ACCESSORY_ABSORPTION_ACTIVE = "AccessoryAbsorptionActive";
    private static final float LEGEND_GEAR_MAX_MANA_FATIGUE = 20.0F;
    private static final float ANKH_MANA_EPSILON = 0.0001F;
    /** Vanilla 1.7.10 jump impulse. Flight must reach this velocity even when reactivated during a fall. */
    private static final double VANILLA_JUMP_MOTION = 0.42D;
    private static final UUID SPEED_UUID = UUID.fromString("cb3f55a3-645c-4f38-c497-9c13a3300013");
    private static final UUID KNOCKBACK_UUID = UUID.fromString("cb3f55a3-645c-4f38-c497-9c13a3300016");
    private static final UUID AGLET_UUID = UUID.fromString("cb3f55a3-645c-4f38-c497-9c13a3300010");
    private static final UUID WIND_BRACER_UUID = UUID.fromString("cb3f55a3-645c-4f38-c497-9c13a3300015");
    private static final UUID ICE_SKATES_SPEED_UUID = UUID.fromString("cb3f55a3-645c-4f38-c497-9c13a3300011");
    private static final UUID FLUFFY_SPEED_UUID = UUID.fromString("cb3f55a3-645c-4f38-c497-9c13a3300014");
    private static final UUID FLIPPERS_SPEED_UUID = UUID.fromString("cb3f55a3-645c-4f38-c497-9c13a3300017");
    private static final UUID JELLYFISH_SPEED_UUID = UUID.fromString("cb3f55a3-645c-4f38-c497-9c13a3300018");
    private static final UUID DIVING_SPEED_UUID = UUID.fromString("cb3f55a3-645c-4f38-c497-9c13a3300019");
    private static final UUID ARCTIC_SPEED_UUID = UUID.fromString("cb3f55a3-645c-4f38-c497-9c13a330001a");
    private static final UUID LEGACY_SHIELD_UUID = UUID.fromString("cb3f55a3-645c-4f38-c497-9c13a3300012");
    private static final UUID STONE_STRENGTH_UUID = UUID.fromString("cb3f55a3-645c-4f38-c497-9c13a330001b");
    private static final float SUN_STONE_ABSORPTION = 4.0F;
    private static final long STONE_EFFECTS = AccessoryLoadout.SUN_STONE | AccessoryLoadout.MOON_STONE
            | AccessoryLoadout.CELESTIAL_STONE;
    /** Vanilla negative potion identities. IDs alone are not sufficient because mods can reuse them. */
    private static final Potion[] VANILLA_NEGATIVE_POTIONS = new Potion[]{
            Potion.moveSlowdown,
            Potion.digSlowdown,
            Potion.harm,
            Potion.confusion,
            Potion.blindness,
            Potion.hunger,
            Potion.weakness,
            Potion.poison,
            Potion.wither
    };
    private static final ConcurrentLinkedQueue<Runnable> SERVER_ACTIONS = new ConcurrentLinkedQueue<Runnable>();
    public static InventoryArtifacts clientInventory;

    private TAUtils() { }

    public static InventoryArtifacts getInventory(EntityPlayer player) {
        if (player.worldObj.isRemote) {
            if (clientInventory == null || !clientInventory.belongsTo(player)) {
                clientInventory = new InventoryArtifacts(player);
            }
            return clientInventory;
        }
        // A field on the player object: respawn/dimension clones are new
        // objects and therefore start with a fresh cache.
        IArtifactInventoryHolder holder = (IArtifactInventoryHolder) player;
        InventoryArtifacts inventory = holder.riftflux$getArtifactInventory();
        if (inventory == null) {
            inventory = new InventoryArtifacts(player);
            holder.riftflux$setArtifactInventory(inventory);
        }
        return inventory;
    }

    /**
     * False for remote players in a client world.  The client caches only the
     * local player's loadout, so querying another player would evict and
     * rebuild it; render/collision/potion hooks that run for every player
     * check this first.
     */
    public static boolean hasTrackedInventory(EntityPlayer player) {
        if (!player.worldObj.isRemote) return true;
        return clientInventory != null && clientInventory.belongsTo(player);
    }

    /** Runtime state of the player's cached accessory inventory. */
    public static TAPlayerState state(EntityPlayer player) {
        return getInventory(player).state();
    }

    public static void removeInventory(EntityPlayer player) {
        if (player.worldObj.isRemote) {
            if (clientInventory != null && clientInventory.belongsTo(player)) {
                clearAccessoryEffects(player, clientInventory.state());
                clientInventory = null;
            }
            return;
        }
        IArtifactInventoryHolder holder = (IArtifactInventoryHolder) player;
        InventoryArtifacts inventory = holder.riftflux$getArtifactInventory();
        if (inventory != null) {
            clearAccessoryEffects(player, inventory.state());
            holder.riftflux$setArtifactInventory(null);
        }
    }

    public static InventoryArtifacts reloadInventory(EntityPlayer player) {
        removeInventory(player);
        return getInventory(player);
    }

    public static void clearClientInventory() {
        clientInventory = null;
    }

    /** Mark the cached loadout stale after Baubles changes a TerraArts slot. */
    public static void invalidateInventory(EntityPlayer player) {
        if (player == null || player.worldObj == null) return;
        InventoryArtifacts inventory = getInventory(player);
        inventory.invalidate();
        clearAccessoryEffects(player, inventory.state());
    }

    public static void enqueueServerAction(Runnable action) {
        if (action != null) SERVER_ACTIONS.offer(action);
    }

    public static void drainServerActions() {
        Runnable action;
        while ((action = SERVER_ACTIONS.poll()) != null) action.run();
    }

    public static void resetGroundState(EntityPlayer player, InventoryArtifacts inventory) {
        TAPlayerState state = inventory.state();
        state.doubleJumpUsed = false;
        state.doubleJumpFallProtection = false;
        state.flightTicks = maxFlightTicks(inventory.getLoadout());
    }

    public static boolean performDoubleJump(EntityPlayer player) {
        if (player.onGround || player.isInWater() || player.isOnLadder()) return false;
        InventoryArtifacts inventory = getInventory(player);
        TAPlayerState state = inventory.state();
        if (state.doubleJumpUsed) return false;

        float velocity = 0.0F;
        AccessoryLoadout loadout = inventory.getLoadout();
        if (loadout.has(AccessoryLoadout.SANDSTORM_JUMP)) {
            velocity = ModConfig.terraArtsSandstormDoubleJumpVelocity;
        } else if (loadout.has(AccessoryLoadout.BLIZZARD_JUMP)) {
            velocity = ModConfig.terraArtsBlizzardDoubleJumpVelocity;
        } else if (loadout.has(AccessoryLoadout.CLOUD_JUMP)) {
            velocity = ModConfig.terraArtsCloudDoubleJumpVelocity;
        }
        if (velocity <= 0.0F) return false;
        if (loadout.has(AccessoryLoadout.BALLOON)) velocity += ModConfig.terraArtsBalloonJumpBoost;

        // Player movement is client-authoritative.  The client applies the
        // impulse locally before notifying the server; the server only records
        // the jump state.  Echoing the server's motion back with S12 replaced
        // the client's horizontal momentum with the server's stale motion.
        if (player.worldObj.isRemote) {
            player.motionY = velocity;
            if (player.isPotionActive(Potion.jump)) {
                player.motionY += (player.getActivePotionEffect(Potion.jump).getAmplifier() + 1) * 0.1F;
            }
            if (player.isSprinting()) {
                float yaw = player.rotationYaw * ((float) Math.PI / 180.0F);
                player.motionX -= MathHelper.sin(yaw) * 0.2F;
                player.motionZ += MathHelper.cos(yaw) * 0.2F;
            }
            player.isAirBorne = true;
        }
        player.fallDistance = 0.0F;
        state.doubleJumpUsed = true;
        // The jump starts a fresh fall arc.  Consume this at the landing event
        // so stale fall distance from before the jump cannot become damage.
        state.doubleJumpFallProtection = true;
        return true;
    }

    /**
     * Returns and clears the one landing grace created by a successful double
     * jump.  Fall handling is event-driven; no per-tick cleanup is required.
     */
    public static boolean consumeDoubleJumpFallProtection(EntityPlayer player) {
        if (player == null || player.worldObj == null) return false;
        TAPlayerState state = state(player);
        if (!state.doubleJumpFallProtection) return false;
        state.doubleJumpFallProtection = false;
        return true;
    }

    public static boolean applyHeldFlight(EntityPlayer player) {
        InventoryArtifacts inventory = getInventory(player);
        if (player.onGround) {
            resetGroundState(player, inventory);
            return false;
        }
        AccessoryLoadout loadout = inventory.getLoadout();
        int max = maxFlightTicks(loadout);
        if (max <= 0) return false;
        TAPlayerState state = inventory.state();
        int remaining = Math.min(max, state.flightTicks);
        if (remaining <= 0) {
            if (loadout.has(AccessoryLoadout.WINGS) && player.motionY < -0.2D) player.motionY = -0.2D;
            return false;
        }
        // Flight input is an active lift command, not just an acceleration
        // added to the current velocity.  Adding a small value to a negative
        // motionY only brakes a fall.  A reactivation must have the same
        // upward impulse as a ground jump, then retain the configured lift.
        player.motionY = Math.max(VANILLA_JUMP_MOTION,
                Math.max(0.0D, player.motionY) + ModConfig.terraArtsFlightAcceleration);
        if (player.moveForward != 0.0F || player.moveStrafing != 0.0F) {
            player.moveFlying(player.moveStrafing, player.moveForward, ModConfig.terraArtsFlightAirControl);
        }
        player.fallDistance = 0.0F;
        state.flightTicks = remaining - 1;
        return true;
    }

    public static void applyBalloonJump(EntityPlayer player) {
        if (hasBalloon(player)) player.motionY += ModConfig.terraArtsBalloonJumpBoost;
    }

    public static boolean hasBalloon(EntityPlayer player) {
        return getInventory(player).getLoadout().has(AccessoryLoadout.BALLOON);
    }

    public static boolean usesRocketFlight(EntityPlayer player) {
        return getInventory(player).getLoadout().has(AccessoryLoadout.ROCKET_FLIGHT);
    }

    public static boolean usesSoftRocketFlight(EntityPlayer player) {
        return getInventory(player).getLoadout().has(AccessoryLoadout.SOFT_ROCKET_FLIGHT);
    }

    public static boolean usesWings(EntityPlayer player) {
        return getInventory(player).getLoadout().has(AccessoryLoadout.WINGS);
    }

    public static int getDoubleJumpStyle(EntityPlayer player) {
        AccessoryLoadout loadout = getInventory(player).getLoadout();
        if (loadout.has(AccessoryLoadout.SANDSTORM_JUMP)) return 1;
        if (loadout.has(AccessoryLoadout.BLIZZARD_JUMP)) return 2;
        if (loadout.has(AccessoryLoadout.CLOUD_JUMP)) return 3;
        return 0;
    }

    /** Caller has already checked HERMES_SPEED. */
    public static void updateHermesSpeed(EntityPlayer player, InventoryArtifacts inventory) {
        TAPlayerState state = inventory.state();
        int sprint = player.isSprinting() ? state.sprintTicks + 1 : 0;
        boolean wasCharged = state.sprintTicks > ModConfig.terraArtsHermesChargeTicks;
        state.sprintTicks = sprint;
        boolean charged = sprint > ModConfig.terraArtsHermesChargeTicks;
        // Touch the attribute only on a charge transition.
        if (charged != wasCharged) {
            setModifier(player.getEntityAttribute(SharedMonsterAttributes.movementSpeed), SPEED_UUID,
                    "TerraArts boots", ModConfig.terraArtsHermesSpeedMultiplier, charged, 2);
        }
    }

    public static boolean isHermesCharged(EntityPlayer player) {
        InventoryArtifacts inventory = getInventory(player);
        return inventory.getLoadout().has(AccessoryLoadout.HERMES_SPEED)
                && inventory.state().sprintTicks > ModConfig.terraArtsHermesChargeTicks;
    }

    /**
     * Updates the Ankh protection latch before the player's potion tick.  The
     * potion effect itself is deliberately left in the active-effects map so
     * vanilla can decrement and synchronise its duration normally; the early
     * potion mixins derive the live equipment/mana decision to suppress its
     * behaviour.
     */
    public static void updateAnkhProtection(EntityPlayer player, InventoryArtifacts inventory) {
        updateAnkhProtection(player, inventory, false);
    }

    /**
     * Charges the Ankh after the normal living-update/mana-regeneration pass.
     * Keeping the debit at END makes the configured cost real instead of
     * letting LegendGear's same-tick recharge silently cancel it.
     */
    public static void drainAnkhProtectionMana(EntityPlayer player, InventoryArtifacts inventory) {
        updateAnkhProtection(player, inventory, true);
    }

    /**
     * True while an Ankh is actively suppressing a potion and therefore
     * charging LegendGear mana this tick.  LegendGear uses this boundary to
     * pause its passive recharge; otherwise its normal recharge rate can
     * exceed the Ankh fee and make protection effectively free.
     */
    public static boolean isAnkhManaDrainActive(EntityPlayer player) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote
                || !ModConfig.enableTerraArtsModule) return false;
        InventoryArtifacts inventory = getInventory(player);
        AccessoryLoadout loadout = inventory.getLoadout();
        if (!loadout.has(AccessoryLoadout.ANKH_CLEANSE)) return false;
        return isAnkhManaLimited(player)
                && hasAnkhBlockedPotion(player, loadout)
                && ankhCanBlock(player, inventory.state());
    }

    /** Reconcile the latch immediately after Baubles reports an equipment change. */
    private static void onAnkhLoadoutChanged(EntityPlayer player, InventoryArtifacts inventory) {
        updateAnkhProtection(player, inventory, false);
        // A newly equipped Ankh can replace modifiers that were installed by
        // Potion#onNewPotionEffect before this loadout was observed.  Removal
        // is handled by clearAccessoryEffects(), which restores modifiers
        // only when the old latch was active.
        if (inventory.getLoadout().has(AccessoryLoadout.ANKH_CLEANSE)) {
            reconcileAnkhAttributes(player);
        }
    }

    /**
     * Every Ankh (Charm or Shield) is paid for with LegendGear mana while it
     * suppresses an effect.  The Charm blocks its configurable set, the Shield
     * the fixed vanilla set; both share one mana latch.
     */
    private static void updateAnkhProtection(EntityPlayer player, InventoryArtifacts inventory,
                                             boolean drainMana) {
        if (player.worldObj == null || player.worldObj.isRemote) return;
        AccessoryLoadout loadout = inventory.getLoadout();
        TAPlayerState state = inventory.state();
        if (!loadout.has(AccessoryLoadout.ANKH_CLEANSE)) {
            state.ankhBlocking = false;
            return;
        }

        boolean wasBlocking = state.ankhBlocking;
        boolean hasPotion = hasAnkhBlockedPotion(player, loadout);

        if (isAnkhManaLimited(player)) {
            PlayerStarstatsExtension mana = PlayerStarstatsExtension.get(player);
            float available = availableMana(mana);

            // A depleted Ankh is latched off until the entire LegendGear pool
            // has recharged; partial regeneration must not reactivate it.
            if (state.ankhManaDepleted) {
                if (available + ANKH_MANA_EPSILON >= LEGEND_GEAR_MAX_MANA_FATIGUE) {
                    state.ankhManaDepleted = false;
                }
            } else if (available <= ANKH_MANA_EPSILON) {
                state.ankhManaDepleted = true;
            }

            if (drainMana && hasPotion && !state.ankhManaDepleted) {
                float amount = Math.min(ModConfig.terraArtsAnkhManaDrainPerTick, available);
                if (amount > ANKH_MANA_EPSILON) {
                    // Charge only what is available.  Calling expendMana here
                    // could damage an exhausted player; Ankh upkeep must
                    // never turn into direct damage.
                    mana.adjustManaFatigue(amount);
                    if (availableMana(mana) <= ANKH_MANA_EPSILON) state.ankhManaDepleted = true;
                }
            }
        }

        boolean shouldBlock = hasPotion && ankhCanBlock(player, state);
        state.ankhBlocking = shouldBlock;
        if (wasBlocking != shouldBlock) reconcileAnkhAttributes(player);
    }

    private static float availableMana(PlayerStarstatsExtension mana) {
        if (mana == null) return 0.0F;
        float available = LEGEND_GEAR_MAX_MANA_FATIGUE - mana.getMana();
        if (Float.isNaN(available) || available <= 0.0F) return 0.0F;
        return Math.min(LEGEND_GEAR_MAX_MANA_FATIGUE, available);
    }

    private static Potion potionForId(int id) {
        return id >= 0 && id < Potion.potionTypes.length ? Potion.potionTypes[id] : null;
    }

    private static boolean hasAnkhBlockedPotion(EntityPlayer player, AccessoryLoadout loadout) {
        Collection<?> effects = player.getActivePotionEffects();
        // Usual case: no effects at all; skip creating an iterator.
        if (effects.isEmpty()) return false;
        for (Object value : effects) {
            if (isBlockedBySet(loadout, potionForId(((PotionEffect) value).getPotionID()))) return true;
        }
        return false;
    }

    /** True when an equipped Ankh variant's potion set contains this potion. */
    private static boolean isBlockedBySet(AccessoryLoadout loadout, Potion potion) {
        if (potion == null) return false;
        return loadout.has(AccessoryLoadout.ANKH_SHIELD) && isVanillaNegativePotion(potion)
                || loadout.has(AccessoryLoadout.ANKH_CHARM) && isAnkhCharmPotionBlocked(potion);
    }

    private static boolean isVanillaNegativePotion(Potion potion) {
        if (potion == null) return false;
        boolean[] table = ankhTables().shield;
        return potion.id >= 0 && potion.id < table.length && table[potion.id];
    }

    /** True when the Ankh Charm's configured set contains this potion. */
    private static boolean isAnkhCharmPotionBlocked(Potion potion) {
        if (potion == null) return false;
        boolean[] table = ankhTables().charm;
        return potion.id >= 0 && potion.id < table.length && table[potion.id];
    }

    /** True when either Ankh variant could ever suppress this potion. */
    public static boolean isAnkhPotionBlocked(Potion potion) {
        if (potion == null) return false;
        boolean[] table = ankhTables().any;
        return potion.id >= 0 && potion.id < table.length && table[potion.id];
    }

    /**
     * Potion-id lookup tables, rebuilt only when the config arrays are
     * replaced.  isPotionActive reaches these for every player potion check,
     * so the hot path is one volatile read and an array index: no lock, no
     * hashing, no identity loop.  Built whole and published by a single
     * volatile write, so the server and client threads never see a partial
     * table.
     */
    private static final class AnkhTables {
        final String[] whitelistSource;
        final String[] blacklistSource;
        final boolean[] shield;
        final boolean[] charm;
        final boolean[] any;

        AnkhTables(String[] whitelistSource, String[] blacklistSource) {
            this.whitelistSource = whitelistSource;
            this.blacklistSource = blacklistSource;
            int size = Potion.potionTypes.length;
            shield = new boolean[size];
            charm = new boolean[size];
            any = new boolean[size];
            IntOpenHashSet whitelist = new IntOpenHashSet();
            IntOpenHashSet blacklist = new IntOpenHashSet();
            parseAnkhPotionEntries(whitelistSource, whitelist);
            parseAnkhPotionEntries(blacklistSource, blacklist);
            for (Potion vanilla : VANILLA_NEGATIVE_POTIONS) shield[vanilla.id] = true;
            for (int id = 0; id < size; id++) {
                // The Charm default is an explicit identity set, not
                // Potion#isBadEffect: that flag is client annotated in 1.7.10
                // and mods mark custom effects inconsistently.  A whitelist
                // entry opts a mod potion in; the blacklist overrides both.
                charm[id] = !blacklist.contains(id) && (whitelist.contains(id) || shield[id]);
                any[id] = shield[id] || charm[id];
            }
        }
    }

    private static volatile AnkhTables ankhTables;

    private static AnkhTables ankhTables() {
        AnkhTables tables = ankhTables;
        String[] whitelist = ModConfig.terraArtsAnkhPotionWhitelist;
        String[] blacklist = ModConfig.terraArtsAnkhPotionBlacklist;
        if (tables == null || tables.whitelistSource != whitelist || tables.blacklistSource != blacklist
                || tables.any.length != Potion.potionTypes.length) {
            tables = new AnkhTables(whitelist, blacklist);
            ankhTables = tables;
        }
        return tables;
    }

    /** Creative players are exempt, matching LegendGear's own expendMana. */
    private static boolean isAnkhManaLimited(EntityPlayer player) {
        return ModConfig.enableLegendGearModule
                && ModConfig.terraArtsAnkhManaDrainPerTick > ANKH_MANA_EPSILON
                && !player.capabilities.isCreativeMode;
    }

    /**
     * Returns whether an Ankh can currently suppress an effect.  This is
     * derived from the live mana value rather than only the tick latch, so a
     * potion applied between player ticks is protected immediately and a
     * depleted Ankh cannot leak one tick of attributes.
     */
    private static boolean ankhCanBlock(EntityPlayer player, TAPlayerState state) {
        if (!isAnkhManaLimited(player)) return true;
        float available = availableMana(PlayerStarstatsExtension.get(player));
        if (state.ankhManaDepleted) {
            return available + ANKH_MANA_EPSILON >= LEGEND_GEAR_MAX_MANA_FATIGUE;
        }
        return available > ANKH_MANA_EPSILON;
    }

    /** Used by the PotionEffect and EntityLivingBase mixins. */
    public static boolean shouldSuppressPotionEffect(EntityLivingBase entity, PotionEffect effect) {
        if (effect == null) return false;
        return shouldSuppressPotionAttributes(entity, potionForId(effect.getPotionID()));
    }

    /**
     * Called from EntityLivingBase#isPotionActive for every living entity, so
     * the cheapest decisive checks run first: entity type, then the static
     * potion sets, and only then the per-player inventory lookup.
     */
    public static boolean shouldSuppressPotionAttributes(EntityLivingBase entity, Potion potion) {
        if (!(entity instanceof EntityPlayer) || potion == null || entity.worldObj == null
                || !isAnkhPotionBlocked(potion)) return false;
        EntityPlayer player = (EntityPlayer) entity;
        if (!hasTrackedInventory(player)) return false;
        InventoryArtifacts inventory = getInventory(player);
        AccessoryLoadout loadout = inventory.getLoadout();
        return loadout.has(AccessoryLoadout.ANKH_CLEANSE)
                && isBlockedBySet(loadout, potion)
                && ankhCanBlock(player, inventory.state());
    }

    private static void reconcileAnkhAttributes(EntityPlayer player) {
        if (player.worldObj == null || player.worldObj.isRemote) return;
        for (Object value : player.getActivePotionEffects()) {
            PotionEffect effect = (PotionEffect) value;
            Potion potion = potionForId(effect.getPotionID());
            if (!isAnkhPotionBlocked(potion)) continue;
            if (shouldSuppressPotionAttributes(player, potion)) {
                potion.removeAttributesModifiersFromEntity(player, player.getAttributeMap(), effect.getAmplifier());
            } else {
                potion.applyAttributesModifiersToEntity(player, player.getAttributeMap(), effect.getAmplifier());
            }
        }
    }

    private static void parseAnkhPotionEntries(String[] entries, IntOpenHashSet output) {
        if (entries == null) return;
        for (String entry : entries) {
            if (entry == null) continue;
            String[] tokens = entry.trim().split("[,;\\s]+");
            for (String token : tokens) {
                if (token == null || token.isEmpty()) continue;
                int id = ConfiguredPotionEffectHelper.parsePotionId(token);
                // Accept the common namespace:name spelling as well as the
                // unlocalised Potion name understood by the helper.
                if (id < 0) {
                    int colon = token.indexOf(':');
                    if (colon >= 0 && colon + 1 < token.length()) {
                        id = ConfiguredPotionEffectHelper.parsePotionId(token.substring(colon + 1));
                    }
                }
                if (id >= 0 && id < Potion.potionTypes.length && Potion.potionTypes[id] != null) {
                    output.add(id);
                }
            }
        }
    }

    /**
     * Applies TerraArts' passive combat effects as additive player state.  The
     * attack modifier is separate from the potion UUID, and absorption is
     * tracked as only the hearts supplied by the Sun Stone so external
     * absorption is never removed when the accessory changes.
     */
    public static void updateInnateEffects(EntityPlayer player, InventoryArtifacts inventory) {
        // Server-authoritative: the client's World#isDaytime() reads a skylight
        // value only the server updates, so a client evaluation treated night
        // as day and granted local Sun Stone hearts on re-equip.  Absorption
        // and attack damage reach the client through vanilla synchronisation.
        if (player.worldObj == null || player.worldObj.isRemote) return;
        AccessoryLoadout loadout = inventory.getLoadout();
        // No stone equipped: clearAccessoryEffects already removed both effects.
        if ((loadout.effects() & STONE_EFFECTS) == 0L) return;

        boolean day = player.worldObj.isDaytime();
        boolean stoneStrength = loadout.has(AccessoryLoadout.CELESTIAL_STONE)
                || day && loadout.has(AccessoryLoadout.SUN_STONE)
                || !day && loadout.has(AccessoryLoadout.MOON_STONE);
        IAttributeInstance attackDamage = player.getEntityAttribute(SharedMonsterAttributes.attackDamage);
        setModifier(attackDamage, STONE_STRENGTH_UUID, "TerraArts stone strength", 1.3D, stoneStrength, 2);

        updateAccessoryAbsorption(player, inventory.state(), day && loadout.has(AccessoryLoadout.SUN_STONE));
    }

    /** True while a water-only TerraArts night-vision accessory is equipped. */
    public static boolean hasInnateNightVision(EntityPlayer player) {
        if (player == null || player.worldObj == null || !hasTrackedInventory(player)) return false;
        return getInventory(player).getLoadout().has(AccessoryLoadout.NIGHT_VISION)
                && player.isInsideOfMaterial(Material.water);
    }

    /** True while a rechargeable lava accessory is actively protecting the player. */
    public static boolean hasInnateFireResistance(EntityPlayer player) {
        if (player == null || player.worldObj == null) return false;
        InventoryArtifacts inventory = getInventory(player);
        AccessoryLoadout loadout = inventory.getLoadout();
        if (!loadout.has(AccessoryLoadout.LAVA_CHARM) && !loadout.has(AccessoryLoadout.LAVA_WALK)) return false;
        int ticks = inventory.state().lavaTicks;
        return (ticks == TAPlayerState.FULL || ticks > 0)
                && (player.handleLavaMovement() || player.isBurning());
    }

    /** True while an obsidian accessory grants immunity to fire blocks and burning. */
    public static boolean hasFireBlockImmunity(EntityPlayer player) {
        return getInventory(player).getLoadout().has(AccessoryLoadout.FIRE_CLEANSE);
    }

    /** True while a shield accessory grants knockback immunity. */
    public static boolean hasKnockbackImmunity(EntityPlayer player) {
        return getInventory(player).getLoadout().has(AccessoryLoadout.KNOCKBACK);
    }

    private static void loadAbsorption(EntityPlayer player, TAPlayerState state) {
        if (state.absorptionLoaded) return;
        state.absorptionLoaded = true;
        NBTTagCompound data = player.getEntityData();
        if (!data.hasKey(STATE_NBT, 10)) return;
        NBTTagCompound saved = data.getCompoundTag(STATE_NBT);
        state.absorptionOwned = Math.max(0.0F, saved.getFloat(ACCESSORY_ABSORPTION));
        state.absorptionActive = saved.getBoolean(ACCESSORY_ABSORPTION_ACTIVE);
    }

    /** Written only on transitions so ownership survives a relog. */
    private static void saveAbsorption(EntityPlayer player, TAPlayerState state) {
        NBTTagCompound data = player.getEntityData();
        if (!data.hasKey(STATE_NBT, 10)) {
            if (state.absorptionOwned <= 0.0F && !state.absorptionActive) return;
            data.setTag(STATE_NBT, new NBTTagCompound());
        }
        NBTTagCompound saved = data.getCompoundTag(STATE_NBT);
        saved.setFloat(ACCESSORY_ABSORPTION, state.absorptionOwned);
        saved.setBoolean(ACCESSORY_ABSORPTION_ACTIVE, state.absorptionActive);
    }

    private static void updateAccessoryAbsorption(EntityPlayer player, TAPlayerState state, boolean active) {
        loadAbsorption(player, state);
        if (active == state.absorptionActive) return;
        float current = Math.max(0.0F, player.getAbsorptionAmount());
        // Damage may have consumed some of the owned hearts since they were added.
        float owned = Math.min(state.absorptionOwned, current);
        if (active) {
            current += SUN_STONE_ABSORPTION;
            owned += SUN_STONE_ABSORPTION;
        } else {
            current -= owned;
            owned = 0.0F;
        }
        state.absorptionActive = active;
        state.absorptionOwned = owned;
        player.setAbsorptionAmount(current);
        saveAbsorption(player, state);
    }

    private static void removeAccessoryAbsorption(EntityPlayer player, TAPlayerState state) {
        if (player.worldObj == null || player.worldObj.isRemote) return;
        loadAbsorption(player, state);
        if (state.absorptionOwned <= 0.0F && !state.absorptionActive) return;
        float current = Math.max(0.0F, player.getAbsorptionAmount());
        player.setAbsorptionAmount(current - Math.min(state.absorptionOwned, current));
        state.absorptionOwned = 0.0F;
        state.absorptionActive = false;
        saveAbsorption(player, state);
    }

    public static void onInventoryChanged(EntityPlayer player, InventoryArtifacts inventory) {
        AccessoryLoadout loadout = inventory.getLoadout();
        TAPlayerState state = inventory.state();
        clearAccessoryEffects(player, state);
        IAttributeInstance movementSpeed = player.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
        setModifier(movementSpeed, AGLET_UUID, "TerraArts aglet", 0.05D, loadout.has(AccessoryLoadout.AGLET), 2);
        setModifier(movementSpeed, WIND_BRACER_UUID, "TerraArts wind bracer", 0.3D,
                loadout.has(AccessoryLoadout.WIND_BRACER), 2);
        setModifier(player.getEntityAttribute(SharedMonsterAttributes.knockbackResistance), KNOCKBACK_UUID,
                "TerraArts shield", 1.0D, loadout.has(AccessoryLoadout.KNOCKBACK), 0);
        updateInnateEffects(player, inventory);
        onAnkhLoadoutChanged(player, inventory);
        state.flightTicks = maxFlightTicks(loadout);
    }

    private static void clearAccessoryEffects(EntityPlayer player, TAPlayerState state) {
        if (player == null) return;
        boolean wasAnkhBlocking = state.ankhBlocking;
        IAttributeInstance movementSpeed = player.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
        removeLegacyMovementModifiers(movementSpeed);
        removeModifier(movementSpeed, SPEED_UUID);
        removeModifier(movementSpeed, AGLET_UUID);
        removeModifier(movementSpeed, WIND_BRACER_UUID);
        removeModifier(movementSpeed, ICE_SKATES_SPEED_UUID);
        removeModifier(movementSpeed, FLUFFY_SPEED_UUID);
        removeModifier(movementSpeed, FLIPPERS_SPEED_UUID);
        removeModifier(movementSpeed, JELLYFISH_SPEED_UUID);
        removeModifier(movementSpeed, DIVING_SPEED_UUID);
        removeModifier(movementSpeed, ARCTIC_SPEED_UUID);

        IAttributeInstance knockback = player.getEntityAttribute(SharedMonsterAttributes.knockbackResistance);
        removeModifier(knockback, KNOCKBACK_UUID);
        removeModifier(knockback, LEGACY_SHIELD_UUID);

        IAttributeInstance attackDamage = player.getEntityAttribute(SharedMonsterAttributes.attackDamage);
        removeModifier(attackDamage, STONE_STRENGTH_UUID);
        removeAccessoryAbsorption(player, state);

        state.sprintTicks = 0;
        state.flightTicks = 0;
        state.doubleJumpUsed = false;
        state.doubleJumpFallProtection = false;
        state.ankhBlocking = false;
        state.lavaTicks = TAPlayerState.FULL;
        if (wasAnkhBlocking) restoreAnkhAttributes(player);
    }

    /** Restore modifiers that were removed by an Ankh before its loadout is rebuilt. */
    private static void restoreAnkhAttributes(EntityPlayer player) {
        if (player.worldObj == null || player.worldObj.isRemote) return;
        for (Object value : player.getActivePotionEffects()) {
            PotionEffect effect = (PotionEffect) value;
            Potion potion = potionForId(effect.getPotionID());
            if (isAnkhPotionBlocked(potion)) {
                potion.applyAttributesModifiersToEntity(player, player.getAttributeMap(), effect.getAmplifier());
            }
        }
    }

    private static void removeModifier(IAttributeInstance attribute, UUID id) {
        AttributeModifier current = attribute.getModifier(id);
        if (current != null) attribute.removeModifier(current);
    }

    private static void removeLegacyMovementModifiers(IAttributeInstance attribute) {
        Collection<AttributeModifier> modifiers = attribute.func_111122_c();
        ArrayList<AttributeModifier> stale = null;
        for (AttributeModifier modifier : modifiers) {
            if ("movementSpeedTerraArts".equals(modifier.getName())) {
                if (stale == null) stale = new ArrayList<AttributeModifier>(1);
                stale.add(modifier);
            }
        }
        if (stale != null) for (AttributeModifier modifier : stale) attribute.removeModifier(modifier);
    }

    private static void setModifier(IAttributeInstance attribute, UUID id, String name, double amount, boolean active, int operation) {
        if (attribute == null) return;
        AttributeModifier current = attribute.getModifier(id);
        if (active && current == null) attribute.applyModifier(new AttributeModifier(id, name, amount, operation).setSaved(false));
        else if (!active && current != null) attribute.removeModifier(current);
    }

    public static NBTTagCompound stackData(ItemStack stack) {
        if (stack.getTagCompound() == null) stack.setTagCompound(new NBTTagCompound());
        return stack.getTagCompound();
    }

    public static double randomSigned(java.util.Random random) { return random.nextDouble() * 2.0D - 1.0D; }
    public static float randomSignedFloat(java.util.Random random) { return random.nextFloat() * 2.0F - 1.0F; }

    private static int maxFlightTicks(AccessoryLoadout loadout) {
        if (loadout.has(AccessoryLoadout.WINGS)) return ModConfig.terraArtsWingFlightTicks;
        if (loadout.has(AccessoryLoadout.ROCKET_FLIGHT)) return ModConfig.terraArtsRocketFlightTicks;
        return 0;
    }

    public static void sendVelocity(EntityPlayer player) {
        if (player instanceof EntityPlayerMP) {
            ((EntityPlayerMP) player).playerNetServerHandler.sendPacket(new S12PacketEntityVelocity(player));
        }
    }
}
