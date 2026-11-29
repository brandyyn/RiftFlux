package terraWorld.terraArts.Utils;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.block.Block;
import net.minecraft.block.BlockIce;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import terraWorld.terraArts.Common.Inventory.AccessoryLoadout;
import terraWorld.terraArts.Common.Inventory.InventoryArtifacts;
import terraWorld.terraArts.Common.Inventory.TAPlayerState;

public final class TAPlayerTickHandler {
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        EntityPlayer player = event.player;
        // Client work for the local player runs in TAClientTickHandler.  This
        // event also fires for every remote player in the client world, and
        // the client keeps a single cached loadout, so handling them here
        // rebuilt and cleared the local player's loadout in multiplayer.
        if (player.worldObj.isRemote) return;
        if (event.phase == TickEvent.Phase.START) {
            TAUtils.drainServerActions();
            InventoryArtifacts inventory = TAUtils.getInventory(player);
            updateFluidWalkingTimers(player, inventory);
            // Evaluate the latch before EntityLivingBase updates PotionEffects
            // so blocked effects retain their timers but never execute.
            TAUtils.updateAnkhProtection(player, inventory);
            return;
        }
        if (event.phase != TickEvent.Phase.END) return;
        InventoryArtifacts inventory = TAUtils.getInventory(player);
        AccessoryLoadout loadout = inventory.getLoadout();
        // Empty loadout: every effect was removed when it became empty.
        if (loadout.artifactCount() == 0) return;
        TAUtils.drainAnkhProtectionMana(player, inventory);
        TAUtils.updateInnateEffects(player, inventory);

        if (player.onGround || player.isInWater() || player.isOnLadder()) TAUtils.resetGroundState(player, inventory);
        // Server-side flight keeps fall distance and flight time in step with
        // the client between its hold/release packets.
        if (inventory.state().flightHeld) TAUtils.applyHeldFlight(player);
        if (loadout.has(AccessoryLoadout.HERMES_SPEED)) TAUtils.updateHermesSpeed(player, inventory);
        // Ankh protection is handled before the potion tick.  It deliberately
        // leaves negative effects present so their durations continue to
        // count down and synchronise normally.
        if (loadout.has(AccessoryLoadout.FIRE_CLEANSE) && player.isBurning()) player.extinguish();
        updateBreathing(player, inventory);
        updateLavaCharm(player, inventory);
        // Swimming and ice-skate motion are applied by the client tick; player
        // movement is client-authoritative and server motion is only echoed
        // back through velocity packets.

        // Band of Regeneration is the only accessory with periodic work, so it
        // is a loadout bit instead of a virtual call on every artifact each tick.
        // ticksExisted staggers players; 120 ticks is the original heal rate.
        if (loadout.has(AccessoryLoadout.REGEN) && player.ticksExisted % 120 == 0
                && player.getHealth() < player.getMaxHealth()) {
            player.heal(1.0F);
        }
    }

    /** Cheap gate for the collision hook: a walker for this fluid is equipped and walking is enabled. */
    public static boolean hasFluidWalker(EntityPlayer player, Material material) {
        if (player.isSneaking() || !TAUtils.hasTrackedInventory(player)) return false;
        AccessoryLoadout loadout = TAUtils.getInventory(player).getLoadout();
        if (material == Material.water) {
            return loadout.has(AccessoryLoadout.WATER_WALK) && ModConfig.terraArtsWaterWalkingDurationSeconds > 0;
        }
        return material == Material.lava && loadout.has(AccessoryLoadout.LAVA_WALK)
                && ModConfig.terraArtsLavaWadersDurationSeconds > 0;
    }

    /**
     * Starts the allowance on first contact and reports whether it is still
     * running.  Only called after hasFluidWalker and the surface geometry pass.
     */
    public static boolean consumeFluidWalkingTime(EntityPlayer player, Material material) {
        TAPlayerState state = TAUtils.state(player);
        long now = player.worldObj.getTotalWorldTime();
        if (material == Material.water) {
            if (state.waterWalkEnd == TAPlayerState.NO_DEADLINE) {
                state.waterWalkEnd = now + ModConfig.terraArtsWaterWalkingDurationSeconds * 20L;
            }
            return now < state.waterWalkEnd;
        }
        if (state.lavaWalkEnd == TAPlayerState.NO_DEADLINE) {
            state.lavaWalkEnd = now + ModConfig.terraArtsLavaWadersDurationSeconds * 20L;
        }
        return now < state.lavaWalkEnd;
    }

    /** Clears a fluid-walking deadline once the player stands on something other than that fluid. */
    static void updateFluidWalkingTimers(EntityPlayer player, InventoryArtifacts inventory) {
        TAPlayerState state = inventory.state();
        boolean waterTimer = state.waterWalkEnd != TAPlayerState.NO_DEADLINE;
        boolean lavaTimer = state.lavaWalkEnd != TAPlayerState.NO_DEADLINE;
        if (!waterTimer && !lavaTimer) return;

        AccessoryLoadout loadout = inventory.getLoadout();
        if (waterTimer && !loadout.has(AccessoryLoadout.WATER_WALK)) {
            state.waterWalkEnd = TAPlayerState.NO_DEADLINE;
            waterTimer = false;
        }
        if (lavaTimer && !loadout.has(AccessoryLoadout.LAVA_WALK)) {
            state.lavaWalkEnd = TAPlayerState.NO_DEADLINE;
            lavaTimer = false;
        }
        if ((!waterTimer && !lavaTimer) || !player.onGround) return;

        Material support = player.worldObj.getBlock(
                MathHelper.floor_double(player.posX),
                MathHelper.floor_double(player.boundingBox.minY - 0.01D),
                MathHelper.floor_double(player.posZ)).getMaterial();
        if (waterTimer && support != Material.water && !player.isInsideOfMaterial(Material.water)) {
            state.waterWalkEnd = TAPlayerState.NO_DEADLINE;
        }
        if (lavaTimer && support != Material.lava && !player.isInsideOfMaterial(Material.lava)) {
            state.lavaWalkEnd = TAPlayerState.NO_DEADLINE;
        }
    }

    static void updateBreathing(EntityPlayer player, InventoryArtifacts inventory) {
        if (!inventory.getLoadout().has(AccessoryLoadout.DIVING)) return;
        TAPlayerState state = inventory.state();
        if (!player.isInsideOfMaterial(Material.water)) {
            state.divingAir = TAPlayerState.FULL;
            return;
        }
        if (player.getAir() >= 300) return;
        int reserve = state.divingAir == TAPlayerState.FULL ? ModConfig.terraArtsDivingGearExtraAirTicks : state.divingAir;
        if (reserve > 0) {
            player.setAir(player.getAir() + 1);
            state.divingAir = reserve - 1;
        }
    }

    static void updateLavaCharm(EntityPlayer player, InventoryArtifacts inventory) {
        AccessoryLoadout loadout = inventory.getLoadout();
        if (!loadout.has(AccessoryLoadout.LAVA_CHARM) && !loadout.has(AccessoryLoadout.LAVA_WALK)) return;
        TAPlayerState state = inventory.state();
        int max = ModConfig.terraArtsLavaCharmProtectionTicks;
        boolean exposed = player.isBurning() || player.handleLavaMovement();
        if (state.lavaTicks == TAPlayerState.FULL) {
            if (!exposed) return;
            state.lavaTicks = max;
        }
        if (exposed) {
            if (state.lavaTicks > 0) state.lavaTicks--;
        } else if (++state.lavaTicks >= max) {
            state.lavaTicks = TAPlayerState.FULL;
        }
    }

    static void updateSwimming(EntityPlayer player, InventoryArtifacts inventory) {
        // isInWater() covers surface swimming; an eye-level check only applied fully submerged.
        if (!inventory.getLoadout().has(AccessoryLoadout.SWIM) || !player.isInWater()) return;
        double horizontalSpeedSq = player.motionX * player.motionX + player.motionZ * player.motionZ;
        if (horizontalSpeedSq < 0.36D) {
            player.motionX *= 1.08D;
            player.motionZ *= 1.08D;
        }
    }

    static void updateIceSkates(EntityPlayer player, InventoryArtifacts inventory) {
        if (!inventory.getLoadout().has(AccessoryLoadout.ICE_SKATES) || !player.onGround) return;
        double speedSq = player.motionX * player.motionX + player.motionZ * player.motionZ;
        if (speedSq >= 0.64D) return;
        Block below = player.worldObj.getBlock(MathHelper.floor_double(player.posX),
                MathHelper.floor_double(player.boundingBox.minY) - 1, MathHelper.floor_double(player.posZ));
        if (below instanceof BlockIce) {
            player.motionX *= 1.08D;
            player.motionZ *= 1.08D;
        }
    }
}
