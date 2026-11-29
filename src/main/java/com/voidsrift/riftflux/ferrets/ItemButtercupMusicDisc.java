package com.voidsrift.riftflux.ferrets;

import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemRecord;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** Buttercup record ported from Ferret Mod 1.0. */
public class ItemButtercupMusicDisc extends ItemRecord {
    private static final ResourceLocation RECORD_RESOURCE =
            new ResourceLocation(FerretsContent.MODID, "ferret.buttercup");

    public ItemButtercupMusicDisc() {
        super("buttercupmusicdisc");
        setUnlocalizedName("buttercupmusicdisc");
        setTextureName(FerretsContent.MODID + ":record");
        setCreativeTab(CreativeTabs.tabMisc);
    }

    @Override
    public ResourceLocation getRecordResource(String name) {
        return RECORD_RESOURCE;
    }

    @Override
    public void addInformation(ItemStack stack, net.minecraft.entity.player.EntityPlayer player, List list, boolean advanced) {
        super.addInformation(stack, player, list, advanced);
        list.add(net.minecraft.util.StatCollector.translateToLocal("text.riftflux.by_jack_stauber"));
    }
}
