package terraWorld.terraArts.Utils;

import com.voidsrift.riftflux.ModConfig;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.potion.Potion;
import net.minecraft.util.MathHelper;
import terraWorld.terraArts.Common.Inventory.AccessoryLoadout;
import terraWorld.terraArts.Common.Inventory.InventoryArtifacts;

public final class TAUtils {
    private static final String STATE_NBT = "RiftFluxTerraArtsState";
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
        sendVelocity(player);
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

        NBTTagCompound state = state(player);
        state.setInteger("SprintTicks", 0);
        state.setInteger("FlightTicks", 0);
        state.setBoolean("DoubleJumpUsed", false);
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
        AttributeModifier current = attribute.getModifier(id);
        if (active && current == null) attribute.applyModifier(new AttributeModifier(id, name, amount, operation));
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
