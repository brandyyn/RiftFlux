package com.voidsrift.riftflux.bundles;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import makamys.satchels.item.CarrierColor;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.client.resources.I18n;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

/** The 1.17 bundle: holds up to 64 occupancy units of mixed items, filled and emptied by right-clicking in inventories. */
public class ItemBundle extends Item {
    public static final int BAR_COLOR = 0x6666FF;

    private IIcon iconFilled;
    private IIcon iconDyed;
    private IIcon iconFilledDyed;

    public ItemBundle() {
        setMaxStackSize(1);
        setUnlocalizedName("riftflux.bundle");
        setCreativeTab(CreativeTabs.tabTools);
        setTextureName("riftflux:bundle");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        this.itemIcon = register.registerIcon("riftflux:bundle");
        this.iconFilled = register.registerIcon("riftflux:bundle_filled");
        this.iconDyed = register.registerIcon("riftflux:bundle_dyed");
        this.iconFilledDyed = register.registerIcon("riftflux:bundle_filled_dyed");
    }

    @Override
    public IIcon getIconIndex(ItemStack stack) {
        boolean filled = BundleContents.occupancy(stack) > 0;
        if (CarrierColor.hasColor(stack)) {
            return filled ? this.iconFilledDyed : this.iconDyed;
        }
        return filled ? this.iconFilled : this.itemIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int pass) {
        return CarrierColor.getColor(stack, 0xFFFFFF);
    }

    @Override
    public IIcon getIcon(ItemStack stack, int pass) {
        return getIconIndex(stack);
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (BundleContents.dropAll(stack, player)) {
            StatBase stat = StatList.objectUseStats[Item.getIdFromItem(this)];
            if (stat != null) {
                player.addStat(stat, 1);
            }
        }
        return stack;
    }

    @Override
    public boolean showDurabilityBar(ItemStack stack) {
        return BundleContents.occupancy(stack) > 0;
    }

    @Override
    public double getDurabilityForDisplay(ItemStack stack) {
        return 1.0D - Math.min(1 + 12 * BundleContents.occupancy(stack) / BundleContents.CAPACITY, 13) / 13.0D;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        tooltip.add(EnumChatFormatting.GRAY
                + I18n.format("item.riftflux.bundle.fullness", BundleContents.occupancy(stack), BundleContents.CAPACITY));
    }

    /** Right-click with this bundle held on the cursor, on {@code slot}. */
    boolean onStackClicked(ItemStack bundle, net.minecraft.inventory.Slot slot, EntityPlayer player) {
        ItemStack inSlot = slot.getStack();
        if (inSlot == null) {
            ItemStack removed = BundleContents.removeFirst(bundle);
            if (removed != null) {
                ItemStack rest = BundleSlots.insert(slot, removed);
                if (rest != null) {
                    rest.stackSize -= BundleContents.add(bundle, rest);
                    // Only reachable when the stack can no longer go back (its item was blacklisted after being stored).
                    if (rest.stackSize > 0 && !player.worldObj.isRemote) {
                        player.dropPlayerItemWithRandomChoice(rest, true);
                    }
                }
            }
        } else if (BundleContents.canAccept(inSlot)) {
            int fits = (BundleContents.CAPACITY - BundleContents.occupancy(bundle)) / BundleContents.itemOccupancy(inSlot);
            ItemStack taken = fits > 0 ? BundleSlots.takeRange(slot, inSlot.stackSize, fits, player) : null;
            if (taken != null) {
                BundleContents.add(bundle, taken);
            }
        }
        return true;
    }

    /** Right-click on this bundle in {@code slot}, with {@code cursor} (possibly null) held. */
    boolean onClicked(ItemStack bundle, ItemStack cursor, net.minecraft.inventory.Slot slot, EntityPlayer player) {
        if (!BundleSlots.canTakePartial(slot, player)) {
            return false;
        }
        if (cursor == null) {
            ItemStack removed = BundleContents.removeFirst(bundle);
            if (removed != null) {
                player.inventory.setItemStack(removed);
            }
        } else {
            cursor.stackSize -= BundleContents.add(bundle, cursor);
            if (cursor.stackSize <= 0) {
                player.inventory.setItemStack(null);
            }
        }
        return true;
    }
}
