package com.voidsrift.riftflux.morecreeps.item;

import com.voidsrift.riftflux.morecreeps.entity.EntityHorseHead;
import com.voidsrift.riftflux.morecreeps.sound.CreepsSounds;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class ItemHorseHeadGem extends CreepsItem {
    public ItemHorseHeadGem() {
        super("horse_head_gem", "horseheadgem");
        setMaxStackSize(16);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        stack.stackSize--;
        player.swingItem();
        player.playSound(CreepsSounds.horseHeadGemSound, 1.0F, 1.0F);
        if (!world.isRemote) {
            double d = -MathHelper.sin((player.rotationYaw * (float) Math.PI) / 180.0F);
            double d1 = MathHelper.cos((player.rotationYaw * (float) Math.PI) / 180.0F);
            EntityHorseHead horseHead = new EntityHorseHead(world);
            // 1.2.5 spawned it one block above the eyes (boundingBox.minY is the feet on both sides).
            horseHead.setLocationAndAngles(player.posX + d, player.boundingBox.minY + 1.62D + 1.0D, player.posZ + d1, player.rotationYaw, 0.0F);
            horseHead.determineBaseTexture();
            horseHead.setInitialHealth();
            world.spawnEntityInWorld(horseHead);
        }
        return stack;
    }
}
