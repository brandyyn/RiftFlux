package com.voidsrift.riftflux.occultwhispers;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

final class VowBook extends Item {
    private VowBook() {
        setUnlocalizedName("riftflux.occultwhispers.vow_book");
        setTextureName("riftflux:occultwhispers/vowbook");
        setCreativeTab(CreativeTabs.tabTools);
        setMaxStackSize(1);
        setMaxDamage(400);
    }

    static void register() {
        VowBook book = new VowBook();
        GameRegistry.registerItem(book, "occultwhispers_vow_book");
        GameRegistry.addRecipe(new ItemStack(book), "W", "B", "W", 'W', Items.nether_wart, 'B', Items.book);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.vow_book"));
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote) {
            OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
            if (data.cult.isEmpty() || data.faith <= 0) {
                CultStatue.tell(player, "vow_book.unaffiliated");
            } else if ("hephaestus".equals(data.cult)) {
                CultStatue.tell(player, "vow_book.smithing", data.faith);
            } else {
                ChatComponentTranslation cult = new ChatComponentTranslation(
                        "cult.riftflux.occultwhispers." + data.cult);
                CultStatue.tell(player, "vow_book.faith", cult, data.faith);
            }
        }
        return stack;
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, EntityPlayer player, Entity target) {
        if (!(target instanceof EntityLivingBase)) {
            return false;
        }
        if (!player.worldObj.isRemote
                && ((EntityLivingBase) target).isPotionActive(OccultWhispersConfig.eternalFirePotionId)) {
            CultStatue.tell(player, "vow_book.immolation");
        }
        return true;
    }
}
