package com.voidsrift.riftflux.vortex.item;

import com.voidsrift.riftflux.vortex.client.texture.StarmetalTexture;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import java.util.List;

public class ItemStarmetalPickaxe extends ItemPickaxe {
    public ItemStarmetalPickaxe(ToolMaterial material) {
        super(material);
        setCreativeTab(CreativeTabs.tabTools);
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return EnumChatFormatting.LIGHT_PURPLE + super.getItemStackDisplayName(stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        itemIcon = StarmetalTexture.register(register, getIconString());
    }

    @Override
    @SuppressWarnings("rawtypes")
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        StarmetalToolHelper.addInformation(list);
    }
}
