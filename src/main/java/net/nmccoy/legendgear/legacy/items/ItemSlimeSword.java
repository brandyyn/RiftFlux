package net.nmccoy.legendgear.legacy.items;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.nmccoy.legendgear.legacy.LegendGear;

public class ItemSlimeSword extends ItemSword {

    public ItemSlimeSword() {
        super(LegendGear.toolMaterialSlimeball);
        this.setUnlocalizedName("slimeSword");
        this.setTextureName("legendgear:slime_sword");
        this.setCreativeTab(CreativeTabs.tabCombat);
    }

    @Override
    public float func_150931_i() {
        return 1.0F;
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        boolean result = super.hitEntity(stack, target, attacker);
        if (attacker instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) attacker;
            if (!player.worldObj.isRemote) {
                player.worldObj.playSoundAtEntity(target, "mob.slime.small", 1.0F, 0.7F + itemRand.nextFloat() * 0.5F);
                target.addPotionEffect(new PotionEffect(Potion.confusion.id, 20));
                target.heal(1.0F);
                target.hurtResistantTime = target.maxHurtResistantTime;
            }
        }
        return result;
    }

    @Override
    public CreativeTabs[] getCreativeTabs() {
        return new CreativeTabs[]{this.getCreativeTab(), LegendGear.creativeTab};
    }
}
