package com.voidsrift.riftflux.occultwhispers;

import java.util.List;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.ChestGenHooks;

final class Picatrix extends Item {
    private final Item page;

    private Picatrix(Item page) {
        this.page = page;
        setUnlocalizedName("riftflux.occultwhispers.picatrix");
        setTextureName("riftflux:occultwhispers/Dat_Picatrix");
        setCreativeTab(CreativeTabs.tabTools);
        setMaxStackSize(1);
        setMaxDamage(40);
    }

    static void register() {
        Item page = new Item().setUnlocalizedName("riftflux.occultwhispers.picatrix_page")
                .setTextureName("riftflux:occultwhispers/picpage").setCreativeTab(CreativeTabs.tabMaterials);
        Picatrix book = new Picatrix(page);
        GameRegistry.registerItem(page, "occultwhispers_picatrix_page");
        GameRegistry.registerItem(book, "occultwhispers_picatrix");
        ItemStack loot = new ItemStack(book);
        OccultWhispersContent.addLoot(ChestGenHooks.VILLAGE_BLACKSMITH, loot.copy(), 14);
        OccultWhispersContent.addLoot(ChestGenHooks.STRONGHOLD_LIBRARY, loot.copy(), 40);
        OccultWhispersContent.addLoot(ChestGenHooks.DUNGEON_CHEST, loot.copy(), 5);
        OccultWhispersContent.addLoot(ChestGenHooks.PYRAMID_DESERT_CHEST, loot.copy(), 10);
        OccultWhispersContent.addLoot(ChestGenHooks.PYRAMID_JUNGLE_CHEST, loot.copy(), 10);
        OccultWhispersContent.addLoot(ChestGenHooks.BONUS_CHEST, loot.copy(), 5);
        OccultWhispersContent.addLoot(ChestGenHooks.MINESHAFT_CORRIDOR, loot.copy(), 3);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.picatrix.read"));
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.picatrix.cut"));
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote) {
            return stack;
        }
        if (player.isSneaking()) {
            if (!player.inventory.hasItem(Items.shears)) {
                CultStatue.tell(player, "picatrix.need_shears");
                return stack;
            }
            ItemStack cutPage = new ItemStack(page);
            if (!player.inventory.addItemStackToInventory(cutPage)) {
                player.dropPlayerItemWithRandomChoice(cutPage, false);
            }
            stack.damageItem(21, player);
            return stack;
        }
        OccultWhispersPlayerData data = OccultWhispersPlayerData.get(player);
        int gain = Math.min(Integer.MAX_VALUE - data.knowledge, 3 + world.rand.nextInt(3));
        if (gain > 0) {
            data.knowledge += gain;
            stack.damageItem(11, player);
        }
        CultStatue.tell(player, "picatrix.knowledge", data.knowledge);
        return stack;
    }
}
