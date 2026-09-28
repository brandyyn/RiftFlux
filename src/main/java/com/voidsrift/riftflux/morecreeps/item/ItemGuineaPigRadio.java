package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.entity.EntityCreepBase;
import com.voidsrift.riftflux.morecreeps.entity.EntityGuineaPig;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;

/**
 * Calls every loaded guinea pig the player owns onto the player's shoulders, or drops them again. The 1.12.2
 * {@code IGuineaPigPickedUp} item capability is the boolean {@code PickedUp} tag on the stack.
 */
public class ItemGuineaPigRadio extends CreepsItem {
    public static final String PICKED_UP_TAG = "PickedUp";

    public ItemGuineaPigRadio() {
        super("guinea_pig_radio", "ggpigradio");
        setMaxStackSize(1);
    }

    public static boolean isPickedUp(ItemStack stack) {
        return stack.hasTagCompound() && stack.getTagCompound().getBoolean(PICKED_UP_TAG);
    }

    public static void setPickedUp(ItemStack stack, boolean pickedUp) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        tag.setBoolean(PICKED_UP_TAG, pickedUp);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (player.isSneaking()) {
            return stack;
        }

        if (player.ridingEntity != null) {
            // 1.12.2 sent this from both sides, printing it twice in single player.
            if (!world.isRemote) {
                player.addChatMessage(new ChatComponentTranslation("item.morecreeps.guinea_pig_radio.riding"));
            }
            return stack;
        }

        if (isPickedUp(stack)) {
            player.playSound(CreepsSounds.guineaPigUnmountSound, 1.0F, 1.0F);
            if (!world.isRemote) {
                dropGuineaPigs(player);
            }
            setPickedUp(stack, false);
        } else {
            player.playSound(CreepsSounds.guineaPigRadioSound, 1.0F, 1.0F);
            if (!world.isRemote) {
                pickUpGuineaPigs(world, player);
            }
            setPickedUp(stack, true);
        }
        return stack;
    }

    /** 1.7.10 entities carry one rider, so the pigs dismount from the player's whole rider chain. */
    private static void dropGuineaPigs(EntityPlayer player) {
        List<EntityGuineaPig> riders = new ArrayList<EntityGuineaPig>();
        for (Entity rider = player.riddenByEntity; rider != null && rider != player; rider = rider.riddenByEntity) {
            if (rider instanceof EntityGuineaPig) {
                riders.add((EntityGuineaPig) rider);
            }
        }
        for (EntityGuineaPig guineaPig : riders) {
            guineaPig.dismountRidingEntity();
            // 1.2.5 cancelled the fall from the shoulders.
            guineaPig.fallDistance = -25.0F;
        }
    }

    /**
     * 1.2.5 called every tamed, following (wander state 0) guinea pig within 50 blocks that was not riding
     * anything; only the player's own pigs answer. Each pig stacks onto the top of the player's rider chain.
     */
    private static void pickUpGuineaPigs(World world, EntityPlayer player) {
        @SuppressWarnings("unchecked")
        List<EntityGuineaPig> nearby = world.getEntitiesWithinAABB(EntityGuineaPig.class, player.boundingBox.expand(50.0D, 50.0D, 50.0D));
        List<EntityGuineaPig> guineaPigs = new ArrayList<EntityGuineaPig>();
        for (EntityGuineaPig guineaPig : nearby) {
            if (!guineaPig.isDead && guineaPig.isTamed() && guineaPig.isPlayerOwner(player) && guineaPig.getWanderState() == 0
                    && !guineaPig.isRiding()) {
                guineaPigs.add(guineaPig);
            }
        }

        for (EntityGuineaPig guineaPig : guineaPigs) {
            guineaPig.copyLocationAndAnglesFrom(player);
            guineaPig.startRiding(EntityCreepBase.getTopRider(player), true);
            guineaPig.playSound(CreepsSounds.guineaPigMountSound, 1.0F, 1.0F);
        }
    }
}
