package com.voidsrift.riftflux.fishing;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;

/** Collection item preserving each catch as metadata with a dedicated icon. */
public final class ItemToontownFish extends Item {
    @SideOnly(Side.CLIENT)
    private IIcon[] fishIcons;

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
        if (fish == null) {
            return StatCollector.translateToLocal("item.riftflux.toontown_fish.unknown.name");
        }
        String name = StatCollector.translateToLocal("item.riftflux.toontown_fish." + getTranslationId(fish) + ".name");
        return FishingCatalog.getRarityColor(fish) + name + EnumChatFormatting.RESET;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        FishingCatch fish = FishingCatalog.get(stack == null ? 0 : stack.getItemDamage());
        if (fish == null) {
            return;
        }
        String rarityName = StatCollector.translateToLocal("fishing.rarity." + fish.rarity);
        String coloredRarity = FishingCatalog.getRarityColor(fish)
                + rarityName
                + EnumChatFormatting.RESET;
        String rarityLine = StatCollector.translateToLocalFormatted("fishing.tooltip.rarity", coloredRarity);
        list.add(EnumChatFormatting.WHITE + rarityLine + EnumChatFormatting.RESET);
    }

    private static String getTranslationId(FishingCatch fish) {
        return fish.id.startsWith("classic_") ? fish.id.substring("classic_".length()) : fish.id;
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
        if (this.fishIcons != null && metadata >= 0 && metadata < this.fishIcons.length) {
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
