package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBaseOwnable;
import com.voidsrift.riftflux.morecreeps.entity.EntityGuineaPig;
import com.voidsrift.riftflux.morecreeps.entity.EntityHotdog;
import com.voidsrift.riftflux.morecreeps.entity.NewMobsBConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/**
 * 1.2.5 Pet Radio 5000: stacks every staying (wander state 0) tamed Guinea Pig and Hotdog within
 * {@link NewMobsBConfig#PET_RADIO_RANGE} blocks on the player's head; used again, drops the whole rider stack.
 *
 * <p>1.2.5 kept the picked-up state in a field of the single Item instance and gathered anybody's pets; the state is
 * the stack's {@code PickedUp} tag (as on the Guinea Pig Radio) and only the player's own pets answer.</p>
 */
public class ItemPetRadio extends CreepsItem {
    private static final String SOUND_PICKUP = "morecreeps:petradiopickup";
    private static final String SOUND_DROP = "morecreeps:petradiodrop";
    private static final String PICKED_UP_TAG = "PickedUp";

    public ItemPetRadio() {
        super("pet_radio", "petradio");
        setMaxStackSize(1);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (player.isSneaking()) {
            return stack;
        }
        if (player.ridingEntity != null) {
            if (!world.isRemote) {
                player.addChatMessage(new ChatComponentTranslation("item.morecreeps.pet_radio.riding"));
            }
            return stack;
        }
        if (world.isRemote) {
            return stack;
        }

        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }

        if (tag.getBoolean(PICKED_UP_TAG)) {
            tag.setBoolean(PICKED_UP_TAG, false);
            world.playSoundAtEntity(player, SOUND_DROP, 1.0F, 1.0F);
            dropRiders(player);
        } else {
            tag.setBoolean(PICKED_UP_TAG, true);
            world.playSoundAtEntity(player, SOUND_PICKUP, 1.0F, 1.0F);
            gatherPets(world, player);
        }
        return stack;
    }

    /** 1.2.5 dismounted the top of the player's rider stack 21 times; this empties the whole stack. */
    private static void dropRiders(EntityPlayer player) {
        List<Entity> riders = new ArrayList<Entity>();
        for (Entity rider = player.riddenByEntity; rider != null && rider != player && riders.size() < 20; rider = rider.riddenByEntity) {
            riders.add(rider);
        }
        for (int i = riders.size() - 1; i >= 0; i--) {
            Entity rider = riders.get(i);
            rider.fallDistance = -50.0F;
            rider.mountEntity(null);
            rider.fallDistance = -50.0F;
        }
    }

    private static void gatherPets(World world, EntityPlayer player) {
        double range = NewMobsBConfig.PET_RADIO_RANGE;
        AxisAlignedBB box = AxisAlignedBB.getBoundingBox(player.posX, player.posY, player.posZ,
                player.posX + 1.0D, player.posY + 1.0D, player.posZ + 1.0D).expand(range, range, range);
        List<?> list = world.getEntitiesWithinAABB(EntityCreepBaseOwnable.class, box);
        for (int i = 0; i < list.size(); i++) {
            EntityCreepBaseOwnable pet = (EntityCreepBaseOwnable) list.get(i);
            if (!(pet instanceof EntityGuineaPig || pet instanceof EntityHotdog) || !pet.isEntityAlive()
                    || pet.getWanderState() != 0 || !pet.isTamed() || !pet.isPlayerOwner(player) || pet.ridingEntity != null) {
                continue;
            }
            Entity top = EntityCreepBase.getTopRider(player);
            pet.rotationYaw = top.rotationYaw;
            pet.copyLocationAndAnglesFrom(top);
            pet.startRiding(top, true);
        }
    }
}
