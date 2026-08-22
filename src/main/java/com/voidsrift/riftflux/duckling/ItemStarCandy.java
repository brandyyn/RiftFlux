package com.voidsrift.riftflux.duckling;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;
import net.nmccoy.legendgear.item.RandomFoodPotionEffectHelper;
import com.voidsrift.riftflux.sparklestone.SparkleBlockHelper;

public class ItemStarCandy extends ItemFood {
    public ItemStarCandy() {
        super(2, 0.3F, false);
        this.setAlwaysEdible();
        this.setTextureName(DucklingContent.MODID + ":star_candy");
        this.setUnlocalizedName("star_candy");
        this.setCreativeTab(CreativeTabs.tabFood);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
            int side, float hitX, float hitY, float hitZ) {
        if (!player.canPlayerEdit(x, y, z, side, stack)
                || !SparkleBlockHelper.canDecorate(world, x, y, z)) {
            return false;
        }
        if (!world.isRemote && SparkleBlockHelper.decorate(world, x, y, z)) {
            world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D,
                    "legendgear:mysterySparkle", 0.35F, 1.0F);
            if (!player.capabilities.isCreativeMode && --stack.stackSize <= 0) {
                player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
            }
            player.inventory.markDirty();
        }
        player.swingItem();
        return true;
    }

    @Override
    protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
        super.onFoodEaten(stack, world, player);
        if (world == null || world.isRemote || player == null) {
            return;
        }

        PotionEffect effect = RandomFoodPotionEffectHelper.getRandomConfiguredEffect(world, ModConfig.legendGearSweetSnackPotionEffects);
        if (effect != null) {
            player.addPotionEffect(effect);
        }
    }
}
