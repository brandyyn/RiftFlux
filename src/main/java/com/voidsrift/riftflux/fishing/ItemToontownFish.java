package com.voidsrift.riftflux.fishing;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

/** Collection item preserving each catch as metadata with a dedicated icon. */
public final class ItemToontownFish extends Item {
    @SideOnly(Side.CLIENT)
    private IIcon[] fishIcons = new IIcon[0];

    public ItemToontownFish() {
        this.setHasSubtypes(true);
        this.setMaxDamage(0);
        this.setCreativeTab(CreativeTabs.tabFood);
        this.setUnlocalizedName("riftflux.toontown_fish");
        this.setTextureName("riftflux:toontown_fish_balloon_fish");
    }

    @Override
    public String getUnlocalizedName(ItemStack stack) {
        FishingCatch fish = FishingCatalog.get(stack == null ? 0 : stack.getItemDamage());
        return super.getUnlocalizedName() + "." + (fish == null ? "unknown" : fish.id);
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        FishingCatch fish = FishingCatalog.get(stack == null ? 0 : stack.getItemDamage());
        return fish == null ? "Fish" : fish.displayName;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        this.fishIcons = new IIcon[FishingCatalog.size()];
        for (int index = 0; index < this.fishIcons.length; index++) {
            this.fishIcons[index] = register.registerIcon(
                    "riftflux:toontown_fish_" + FishingCatalog.get(index).id
            );
        }
        this.itemIcon = this.fishIcons.length == 0 ? null : this.fishIcons[0];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int metadata) {
        if (metadata >= 0 && metadata < this.fishIcons.length) {
            return this.fishIcons[metadata];
        }
        return this.itemIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (int index = 0; index < FishingCatalog.size(); index++) {
            list.add(new ItemStack(item, 1, index));
        }
    }
}
