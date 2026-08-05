package net.nmccoy.legendgear.legacy.items;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.entities.EntityEarthMedallion;

public class EarthMedallion extends ItemMedallion {

    public EarthMedallion() {
        this.setUnlocalizedName("earthMedallion");
    }

    @Override
    public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
        if (!player.capabilities.isCreativeMode) {
            --stack.stackSize;
        }

        world.playSoundAtEntity(player, "random.bow", 0.5F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));

        if (!world.isRemote) {
            world.spawnEntityInWorld(new EntityEarthMedallion(world, player));
        }

        return stack;
    }
}
