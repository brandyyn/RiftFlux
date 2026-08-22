package com.voidsrift.riftflux.vortex.hexxitgear.item;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import rpgInventory.item.armor.ItemRpgCape;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** RPGInventory-compatible Hexxit cape; equips into its canonical cape slot. */
public final class ItemHexxitCape extends ItemRpgCape {
    public ItemHexxitCape(String capeTexture, String unlocalizedName) {
        super(-1, -1, capeTexture, unlocalizedName);
        setCreativeTab(CreativeTabs.tabCombat);
        setMaxStackSize(1);
    }

    /** RPGInventory owns cape storage; leave item in hand when that module is disabled. */
    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (player == null || PlayerRpgInventory.get(player) == null) {
            return stack;
        }
        return super.onItemRightClick(stack, world, player);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        itemIcon = register.registerIcon(getIconString());
    }
}
