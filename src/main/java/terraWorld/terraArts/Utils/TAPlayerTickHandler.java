package terraWorld.terraArts.Utils;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.block.Block;
import net.minecraft.block.BlockIce;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.nbt.NBTTagCompound;
import terraWorld.terraArts.API.IArtifact;
import terraWorld.terraArts.Common.Inventory.AccessoryLoadout;
import terraWorld.terraArts.Common.Inventory.InventoryArtifacts;

public final class TAPlayerTickHandler {
    private static final String WATER_WALK_REMAINING = "WaterWalkRemainingTicks";
    private static final String WATER_WALK_LAST_TICK = "WaterWalkLastTick";
    private static final String WATER_WALK_LAST_ALLOWED = "WaterWalkLastAllowed";
    private static final String LAVA_WALK_REMAINING = "LavaWalkRemainingTicks";
    private static final String LAVA_WALK_LAST_TICK = "LavaWalkLastTick";
    private static final String LAVA_WALK_LAST_ALLOWED = "LavaWalkLastAllowed";

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        EntityPlayer player = event.player;
        if (event.phase == TickEvent.Phase.START) {
            if (!player.worldObj.isRemote) TAUtils.drainServerActions();
            InventoryArtifacts inventory = TAUtils.getInventory(player);
            updateFluidWalkingTimers(player, inventory);
            // Evaluate the latch before EntityLivingBase updates PotionEffects
            // so blocked effects retain their timers but never execute.
            TAUtils.updateAnkhProtection(player, inventory);
            return;
        }
        if (event.phase != TickEvent.Phase.END || player.worldObj.isRemote) return;
        InventoryArtifacts inventory = TAUtils.getInventory(player);
        TAUtils.drainAnkhProtectionMana(player, inventory);
        TAUtils.updateInnateEffects(player, inventory.getLoadout());

        if (player.onGround || player.isInWater() || player.isOnLadder()) TAUtils.resetGroundState(player);
        if (inventory.getLoadout().has(AccessoryLoadout.HERMES_SPEED)) TAUtils.updateHermesSpeed(player);
        updateCleanse(player, inventory);
        updateBreathing(player, inventory);
        updateSwimming(player, inventory);
        updateLavaCharm(player, inventory);
        updateIceSkates(player, inventory);

        AccessoryLoadout loadout = inventory.getLoadout();
        for (int i = 0; i < loadout.artifactCount(); i++) {
            ItemStack stack = loadout.artifactAt(i);
            ((IArtifact) stack.getItem()).onArtUpdate(stack, player);
        }
    }

    private static void updateCleanse(EntityPlayer player, InventoryArtifacts inventory) {
        AccessoryLoadout loadout = inventory.getLoadout();
        // Ankh protection is handled by TAUtils before the potion tick.  It
        // deliberately leaves negative effects present so their durations
        // continue to count down and synchronise normally.
        if (loadout.has(AccessoryLoadout.FIRE_CLEANSE) && player.isBurning()) player.extinguish();
    }

    public static boolean canWalkOnFluid(EntityPlayer player, Material material) {
        if (player.isSneaking()) return false;
        AccessoryLoadout loadout = TAUtils.getInventory(player).getLoadout();
        if (material == Material.water && loadout.has(AccessoryLoadout.WATER_WALK)) {
            return consumeFluidWalkingTime(player, WATER_WALK_REMAINING, WATER_WALK_LAST_TICK,
                    WATER_WALK_LAST_ALLOWED, ModConfig.terraArtsWaterWalkingDurationSeconds);
        }
        if (material == Material.lava && loadout.has(AccessoryLoadout.LAVA_WALK)) {
            return consumeFluidWalkingTime(player, LAVA_WALK_REMAINING, LAVA_WALK_LAST_TICK,
                    LAVA_WALK_LAST_ALLOWED, ModConfig.terraArtsLavaWadersDurationSeconds);
        }
        return false;
    }

    private static boolean consumeFluidWalkingTime(EntityPlayer player, String remainingKey, String lastTickKey,
                                                    String lastAllowedKey, int durationSeconds) {
        int durationTicks = durationSeconds * 20;
        if (durationTicks <= 0) return false;

        NBTTagCompound state = TAUtils.runtimeState(player);
        if (!state.hasKey(remainingKey)) state.setInteger(remainingKey, durationTicks);
        int remaining = Math.min(state.getInteger(remainingKey), durationTicks);
        long worldTick = player.worldObj.getTotalWorldTime();
        if (state.hasKey(lastTickKey) && state.getLong(lastTickKey) == worldTick) {
            return state.getBoolean(lastAllowedKey);
        }

        boolean allowed = remaining > 0;
        if (allowed) state.setInteger(remainingKey, remaining - 1);
        state.setLong(lastTickKey, worldTick);
        state.setBoolean(lastAllowedKey, allowed);
        return allowed;
    }

    private static void updateFluidWalkingTimers(EntityPlayer player, InventoryArtifacts inventory) {
        NBTTagCompound state = TAUtils.runtimeState(player);
        boolean waterTimer = state.hasKey(WATER_WALK_REMAINING);
        boolean lavaTimer = state.hasKey(LAVA_WALK_REMAINING);
        if (!waterTimer && !lavaTimer) return;

        AccessoryLoadout loadout = inventory.getLoadout();
        if (waterTimer && !loadout.has(AccessoryLoadout.WATER_WALK)) {
            clearFluidWalkingTimer(state, WATER_WALK_REMAINING, WATER_WALK_LAST_TICK, WATER_WALK_LAST_ALLOWED);
            waterTimer = false;
        }
        if (lavaTimer && !loadout.has(AccessoryLoadout.LAVA_WALK)) {
            clearFluidWalkingTimer(state, LAVA_WALK_REMAINING, LAVA_WALK_LAST_TICK, LAVA_WALK_LAST_ALLOWED);
            lavaTimer = false;
        }
        if ((!waterTimer && !lavaTimer) || !player.onGround) return;

        Material support = player.worldObj.getBlock(
                MathHelper.floor_double(player.posX),
                MathHelper.floor_double(player.boundingBox.minY - 0.01D),
                MathHelper.floor_double(player.posZ)).getMaterial();
        if (waterTimer && support != Material.water && !player.isInsideOfMaterial(Material.water)) {
            clearFluidWalkingTimer(state, WATER_WALK_REMAINING, WATER_WALK_LAST_TICK, WATER_WALK_LAST_ALLOWED);
        }
        if (lavaTimer && support != Material.lava && !player.isInsideOfMaterial(Material.lava)) {
            clearFluidWalkingTimer(state, LAVA_WALK_REMAINING, LAVA_WALK_LAST_TICK, LAVA_WALK_LAST_ALLOWED);
        }
    }

    private static void clearFluidWalkingTimer(NBTTagCompound state, String remainingKey, String lastTickKey,
                                               String lastAllowedKey) {
        state.removeTag(remainingKey);
        state.removeTag(lastTickKey);
        state.removeTag(lastAllowedKey);
    }

    private static void updateBreathing(EntityPlayer player, InventoryArtifacts inventory) {
        AccessoryLoadout loadout = inventory.getLoadout();
        boolean diving = loadout.has(AccessoryLoadout.DIVING);
        NBTTagCompound state = TAUtils.runtimeState(player);
        if (!state.hasKey("DivingAir")) state.setInteger("DivingAir", ModConfig.terraArtsDivingGearExtraAirTicks);
        if (!diving || !player.isInsideOfMaterial(Material.water)) {
            state.setInteger("DivingAir", ModConfig.terraArtsDivingGearExtraAirTicks);
            return;
        }
        int reserve = state.getInteger("DivingAir");
        if (player.getAir() < 300 && reserve > 0) {
            player.setAir(player.getAir() + 1);
            state.setInteger("DivingAir", reserve - 1);
        }
    }

    private static void updateLavaCharm(EntityPlayer player, InventoryArtifacts inventory) {
        AccessoryLoadout loadout = inventory.getLoadout();
        if (!loadout.has(AccessoryLoadout.LAVA_CHARM) && !loadout.has(AccessoryLoadout.LAVA_WALK)) return;
        NBTTagCompound state = TAUtils.runtimeState(player);
        if (!state.hasKey("LavaTicks")) state.setInteger("LavaTicks", ModConfig.terraArtsLavaCharmProtectionTicks);
        if (player.isInsideOfMaterial(Material.lava) || player.isBurning()) {
            int remaining = state.getInteger("LavaTicks");
            if (remaining > 0) {
                state.setInteger("LavaTicks", remaining - 1);
            }
        } else if (state.getInteger("LavaTicks") < ModConfig.terraArtsLavaCharmProtectionTicks) {
            state.setInteger("LavaTicks", state.getInteger("LavaTicks") + 1);
        }
    }

    static void updateSwimming(EntityPlayer player, InventoryArtifacts inventory) {
        if (!player.isInsideOfMaterial(Material.water) || !inventory.getLoadout().has(AccessoryLoadout.SWIM)) return;
        double horizontalSpeedSq = player.motionX * player.motionX + player.motionZ * player.motionZ;
        if (horizontalSpeedSq < 0.36D) {
            player.motionX *= 1.08D;
            player.motionZ *= 1.08D;
        }
    }

    static void updateIceSkates(EntityPlayer player, InventoryArtifacts inventory) {
        if (!inventory.getLoadout().has(AccessoryLoadout.ICE_SKATES)) return;
        Block below = player.worldObj.getBlock(MathHelper.floor_double(player.posX),
                MathHelper.floor_double(player.boundingBox.minY) - 1, MathHelper.floor_double(player.posZ));
        double speedSq = player.motionX * player.motionX + player.motionZ * player.motionZ;
        if (below instanceof BlockIce && player.onGround && speedSq < 0.64D) {
            player.motionX *= 1.08D;
            player.motionZ *= 1.08D;
        }
    }

}
