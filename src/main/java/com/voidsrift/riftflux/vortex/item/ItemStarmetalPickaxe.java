package com.voidsrift.riftflux.vortex.item;

import com.voidsrift.riftflux.vortex.client.texture.StarmetalTexture;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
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
    public void onCreated(ItemStack stack, World world, EntityPlayer player) {
        StarmetalToolHelper.ensureStarSparkle(stack);
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean held) {
        if (world == null || !world.isRemote) {
            StarmetalToolHelper.ensureStarSparkle(stack);
        }
        super.onUpdate(stack, world, entity, slot, held);
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void getSubItems(net.minecraft.item.Item item, CreativeTabs tab, List list) {
        ItemStack stack = new ItemStack(this);
        StarmetalToolHelper.ensureStarSparkle(stack);
        list.add(stack);
    }
}
