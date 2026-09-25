package com.voidsrift.riftflux.vortex.item;

import com.voidsrift.riftflux.vortex.client.texture.StarmetalTexture;
import com.voidsrift.riftflux.terramine.TerraMineChestLockInfo;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import java.util.List;

public class ItemStarmetal extends Item {
    public ItemStarmetal() {
        setCreativeTab(CreativeTabs.tabMaterials);
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return EnumChatFormatting.LIGHT_PURPLE + super.getItemStackDisplayName(stack);
    }

    @Override
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        if (stack != null && stack.getItem() == ModItems.starmetalLumps) {
            tooltip.add(TerraMineChestLockInfo.getTierColor(2)
                    + "Made with the power of magic and fallen stars");
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        itemIcon = StarmetalTexture.register(register, getIconString());
    }
}
