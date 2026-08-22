package terraWorld.terraArts.Utils;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.block.Block;
import net.minecraft.block.BlockIce;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraft.nbt.NBTTagCompound;
import terraWorld.terraArts.API.IArtifact;
import terraWorld.terraArts.Common.Inventory.AccessoryLoadout;
import terraWorld.terraArts.Common.Inventory.InventoryArtifacts;

public final class TAPlayerTickHandler {
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.START && !event.player.worldObj.isRemote) TAUtils.drainServerActions();
        if (event.phase != TickEvent.Phase.END || event.player.worldObj.isRemote) return;
        EntityPlayer player = event.player;
        InventoryArtifacts inventory = TAUtils.getInventory(player);

        if (player.onGround || player.isInWater() || player.isOnLadder()) TAUtils.resetGroundState(player);
        if (inventory.getLoadout().has(AccessoryLoadout.HERMES_SPEED)) TAUtils.updateHermesSpeed(player);
        updateCleanse(player, inventory);
        updateFluidWalking(player, inventory);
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
        if (loadout.has(AccessoryLoadout.ANKH_CLEANSE)) {
            IntArrayList badEffects = new IntArrayList();
            for (Object value : player.getActivePotionEffects()) {
                PotionEffect effect = (PotionEffect) value;
                int id = effect.getPotionID();
                Potion potion = id >= 0 && id < Potion.potionTypes.length ? Potion.potionTypes[id] : null;
                if (potion != null && potion.isBadEffect()) badEffects.add(id);
            }
            for (int i = 0; i < badEffects.size(); i++) player.removePotionEffect(badEffects.getInt(i));
        }
        if (loadout.has(AccessoryLoadout.FIRE_CLEANSE) && player.isBurning()) player.extinguish();
    }

    static void updateFluidWalking(EntityPlayer player, InventoryArtifacts inventory) {
        if (player.isSneaking()) return;
        AccessoryLoadout loadout = inventory.getLoadout();
        boolean water = loadout.has(AccessoryLoadout.WATER_WALK);
        boolean lava = loadout.has(AccessoryLoadout.LAVA_WALK);
        if (!water && !lava) return;
        int y = MathHelper.floor_double(player.boundingBox.minY - 0.05D);
        int x = MathHelper.floor_double(player.posX);
        int z = MathHelper.floor_double(player.posZ);
        Material material = player.worldObj.getBlock(x, y, z).getMaterial();
        if ((material != Material.water || !water) && (material != Material.lava || !lava)) return;
        double surface = y + 1.0D;
        if (player.boundingBox.minY < surface - 0.18D || player.boundingBox.minY > surface + 0.35D) return;
        if (player.motionY <= 0.0D) {
            player.setPosition(player.posX, surface, player.posZ);
            player.motionY = 0.0D;
            player.onGround = true;
            player.fallDistance = 0.0F;
        }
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
        if (loadout.has(AccessoryLoadout.JELLY_LIGHT)) {
            player.addPotionEffect(new PotionEffect(Potion.nightVision.id, 220, 0, true));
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
                player.addPotionEffect(new PotionEffect(Potion.fireResistance.id, 10, 0, true));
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
