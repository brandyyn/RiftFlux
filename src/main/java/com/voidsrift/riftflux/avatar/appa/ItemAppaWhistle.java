package com.voidsrift.riftflux.avatar.appa;

import com.voidsrift.riftflux.Constants;
import com.voidsrift.riftflux.pets.ItemPetOcarina;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;

public final class ItemAppaWhistle extends ItemPetOcarina {
    private IIcon whistleIcon;

    public ItemAppaWhistle() {
        this.setUnlocalizedName("riftflux.appa_whistle");
        this.setHasSubtypes(false);
        this.setCreativeTab(CreativeTabs.tabTools);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        this.whistleIcon = register.registerIcon(Constants.MODID + ":avatar/appa_whistle");
        this.itemIcon = this.whistleIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return this.whistleIcon;
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        return "item.riftflux.appa_whistle";
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        String base = StatCollector.translateToLocal(this.getUnlocalizedName(stack) + ".name");
        String petName = getLinkedPetName(stack);
        return EnumChatFormatting.AQUA
                + (petName.isEmpty() ? base : base + " - " + petName)
                + EnumChatFormatting.RESET;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        list.add(new ItemStack(item));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        if (getLinkedPetUuid(stack) != null) {
            tooltip.add(EnumChatFormatting.AQUA + getLinkedPetName(stack));
        }
        tooltip.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.scrouch_right_click_appa_to_bond", EnumChatFormatting.GRAY));
        if (getLinkedPetUuid(stack) != null) {
            tooltip.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.shold_right_click_call_appa", EnumChatFormatting.GRAY));
            tooltip.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.scrouch_and_hold_right_click_appa_send_home", EnumChatFormatting.GRAY));
            tooltip.add(net.minecraft.util.StatCollector.translateToLocalFormatted("text.riftflux.ssneak_right_click_block_twice_set_home", EnumChatFormatting.GRAY));
        }
    }

    @Override
    protected boolean canBondTo(EntityLivingBase target) {
        return target instanceof EntityBison;
    }

    @Override
    protected String getBondItemNameKey() {
        return "text.riftflux.bond_item.appa_whistle";
    }
}
