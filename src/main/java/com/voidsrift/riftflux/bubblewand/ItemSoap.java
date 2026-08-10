package com.voidsrift.riftflux.bubblewand;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public final class ItemSoap extends ItemFood {
    public ItemSoap() {
        super(0, 0.1F, false);
        this.setAlwaysEdible();
        this.setUnlocalizedName("riftflux.soap");
        this.setTextureName("riftflux:soap");
        this.setCreativeTab(CreativeTabs.tabMaterials);
    }

    @Override
    protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
        super.onFoodEaten(stack, world, player);
        if (!world.isRemote) {
            player.addPotionEffect(new PotionEffect(Potion.confusion.id, 120, 2));
        }
    }
}
