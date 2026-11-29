package com.voidsrift.riftflux.occultwhispers;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

final class WaystoneParchment extends Item {
    @SideOnly(Side.CLIENT)
    private IIcon writtenIcon;

    private WaystoneParchment() {
        setUnlocalizedName("riftflux.occultwhispers.waystone_parchment");
        setTextureName("riftflux:occultwhispers/parchment_empty");
        setCreativeTab(CreativeTabs.tabTools);
        setMaxStackSize(16);
    }

    static void register() {
        Item parchment = new WaystoneParchment();
        GameRegistry.registerItem(parchment, "occultwhispers_waystone_parchment");
        GameRegistry.addShapelessRecipe(new ItemStack(parchment), Items.paper, Items.feather);
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z,
            int side, float hitX, float hitY, float hitZ) {
        if (!player.isSneaking()) {
            return false;
        }
        if (world.isRemote) {
            return true;
        }
        if (!player.inventory.hasItem(Items.feather) || !player.inventory.hasItem(Items.dye)) {
            CultStatue.tell(player, "waystone.ingredients");
            return true;
        }
        if (!player.capabilities.isCreativeMode) {
            player.inventory.consumeInventoryItem(Items.dye);
        }
        ItemStack written = stack;
        if (stack.stackSize > 1) {
            written = stack.splitStack(1);
        }
        NBTTagCompound tag = written.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            written.setTagCompound(tag);
        }
        tag.setInteger("PosX", x);
        tag.setInteger("PosY", y);
        tag.setInteger("PosZ", z);
        tag.setInteger("PosD", world.provider.dimensionId);
        if (written != stack && !player.inventory.addItemStackToInventory(written)) {
            player.dropPlayerItemWithRandomChoice(written, false);
        }
        world.playSoundAtEntity(player, "random.pop", 1.0F, 1.0F);
        return true;
    }

    static boolean isBound(ItemStack stack) {
        if (stack == null || !(stack.getItem() instanceof WaystoneParchment)) {
            return false;
        }
        NBTTagCompound tag = stack.getTagCompound();
        return tag != null && tag.hasKey("PosX", 3) && tag.hasKey("PosY", 3)
                && tag.hasKey("PosZ", 3) && tag.hasKey("PosD", 3);
    }

    static int firstBoundSlot(EntityPlayer player) {
        for (int slot = 0; slot < player.inventory.mainInventory.length; slot++) {
            if (isBound(player.inventory.mainInventory[slot])) {
                return slot;
            }
        }
        return -1;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister icons) {
        super.registerIcons(icons);
        writtenIcon = icons.registerIcon("riftflux:occultwhispers/parchment");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconIndex(ItemStack stack) {
        return isBound(stack) ? writtenIcon : itemIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(ItemStack stack, int pass) {
        return getIconIndex(stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        lines.add(StatCollector.translateToLocal("tooltip.riftflux.occultwhispers.waystone_parchment"));
        if (isBound(stack)) {
            NBTTagCompound tag = stack.getTagCompound();
            lines.add(StatCollector.translateToLocalFormatted("tooltip.riftflux.occultwhispers.waystone_location",
                    tag.getInteger("PosD"), tag.getInteger("PosX"), tag.getInteger("PosY"), tag.getInteger("PosZ")));
        }
    }
}
