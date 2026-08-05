package net.nmccoy.legendgear.legacy.items;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.LegendGear;

import java.util.List;

public class ItemRockCandy extends Item {

    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public ItemRockCandy() {
        this.setHasSubtypes(true);
        this.setMaxStackSize(1);
        this.setCreativeTab(CreativeTabs.tabFood);
        this.setUnlocalizedName("rockCandy0");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister iconRegister) {
        this.icons = new IIcon[5];
        for (int i = 0; i < this.icons.length; i++) {
            this.icons[i] = iconRegister.registerIcon("legendgear:rock_candy_" + i);
        }
        this.itemIcon = this.icons[0];
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return "item.rockCandy" + stack.getItemDamage();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        int index = Math.max(0, Math.min(damage, this.icons.length - 1));
        return this.icons[index];
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 32;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.eat;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        player.setItemInUse(stack, this.getMaxItemUseDuration(stack));
        return stack;
    }

    @Override
    public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
        world.playSoundAtEntity(player, "random.burp", 0.5F, world.rand.nextFloat() * 0.1F + 0.9F);
        player.getFoodStats().addStats(1, 0.0F);
        if (!world.isRemote) {
            player.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 15 * 20, 2));
            int damage = stack.getItemDamage();
            if (damage == 1) {
                player.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 15 * 20, 0));
            }
            if (damage == 3) {
                player.addPotionEffect(new PotionEffect(Potion.digSpeed.id, 15 * 20, 3));
            }
            if (damage == 2) {
                player.addPotionEffect(new PotionEffect(Potion.jump.id, 15 * 20, 1));
            }
            if (damage == 4) {
                player.addPotionEffect(new PotionEffect(Potion.resistance.id, 15 * 20, 3));
            }
        }
        return new ItemStack(Items.stick);
    }

    @Override
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        list.add(new ItemStack(this, 1, 1));
        list.add(new ItemStack(this, 1, 3));
        list.add(new ItemStack(this, 1, 2));
        list.add(new ItemStack(this, 1, 4));
    }

    @Override
    public CreativeTabs[] getCreativeTabs() {
        return new CreativeTabs[]{this.getCreativeTab(), LegendGear.creativeTab};
    }
}
