package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.entity.EntityDiscoMole;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import java.util.List;

/**
 * 1.2.5 BoomBox: plays a disco tune (at most every 70 ticks). Disco Moles within 10 blocks cannot stand the music:
 * each takes 1-5 damage, hops and catches fire for 3 seconds.
 */
public class ItemBoomBox extends CreepsItem {
    private static final String BOOMBOX_SOUND = "morecreeps:boombox";
    private static final int MUSIC_DELAY = 70;
    /**
     * World time of the last tune, kept on the stack. 1.2.5 kept the delay in one field of the Item, shared by every
     * boombox of every player.
     */
    private static final String LAST_PLAYED_TAG = "LastPlayed";

    public ItemBoomBox() {
        super("boom_box", "boombox");
        setMaxStackSize(1);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        long now = world.getTotalWorldTime();
        NBTTagCompound tag = stack.getTagCompound();
        if (tag != null && tag.hasKey(LAST_PLAYED_TAG)) {
            long last = tag.getLong(LAST_PLAYED_TAG);
            if (now >= last && now - last <= MUSIC_DELAY) {
                return stack;
            }
        }

        player.swingItem();
        if (world.isRemote) {
            return stack;
        }

        if (tag == null) {
            tag = new NBTTagCompound();
            stack.setTagCompound(tag);
        }
        tag.setLong(LAST_PLAYED_TAG, now);

        world.playSoundEffect(player.posX, player.posY, player.posZ, BOOMBOX_SOUND, 1.0F,
                (itemRand.nextFloat() - itemRand.nextFloat()) * 0.2F + 1.0F);

        AxisAlignedBB area = AxisAlignedBB.getBoundingBox(player.posX, player.posY, player.posZ,
                player.posX + 1.0D, player.posY + 1.0D, player.posZ + 1.0D).expand(10.0D, 10.0D, 10.0D);
        @SuppressWarnings("unchecked")
        List<EntityDiscoMole> moles = world.getEntitiesWithinAABB(EntityDiscoMole.class, area);
        for (int i = 0; i < moles.size(); i++) {
            EntityDiscoMole mole = moles.get(i);
            // 1.2.5 subtracted the health directly, so a mole could die without dying; this is armour-piercing damage.
            mole.attackEntityFrom(DamageSource.causeIndirectMagicDamage(player, player), itemRand.nextInt(5) + 1);
            mole.motionY += 0.015F;
            mole.setFire(3);
        }
        return stack;
    }
}
