package com.voidsrift.riftflux.ferrets;

import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemRecord;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** Buttercup record ported from Ferret Mod 1.0. */
public class ItemButtercupMusicDisc extends ItemRecord {
    public ItemButtercupMusicDisc() {
        super("buttercupmusicdisc");
        setUnlocalizedName("buttercupmusicdisc");
        setTextureName(FerretsContent.MODID + ":record");
        setCreativeTab(CreativeTabs.tabMisc);
    }

    @Override
    public ResourceLocation getRecordResource(String name) {
        return new ResourceLocation(FerretsContent.MODID, "ferret.buttercup");
    }

    @Override
    public void addInformation(ItemStack stack, net.minecraft.entity.player.EntityPlayer player, List list, boolean advanced) {
        super.addInformation(stack, player, list, advanced);
        list.add("By Jack Stauber");
    }
}
