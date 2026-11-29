package com.voidsrift.riftflux.amethyst;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

/** Amethyst shard; damage is the colour. */
public class ItemAmethystShard extends Item {
    @SideOnly(Side.CLIENT)
    private IIcon greyIcon;

    public ItemAmethystShard() {
        setHasSubtypes(true);
        setMaxDamage(0);
        setUnlocalizedName("riftflux.amethyst_shard");
        setCreativeTab(CreativeTabs.tabMaterials);
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return AmethystColor.displayName(getUnlocalizedName(), stack.getItemDamage());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        itemIcon = register.registerIcon("riftflux:amethyst/amethyst_shard");
        greyIcon = register.registerIcon("riftflux:amethyst/amethyst_shard_grey");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return AmethystColor.isNatural(AmethystColor.clamp(damage)) ? itemIcon : greyIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        return AmethystColor.tint(stack.getItemDamage());
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (int color = 0; color < AmethystColor.COUNT; color++) {
            list.add(new ItemStack(item, 1, color));
        }
    }
}
