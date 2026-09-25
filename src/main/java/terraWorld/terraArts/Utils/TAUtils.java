package terraWorld.terraArts.Utils;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.ConfiguredPotionEffectHelper;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import java.util.Map;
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
import terraWorld.terraArts.Common.Inventory.InventoryArtifacts;
import net.nmccoy.legendgear.PlayerStarstatsExtension;

public final class TAUtils {
    private static final String STATE_NBT = "RiftFluxTerraArtsState";
    private static final String DOUBLE_JUMP_FALL_PROTECTION = "DoubleJumpFallProtection";
    private static final String ANKH_POTION_BLOCKING = "AnkhPotionBlocking";
    private static final String ANKH_MANA_DEPLETED = "AnkhManaDepleted";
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
    private static final String ACCESSORY_ABSORPTION = "AccessoryAbsorption";
    private static final String ACCESSORY_ABSORPTION_ACTIVE = "AccessoryAbsorptionActive";
    private static final float SUN_STONE_ABSORPTION = 4.0F;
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
    private static final IntOpenHashSet ANKH_POTION_WHITELIST_IDS = new IntOpenHashSet();
    private static final IntOpenHashSet ANKH_POTION_BLACKLIST_IDS = new IntOpenHashSet();
    private static boolean ankhPotionConfigResolved;
    private static String[] resolvedAnkhPotionWhitelist;
    private static String[] resolvedAnkhPotionBlacklist;
    private static final Map<UUID, InventoryArtifacts> INVENTORIES = new Object2ObjectOpenHashMap<UUID, InventoryArtifacts>();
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
        UUID id = player.getUniqueID();
        InventoryArtifacts inventory = INVENTORIES.get(id);
        if (inventory == null || !inventory.belongsTo(player)) {
            if (inventory != null) clearAccessoryEffects(player);
            inventory = new InventoryArtifacts(player);
            INVENTORIES.put(id, inventory);
        }
        return inventory;
    }

    public static void removeInventory(EntityPlayer player) {
        if (player.worldObj.isRemote) {
            if (clientInventory != null && clientInventory.belongsTo(player)) {
                clearAccessoryEffects(player);
                clientInventory = null;
            }
            return;
        }
        UUID id = player.getUniqueID();
        InventoryArtifacts inventory = INVENTORIES.get(id);
        if (inventory != null && inventory.belongsTo(player)) {
            clearAccessoryEffects(player);
            INVENTORIES.remove(id);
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
        InventoryArtifacts inventory;
        if (player.worldObj.isRemote) {
            inventory = clientInventory != null && clientInventory.belongsTo(player) ? clientInventory : null;
        } else {
            inventory = INVENTORIES.get(player.getUniqueID());
            if (inventory != null && !inventory.belongsTo(player)) inventory = null;
        }
        if (inventory != null) inventory.invalidate();
        clearAccessoryEffects(player);
    }

    public static void enqueueServerAction(Runnable action) {
        if (action != null) SERVER_ACTIONS.offer(action);
    }

    public static void drainServerActions() {
        Runnable action;
        while ((action = SERVER_ACTIONS.poll()) != null) action.run();
    }

    public static void resetGroundState(EntityPlayer player) {
        NBTTagCompound state = state(player);
        state.setBoolean("DoubleJumpUsed", false);
        state.setBoolean(DOUBLE_JUMP_FALL_PROTECTION, false);
        state.setInteger("FlightTicks", maxFlightTicks(player));
    }

    public static boolean performDoubleJump(EntityPlayer player) {
        if (player.onGround || player.isInWater() || player.isOnLadder()) return false;
        NBTTagCompound state = state(player);
        if (state.getBoolean("DoubleJumpUsed")) return false;

        float velocity = 0.0F;
        InventoryArtifacts inventory = getInventory(player);
        AccessoryLoadout loadout = inventory.getLoadout();
        if (loadout.has(AccessoryLoadout.SANDSTORM_JUMP)) {
            velocity = ModConfig.terraArtsSandstormDoubleJumpVelocity;
        } else if (loadout.has(AccessoryLoadout.BLIZZARD_JUMP)) {
            velocity = ModConfig.terraArtsBlizzardDoubleJumpVelocity;
        } else if (loadout.has(AccessoryLoadout.CLOUD_JUMP)) {
            velocity = ModConfig.terraArtsCloudDoubleJumpVelocity;
        }
        if (velocity <= 0.0F) return false;
        if (hasBalloon(player)) velocity += ModConfig.terraArtsBalloonJumpBoost;

        player.motionY = velocity;
        if (player.isPotionActive(Potion.jump)) {
            player.motionY += (player.getActivePotionEffect(Potion.jump).getAmplifier() + 1) * 0.1F;
        }
        if (player.isSprinting()) {
            float yaw = player.rotationYaw * ((float) Math.PI / 180.0F);
            player.motionX -= MathHelper.sin(yaw) * 0.2F;
            player.motionZ += MathHelper.cos(yaw) * 0.2F;
        }
        player.fallDistance = 0.0F;
        player.isAirBorne = true;
        state.setBoolean("DoubleJumpUsed", true);
        // The jump starts a fresh fall arc.  Consume this at the landing event
        // so stale fall distance from before the jump cannot become damage.
        state.setBoolean(DOUBLE_JUMP_FALL_PROTECTION, true);
        sendVelocity(player);
        return true;
    }

    /**
     * Returns and clears the one landing grace created by a successful double
     * jump.  Fall handling is event-driven; no per-tick cleanup is required.
     */
    public static boolean consumeDoubleJumpFallProtection(EntityPlayer player) {
        if (player == null || player.worldObj == null) return false;
        NBTTagCompound state = state(player);
        if (!state.getBoolean(DOUBLE_JUMP_FALL_PROTECTION)) return false;
        state.setBoolean(DOUBLE_JUMP_FALL_PROTECTION, false);
        return true;
    }

    public static boolean applyHeldFlight(EntityPlayer player) {
        if (player.onGround) {
            resetGroundState(player);
            return false;
        }
        int max = maxFlightTicks(player);
        if (max <= 0) return false;
        NBTTagCompound state = state(player);
        if (!state.hasKey("FlightTicks")) state.setInteger("FlightTicks", max);
        int remaining = Math.min(max, state.getInteger("FlightTicks"));
        if (remaining <= 0) {
            if (getInventory(player).getLoadout().has(AccessoryLoadout.WINGS) && player.motionY < -0.2D) player.motionY = -0.2D;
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
        state.setInteger("FlightTicks", remaining - 1);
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
        InventoryArtifacts inventory = getInventory(player);
        AccessoryLoadout loadout = inventory.getLoadout();
        if (loadout.has(AccessoryLoadout.SANDSTORM_JUMP)) return 1;
        if (loadout.has(AccessoryLoadout.BLIZZARD_JUMP)) return 2;
        if (loadout.has(AccessoryLoadout.CLOUD_JUMP)) return 3;
        return 0;
    }

    public static void updateHermesSpeed(EntityPlayer player) {
        InventoryArtifacts inventory = getInventory(player);
        boolean boots = inventory.getLoadout().has(AccessoryLoadout.HERMES_SPEED);
        NBTTagCompound state = state(player);
        int sprint = boots && player.isSprinting() ? state.getInteger("SprintTicks") + 1 : 0;
        state.setInteger("SprintTicks", sprint);
        IAttributeInstance movementSpeed = player.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
        setModifier(movementSpeed, SPEED_UUID,
                "TerraArts boots", ModConfig.terraArtsHermesSpeedMultiplier,
                boots && sprint > ModConfig.terraArtsHermesChargeTicks, 2);
    }

    public static boolean isHermesCharged(EntityPlayer player) {
        return getInventory(player).getLoadout().has(AccessoryLoadout.HERMES_SPEED)
                && state(player).getInteger("SprintTicks") > ModConfig.terraArtsHermesChargeTicks;
    }

    /**
     * Updates the Ankh protection latch before the player's potion tick.  The
     * potion effect itself is deliberately left in the active-effects map so
     * vanilla can decrement and synchronise its duration normally; the early
     * potion mixins derive the live equipment/mana decision to suppress its
     * behaviour.
     */
    public static void updateAnkhProtection(EntityPlayer player, InventoryArtifacts inventory) {
        if (player == null || player.worldObj == null || inventory == null) return;
        updateAnkhProtection(player, inventory.getLoadout(), false);
    }

    /**
     * Charges the Ankh Charm after the normal living-update/mana-regeneration
     * pass.  Keeping the debit at END makes the configured cost real instead
     * of letting LegendGear's same-tick recharge silently cancel it.
     */
    public static void drainAnkhProtectionMana(EntityPlayer player, InventoryArtifacts inventory) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote || inventory == null) return;
        updateAnkhProtection(player, inventory.getLoadout(), true);
    }

    /**
     * True while the Ankh Charm is actively suppressing a configured potion
     * and therefore charging LegendGear mana this tick.  LegendGear uses this
     * boundary to pause its passive recharge; otherwise its normal recharge
     * rate can exceed the Ankh fee and make protection effectively free.
     */
    public static boolean isAnkhManaDrainActive(EntityPlayer player) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote
                || !ModConfig.enableTerraArtsModule) return false;
        InventoryArtifacts inventory = getInventory(player);
        AccessoryLoadout loadout = inventory.getLoadout();
        return isCharmManaLimited(player, loadout)
                && hasCharmBlockedPotion(player)
                && charmCanBlock(player, loadout);
    }

    /** Reconcile the latch immediately after Baubles reports an equipment change. */
    public static void onAnkhLoadoutChanged(EntityPlayer player, AccessoryLoadout loadout) {
        if (player == null || player.worldObj == null || loadout == null) return;
        updateAnkhProtection(player, loadout, false);
        // A newly equipped Ankh can replace modifiers that were installed by
        // Potion#onNewPotionEffect before this loadout was observed.  Removal
        // is handled by clearAccessoryEffects(), which restores modifiers
        // only when the old latch was active.
        if (loadout.has(AccessoryLoadout.ANKH_CLEANSE)) {
            reconcileAnkhAttributes(player);
        }
    }

    private static void updateAnkhProtection(EntityPlayer player, AccessoryLoadout loadout,
                                             boolean drainMana) {
        if (!loadout.has(AccessoryLoadout.ANKH_CLEANSE)) {
            state(player).setBoolean(ANKH_POTION_BLOCKING, false);
            return;
        }
        ensureAnkhPotionConfig();

        NBTTagCompound data = state(player);
        boolean wasBlocking = data.getBoolean(ANKH_POTION_BLOCKING);
        boolean charmHasPotion = loadout.has(AccessoryLoadout.ANKH_CHARM)
                && hasCharmBlockedPotion(player);
        boolean shieldHasPotion = loadout.has(AccessoryLoadout.ANKH_SHIELD)
                && hasShieldBlockedPotion(player);

        PlayerStarstatsExtension mana = legendGearMana(player);
        float configuredDrain = Math.max(0.0F, ModConfig.terraArtsAnkhManaDrainPerTick);
        boolean manaLimited = isCharmManaLimited(player, loadout);
        if (manaLimited) {
            float available = availableMana(mana);
            boolean depleted = data.getBoolean(ANKH_MANA_DEPLETED);

            // A depleted charm is latched off until the entire LegendGear
            // pool has recharged; partial regeneration must not reactivate
            // protection.  Treat an equipped charm with an empty pool as
            // depleted too, so it cannot begin blocking on partial recharge.
            if (depleted) {
                if (available + ANKH_MANA_EPSILON >= LEGEND_GEAR_MAX_MANA_FATIGUE) {
                    data.setBoolean(ANKH_MANA_DEPLETED, false);
                    depleted = false;
                }
            } else if (available <= ANKH_MANA_EPSILON) {
                data.setBoolean(ANKH_MANA_DEPLETED, true);
                depleted = true;
            }

            if (charmHasPotion && !depleted && available > ANKH_MANA_EPSILON && drainMana) {
                float amount = Math.min(configuredDrain, available);
                if (amount > ANKH_MANA_EPSILON) {
                    // Charge only what is available.  Calling expendMana here
                    // could damage an exhausted player; Ankh upkeep must
                    // never turn into direct damage.
                    mana.adjustManaFatigue(amount);
                    if (availableMana(mana) <= ANKH_MANA_EPSILON) {
                        data.setBoolean(ANKH_MANA_DEPLETED, true);
                    }
                }
            }
        }

        boolean charmCanBlock = charmHasPotion && charmCanBlock(player, loadout);
        // The shield is independent of the Charm's mana latch.  If both are
        // equipped, the shield keeps vanilla protection after the Charm is
        // empty while whitelisted mod effects stop being suppressed.
        boolean shouldBlock = shieldHasPotion || charmCanBlock;

        if (wasBlocking != shouldBlock) {
            reconcileAnkhAttributes(player);
        }
        data.setBoolean(ANKH_POTION_BLOCKING, shouldBlock);
    }

    private static PlayerStarstatsExtension legendGearMana(EntityPlayer player) {
        if (!ModConfig.enableLegendGearModule) return null;
        return PlayerStarstatsExtension.get(player);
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

    private static boolean hasCharmBlockedPotion(EntityPlayer player) {
        for (Object value : player.getActivePotionEffects()) {
            PotionEffect effect = (PotionEffect) value;
            if (isAnkhCharmPotionBlocked(potionForId(effect.getPotionID()))) return true;
        }
        return false;
    }

    private static boolean hasShieldBlockedPotion(EntityPlayer player) {
        for (Object value : player.getActivePotionEffects()) {
            PotionEffect effect = (PotionEffect) value;
            if (isAnkhShieldPotionBlocked(potionForId(effect.getPotionID()))) return true;
        }
        return false;
    }

    private static boolean isVanillaNegativePotion(Potion potion) {
        if (potion == null) return false;
        for (Potion vanilla : VANILLA_NEGATIVE_POTIONS) {
            if (potion == vanilla) return true;
        }
        return false;
    }

    /** True when the Ankh Charm's configured set contains this potion. */
    private static boolean isAnkhCharmPotionBlocked(Potion potion) {
        if (potion == null) return false;
        ensureAnkhPotionConfig();
        int id = potion.id;
        if (ANKH_POTION_BLACKLIST_IDS.contains(id)) return false;
        // An explicit whitelist is an opt-in for a mod potion even when that
        // mod forgot to mark it as a bad effect.
        if (ANKH_POTION_WHITELIST_IDS.contains(id)) return true;
        // The default is an explicit identity set, not Potion#isBadEffect:
        // that flag is client annotated in 1.7.10 and many mods mark custom
        // effects inconsistently.  Whitelists are the deliberate opt-in for
        // anything outside this vanilla set.
        return isVanillaNegativePotion(potion);
    }

    /** The Ankh Shield intentionally remains vanilla-only and unconfigurable. */
    private static boolean isAnkhShieldPotionBlocked(Potion potion) {
        return isVanillaNegativePotion(potion);
    }

    /** True when either Ankh variant is configured to suppress this potion. */
    public static boolean isAnkhPotionBlocked(Potion potion) {
        return isAnkhCharmPotionBlocked(potion) || isAnkhShieldPotionBlocked(potion);
    }

    private static boolean isCharmManaLimited(EntityPlayer player, AccessoryLoadout loadout) {
        return loadout.has(AccessoryLoadout.ANKH_CHARM)
                && legendGearMana(player) != null
                && Math.max(0.0F, ModConfig.terraArtsAnkhManaDrainPerTick) > ANKH_MANA_EPSILON
                && !player.capabilities.isCreativeMode;
    }

    /**
     * Returns whether the Charm can currently suppress one of its configured
     * potions.  This is intentionally derived from the live mana value rather
     * than only the tick latch, so a potion applied between player ticks is
     * protected immediately and a depleted charm cannot leak one tick of
     * attributes.
     */
    private static boolean charmCanBlock(EntityPlayer player, AccessoryLoadout loadout) {
        if (!loadout.has(AccessoryLoadout.ANKH_CHARM)) return false;
        if (!isCharmManaLimited(player, loadout)) return true;
        float available = availableMana(legendGearMana(player));
        if (state(player).getBoolean(ANKH_MANA_DEPLETED)) {
            return available + ANKH_MANA_EPSILON >= LEGEND_GEAR_MAX_MANA_FATIGUE;
        }
        return available > ANKH_MANA_EPSILON;
    }

    private static boolean isPotionBlockedByLoadout(EntityPlayer player, AccessoryLoadout loadout,
                                                     Potion potion) {
        if (potion == null || loadout == null || !loadout.has(AccessoryLoadout.ANKH_CLEANSE)) return false;
        if (loadout.has(AccessoryLoadout.ANKH_SHIELD) && isAnkhShieldPotionBlocked(potion)) {
            return true;
        }
        return loadout.has(AccessoryLoadout.ANKH_CHARM)
                && isAnkhCharmPotionBlocked(potion)
                && charmCanBlock(player, loadout);
    }

    /** Used by the PotionEffect and EntityLivingBase mixins. */
    public static boolean shouldSuppressPotionEffect(EntityLivingBase entity, PotionEffect effect) {
        if (effect == null) return false;
        return shouldSuppressPotionAttributes(entity, potionForId(effect.getPotionID()));
    }

    /**
     * Attribute modifiers are installed outside PotionEffect#performEffect;
     * this separate check lets the lifecycle mixin skip them while retaining
     * the visible, ticking PotionEffect object.
     */
    public static boolean shouldSuppressPotionAttributes(EntityLivingBase entity, Potion potion) {
        if (!(entity instanceof EntityPlayer) || entity.worldObj == null || potion == null) return false;
        EntityPlayer player = (EntityPlayer) entity;
        return isPotionBlockedByLoadout(player, getInventory(player).getLoadout(), potion);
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

    private static synchronized void ensureAnkhPotionConfig() {
        if (ankhPotionConfigResolved
                && resolvedAnkhPotionWhitelist == ModConfig.terraArtsAnkhPotionWhitelist
                && resolvedAnkhPotionBlacklist == ModConfig.terraArtsAnkhPotionBlacklist) return;
        ANKH_POTION_WHITELIST_IDS.clear();
        ANKH_POTION_BLACKLIST_IDS.clear();
        parseAnkhPotionEntries(ModConfig.terraArtsAnkhPotionWhitelist, ANKH_POTION_WHITELIST_IDS);
        parseAnkhPotionEntries(ModConfig.terraArtsAnkhPotionBlacklist, ANKH_POTION_BLACKLIST_IDS);
        resolvedAnkhPotionWhitelist = ModConfig.terraArtsAnkhPotionWhitelist;
        resolvedAnkhPotionBlacklist = ModConfig.terraArtsAnkhPotionBlacklist;
        ankhPotionConfigResolved = true;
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
     * old implementation refreshed vanilla Strength/Absorption potions every
     * tick, which could replace another mod's effect.  The attack modifier is
     * deliberately separate from the potion UUID, and absorption is tracked
     * as only the hearts supplied by the Sun Stone so external absorption is
     * never removed when the accessory changes.
     */
    public static void updateInnateEffects(EntityPlayer player, AccessoryLoadout loadout) {
        if (player == null || player.worldObj == null || loadout == null) return;

        boolean day = player.worldObj.isDaytime();
        boolean stoneStrength = loadout.has(AccessoryLoadout.CELESTIAL_STONE)
                || day && loadout.has(AccessoryLoadout.SUN_STONE)
                || !day && loadout.has(AccessoryLoadout.MOON_STONE);
        IAttributeInstance attackDamage = player.getEntityAttribute(SharedMonsterAttributes.attackDamage);
        setModifier(attackDamage, STONE_STRENGTH_UUID, "TerraArts stone strength", 1.3D, stoneStrength, 2);

        updateAccessoryAbsorption(player, day && loadout.has(AccessoryLoadout.SUN_STONE));
    }

    /** True while a water-only TerraArts night-vision accessory is equipped. */
    public static boolean hasInnateNightVision(EntityPlayer player) {
        if (player == null || player.worldObj == null || !player.isInsideOfMaterial(Material.water)) return false;
        return getInventory(player).getLoadout().has(AccessoryLoadout.NIGHT_VISION);
    }

    /** True while a rechargeable lava accessory is actively protecting the player. */
    public static boolean hasInnateFireResistance(EntityPlayer player) {
        if (player == null || player.worldObj == null
                || (!player.isInsideOfMaterial(Material.lava) && !player.isBurning())) return false;
        AccessoryLoadout loadout = getInventory(player).getLoadout();
        if (!loadout.has(AccessoryLoadout.LAVA_CHARM) && !loadout.has(AccessoryLoadout.LAVA_WALK)) return false;
        NBTTagCompound data = state(player);
        if (!data.hasKey("LavaTicks")) data.setInteger("LavaTicks", ModConfig.terraArtsLavaCharmProtectionTicks);
        return data.getInteger("LavaTicks") > 0;
    }

    private static void updateAccessoryAbsorption(EntityPlayer player, boolean active) {
        NBTTagCompound data = state(player);
        float current = Math.max(0.0F, player.getAbsorptionAmount());
        float owned = Math.max(0.0F, data.getFloat(ACCESSORY_ABSORPTION));
        if (owned > current) owned = current;

        boolean wasActive = data.getBoolean(ACCESSORY_ABSORPTION_ACTIVE);
        if (active != wasActive) {
            if (active) {
                current += SUN_STONE_ABSORPTION;
                owned += SUN_STONE_ABSORPTION;
            } else {
                float remove = Math.min(owned, current);
                current -= remove;
                owned -= remove;
            }
            data.setBoolean(ACCESSORY_ABSORPTION_ACTIVE, active);
        }

        data.setFloat(ACCESSORY_ABSORPTION, owned);
        if (Math.abs(current - player.getAbsorptionAmount()) > 0.001F) {
            player.setAbsorptionAmount(current);
        }
    }

    private static void removeAccessoryAbsorption(EntityPlayer player) {
        NBTTagCompound data = state(player);
        float owned = Math.max(0.0F, data.getFloat(ACCESSORY_ABSORPTION));
        if (owned > 0.0F) {
            float current = Math.max(0.0F, player.getAbsorptionAmount());
            player.setAbsorptionAmount(Math.max(0.0F, current - Math.min(owned, current)));
        }
        data.setFloat(ACCESSORY_ABSORPTION, 0.0F);
        data.setBoolean(ACCESSORY_ABSORPTION_ACTIVE, false);
    }

    public static void onInventoryChanged(EntityPlayer player, InventoryArtifacts inventory) {
        AccessoryLoadout loadout = inventory.getLoadout();
        boolean boots = loadout.has(AccessoryLoadout.HERMES_SPEED);
        NBTTagCompound state = state(player);
        if (!boots) state.setInteger("SprintTicks", 0);

        clearAccessoryEffects(player);
        IAttributeInstance movementSpeed = player.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
        setModifier(movementSpeed, SPEED_UUID, "TerraArts boots", ModConfig.terraArtsHermesSpeedMultiplier,
                boots && state.getInteger("SprintTicks") > ModConfig.terraArtsHermesChargeTicks, 2);
        setModifier(movementSpeed, AGLET_UUID, "TerraArts aglet", 0.05D, loadout.has(AccessoryLoadout.AGLET), 2);
        setModifier(movementSpeed, WIND_BRACER_UUID, "TerraArts wind bracer", 0.3D,
                loadout.has(AccessoryLoadout.WIND_BRACER), 2);
        reconcileKnockback(player, loadout);
        updateInnateEffects(player, loadout);
        onAnkhLoadoutChanged(player, loadout);

        int flightTicks = loadout.has(AccessoryLoadout.WINGS)
                ? ModConfig.terraArtsWingFlightTicks
                : loadout.has(AccessoryLoadout.ROCKET_FLIGHT)
                        ? ModConfig.terraArtsRocketFlightTicks : 0;
        state.setInteger("FlightTicks", flightTicks);
        state.setBoolean("DoubleJumpUsed", false);
    }

    private static void reconcileKnockback(EntityPlayer player, AccessoryLoadout loadout) {
        boolean shield = loadout.has(AccessoryLoadout.KNOCKBACK);
        IAttributeInstance knockback = player.getEntityAttribute(SharedMonsterAttributes.knockbackResistance);
        setModifier(knockback, KNOCKBACK_UUID,
                "TerraArts shield", 1.0D, shield, 0);
    }

    private static void clearAccessoryEffects(EntityPlayer player) {
        if (player == null) return;
        NBTTagCompound state = state(player);
        boolean wasAnkhBlocking = state.getBoolean(ANKH_POTION_BLOCKING);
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
        removeAccessoryAbsorption(player);

        state.setInteger("SprintTicks", 0);
        state.setInteger("FlightTicks", 0);
        state.setBoolean("DoubleJumpUsed", false);
        state.setBoolean(DOUBLE_JUMP_FALL_PROTECTION, false);
        state.setBoolean(ANKH_POTION_BLOCKING, false);
        state.removeTag("LavaTicks");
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
        ArrayList<AttributeModifier> stale = new ArrayList<AttributeModifier>();
        for (AttributeModifier modifier : modifiers) {
            if ("movementSpeedTerraArts".equals(modifier.getName())) stale.add(modifier);
        }
        for (AttributeModifier modifier : stale) attribute.removeModifier(modifier);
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

    private static int maxFlightTicks(EntityPlayer player) {
        InventoryArtifacts inventory = getInventory(player);
        AccessoryLoadout loadout = inventory.getLoadout();
        if (loadout.has(AccessoryLoadout.WINGS)) return ModConfig.terraArtsWingFlightTicks;
        if (loadout.has(AccessoryLoadout.ROCKET_FLIGHT)) {
            return ModConfig.terraArtsRocketFlightTicks;
        }
        return 0;
    }

    private static NBTTagCompound state(EntityPlayer player) {
        NBTTagCompound data = player.getEntityData();
        if (!data.hasKey(STATE_NBT, 10)) data.setTag(STATE_NBT, new NBTTagCompound());
        return data.getCompoundTag(STATE_NBT);
    }

    public static NBTTagCompound runtimeState(EntityPlayer player) { return state(player); }

    public static void sendVelocity(EntityPlayer player) {
        if (player instanceof EntityPlayerMP) {
            ((EntityPlayerMP) player).playerNetServerHandler.sendPacket(new S12PacketEntityVelocity(player));
        }
    }
}
