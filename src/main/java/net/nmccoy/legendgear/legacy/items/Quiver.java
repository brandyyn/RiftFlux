package net.nmccoy.legendgear.legacy.items;

import baubles.api.BaublesApi;
import baubles.api.BaubleType;
import baubles.api.expanded.IBaubleExpanded;
import com.voidsrift.riftflux.util.CaseInsensitiveString;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.nmccoy.legendgear.legacy.LegendGear;

import java.util.Arrays;

public class Quiver extends Item implements IBaubleExpanded {
    /** Mod presence is fixed after loading; resolved once instead of a map lookup per call. */
    private static final boolean BAUBLES_LOADED = com.voidsrift.riftflux.util.ModPresence.isLoaded("Baubles");
    private static final String ARROW_STACK_TAG = "RiftFluxArrowStack";
    private static final String ARROW_LOCK_TAG = "RiftFluxArrowLock";
    private static final String SKIP_CONTAINER_TAG = "RiftFluxQuiverSkipContainer";

    @SideOnly(Side.CLIENT)
    private IIcon[] digitIcons;
    @SideOnly(Side.CLIENT)
    private IIcon blankIcon;

    public Quiver() {
        this.setMaxStackSize(1);
        this.setCreativeTab(CreativeTabs.tabCombat);
        this.setUnlocalizedName("quiver");
        this.setFull3D();
    }

    /**
     * Baubles sync calls lifecycle methods on the item already in a slot when
     * the slot contents change.  The legacy quiver predates Baubles support,
     * so leaving it as a plain Item makes that sync path cast it to IBauble
     * and crash the client.  Quiver behavior is driven by its own inventory
     * and bow/ammo hooks; the Baubles callbacks only provide type-safe
     * integration.
     */
    @Override
    public BaubleType getBaubleType(ItemStack stack) {
        return BaubleType.BELT;
    }

    @Override
    public String[] getBaubleTypes(ItemStack stack) {
        return new String[]{"quiver"};
    }

    @Override
    public void onWornTick(ItemStack stack, net.minecraft.entity.EntityLivingBase player) {
        if (player instanceof EntityPlayer) {
            onUpdate(stack, player.worldObj, player, -1, false);
        }
    }

    @Override
    public void onEquipped(ItemStack stack, net.minecraft.entity.EntityLivingBase player) {
    }

    @Override
    public void onUnequipped(ItemStack stack, net.minecraft.entity.EntityLivingBase player) {
    }

    @Override
    public boolean canEquip(ItemStack stack, net.minecraft.entity.EntityLivingBase player) {
        return LegendGear.quiverAllowed;
    }

    @Override
    public boolean canUnequip(ItemStack stack, net.minecraft.entity.EntityLivingBase player) {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister iconRegister) {
        this.itemIcon = iconRegister.registerIcon("legendgear:quiver");
        this.blankIcon = iconRegister.registerIcon("legendgear:legacy/count_blank");
        this.digitIcons = new IIcon[10];
        for (int i = 0; i < this.digitIcons.length; i++) {
            this.digitIcons[i] = iconRegister.registerIcon("legendgear:legacy/count_" + i);
        }
    }

    @Override
    public boolean requiresMultipleRenderPasses() {
        return true;
    }

    @Override
    public boolean hasContainerItem() {
        return !LegendGear.enableCraftyLoading;
    }

    @Override
    public boolean doesContainerItemLeaveCraftingGrid(ItemStack stack) {
        return false;
    }

    @Override
    public ItemStack getContainerItem(ItemStack itemStack) {
        if (itemStack == null) {
            return null;
        }
        if (hasSkipContainerTag(itemStack)) {
            itemStack.getTagCompound().removeTag(SKIP_CONTAINER_TAG);
            return null;
        }
        ItemStack arrow = getStoredArrow(itemStack);
        int batchSize = arrow == null ? Items.arrow.getItemStackLimit() : arrow.getItem().getItemStackLimit();
        ItemStack result = new ItemStack(
                LegendGear.quiver,
                1,
                Math.max(getArrowCount(itemStack) - batchSize, 0)
        );
        if (arrow != null) {
            setStoredArrow(result, arrow);
        }
        ItemStack lockedArrow = getLockedArrow(itemStack);
        if (lockedArrow != null) {
            setArrowLock(result, lockedArrow);
        }
        return result;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamageForRenderPass(int damage, int pass) {
        damage = Math.max(0, Math.min(LegendGear.maxQuiverCapacity, damage));
        if (pass == 0) {
            return this.itemIcon;
        }
        if (pass == 1) {
            return this.digitIcons[damage % 10];
        }
        if (pass == 2) {
            return damage < 10 ? this.blankIcon : this.digitIcons[(damage / 10) % 10];
        }
        return damage < 100 ? this.blankIcon : this.digitIcons[(damage / 100) % 10];
    }

    @Override
    public int getColorFromItemStack(ItemStack stack, int pass) {
        if (pass == 1 && stack.getItemDamage() == 0) {
            return 0xAAAAAA;
        }
        if (pass > 0 && stack.getItemDamage() >= LegendGear.maxQuiverCapacity) {
            return 0xFFFF55;
        }
        return 0xFFFFFF;
    }

    @Override
    public int getRenderPasses(int metadata) {
        return 4;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!player.isSneaking()) {
            if (loadFromInventory(stack, player)) {
                stack.animationsToGo = 5;
            }
        } else {
            ItemStack storedArrow = getStoredArrow(stack);
            int stackLimit = storedArrow == null ? Items.arrow.getItemStackLimit() : storedArrow.getItem().getItemStackLimit();
            int total = Math.min(getArrowCount(stack), stackLimit);
            if (storedArrow != null && total > 0) {
                ItemStack dumpedArrows = storedArrow;
                dumpedArrows.stackSize = total;
                // Reserve the entire transfer before insertion callbacks can request more arrows.
                setArrowCount(stack, getArrowCount(stack) - total);
                player.inventory.addItemStackToInventory(dumpedArrows);
                int inserted = total - dumpedArrows.stackSize;
                if (dumpedArrows.stackSize > 0) {
                    setStoredArrow(stack, dumpedArrows);
                    setArrowCount(stack, getArrowCount(stack) + dumpedArrows.stackSize);
                }
                if (inserted > 0) {
                    stack.animationsToGo = 5;
                    markDirty(player, stack);
                }
            }
        }
        return stack;
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean held) {
        if (!(entity instanceof EntityPlayer) || getArrowCount(stack) <= 0) {
            return;
        }

        EntityPlayer player = (EntityPlayer) entity;
        ItemStack equipped = player.getCurrentEquippedItem();
        if (equipped != null && Arrays.binarySearch(LegendGear.quiverLeakBows, Item.getIdFromItem(equipped.getItem())) >= 0) {
            ItemStack storedArrow = getStoredArrow(stack);
            if (storedArrow == null) return;
            if (!player.inventory.hasItem(storedArrow.getItem())) {
                setArrowCount(stack, getArrowCount(stack) - 1);
                if (!player.inventory.addItemStackToInventory(storedArrow)) {
                    setStoredArrow(stack, storedArrow);
                    setArrowCount(stack, getArrowCount(stack) + storedArrow.stackSize);
                }
                markDirty(player, stack);
            }
        }
    }

    @Override
    public CreativeTabs[] getCreativeTabs() {
        return new CreativeTabs[]{this.getCreativeTab(), LegendGear.creativeTab};
    }

    public static boolean isArrowStack(ItemStack stack) {
        if (stack == null || stack.getItem() == null || stack.stackSize <= 0) {
            return false;
        }
        return stack.getItem() == Items.arrow
                || stack.getItem() == zairus.worldexplorer.archery.items.WEArcheryItems.specialarrow
                || stack.getItem() instanceof zairus.worldexplorer.archery.items.SpecialArrow
                || CaseInsensitiveString.contains(stack.getItem().getUnlocalizedName(), "arrow")
                || CaseInsensitiveString.contains(stack.getItem().getClass().getName(), "arrow");
    }

    public static int getArrowCount(ItemStack quiver) {
        if (quiver == null || quiver.getItem() != LegendGear.quiver) {
            return 0;
        }
        return Math.max(0, Math.min(LegendGear.maxQuiverCapacity, quiver.getItemDamage()));
    }

    /** Returns the arrow type a quiver accepts, whether it is stored or locked. */
    public static ItemStack getArrowType(ItemStack quiver) {
        ItemStack stored = getStoredArrow(quiver);
        return stored != null ? stored : getLockedArrow(quiver);
    }

    public static boolean isArrowLocked(ItemStack quiver) {
        return getLockedArrow(quiver) != null;
    }

    public static boolean isArrowLockedTo(ItemStack quiver, ItemStack arrow) {
        return sameArrow(getLockedArrow(quiver), arrow);
    }

    public static void setArrowLock(ItemStack quiver, ItemStack arrow) {
        if (quiver == null || quiver.getItem() != LegendGear.quiver || !isArrowStack(arrow)) {
            return;
        }
        NBTTagCompound tag = quiver.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            quiver.setTagCompound(tag);
        }
        ItemStack locked = arrow.copy();
        locked.stackSize = 1;
        NBTTagCompound arrowTag = new NBTTagCompound();
        locked.writeToNBT(arrowTag);
        tag.setTag(ARROW_LOCK_TAG, arrowTag);
    }

    public static void clearArrowLock(ItemStack quiver) {
        if (quiver != null && quiver.getItem() == LegendGear.quiver && quiver.hasTagCompound()) {
            quiver.getTagCompound().removeTag(ARROW_LOCK_TAG);
        }
    }

    /** Suppresses the normal quiver container item for the lock-removal recipe. */
    public static void markUnlockCrafting(ItemStack quiver) {
        if (quiver == null || quiver.getItem() != LegendGear.quiver) {
            return;
        }
        NBTTagCompound tag = quiver.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            quiver.setTagCompound(tag);
        }
        tag.setBoolean(SKIP_CONTAINER_TAG, true);
    }

    private static boolean hasSkipContainerTag(ItemStack quiver) {
        return quiver.hasTagCompound() && quiver.getTagCompound().getBoolean(SKIP_CONTAINER_TAG);
    }

    private static ItemStack getLockedArrow(ItemStack quiver) {
        if (quiver == null || quiver.getItem() != LegendGear.quiver) {
            return null;
        }
        NBTTagCompound tag = quiver.getTagCompound();
        if (tag == null || !tag.hasKey(ARROW_LOCK_TAG, 10)) {
            return null;
        }
        ItemStack locked = ItemStack.loadItemStackFromNBT(tag.getCompoundTag(ARROW_LOCK_TAG));
        if (!isArrowStack(locked)) {
            return null;
        }
        locked.stackSize = 1;
        return locked;
    }

    public static ItemStack getStoredArrow(ItemStack quiver) {
        if (getArrowCount(quiver) <= 0) {
            return null;
        }
        NBTTagCompound tag = quiver.getTagCompound();
        if (tag != null && tag.hasKey(ARROW_STACK_TAG, 10)) {
            ItemStack stored = ItemStack.loadItemStackFromNBT(tag.getCompoundTag(ARROW_STACK_TAG));
            if (isArrowStack(stored)) {
                stored.stackSize = 1;
                return stored;
            }
        }
        // A quiver written by the earlier lock implementation may have a
        // non-zero reserve but no stored-arrow tag.  Its lock still identifies
        // the correct longbow arrow type, so do not silently turn it into
        // vanilla ammunition.
        ItemStack locked = getLockedArrow(quiver);
        if (locked != null) {
            return locked;
        }
        // Pre-Rift Flux quivers only stored vanilla arrows as item damage.
        return new ItemStack(Items.arrow, 1, 0);
    }

    public static ItemStack findAmmoInEquippedQuiver(EntityPlayer player) {
        ItemStack quiver = findNonemptyQuiverInBaubles(player);
        if (quiver == null && player != null && player.inventory != null) {
            // Longbows may be used before the player equips the quiver.  Keep
            // the same arrow-selection rules for an inventory quiver.
            quiver = findMatchingNonemptyQuiver(player.inventory, null);
        }
        return quiver == null ? null : getStoredArrow(quiver);
    }

    /**
     * Finds ammunition a vanilla bow can fire.  Special longbow arrows stay
     * reserved for bows that explicitly support them; vanilla ItemBow always
     * creates a normal EntityArrow and must only consume vanilla arrows.
     */
    public static ItemStack findNonemptyQuiverForVanillaBow(EntityPlayer player) {
        ItemStack quiver = findMatchingNonemptyQuiverInBaublesByItem(player, Items.arrow);
        if (quiver != null) {
            return quiver;
        }
        if (player != null && player.inventory != null) {
            return findMatchingNonemptyQuiverByItem(player.inventory, Items.arrow);
        }
        return null;
    }

    public static ItemStack findNonemptyQuiver(EntityPlayer player) {
        ItemStack quiver = findNonemptyQuiverInBaubles(player);
        if (quiver != null) {
            return quiver;
        }
        if (player == null || player.inventory == null) {
            return null;
        }
        for (ItemStack stack : player.inventory.mainInventory) {
            if (getArrowCount(stack) > 0) {
                return stack;
            }
        }
        return null;
    }

    public static boolean consumeOneArrow(EntityPlayer player, ItemStack preferredArrow) {
        ItemStack quiver = findMatchingNonemptyQuiverInBaubles(player, preferredArrow);
        if (quiver == null && player != null && player.inventory != null) {
            quiver = findMatchingNonemptyQuiver(player.inventory, preferredArrow);
        }
        if (quiver == null) {
            return false;
        }
        setArrowCount(quiver, getArrowCount(quiver) - 1);
        markDirty(player, quiver);
        return true;
    }

    /** Moves paid vanilla ammunition into the inventory for bows which consume it there. */
    public static boolean withdrawArrowForVanillaBow(EntityPlayer player) {
        if (player == null || player.worldObj == null) return false;
        ItemStack quiver = findNonemptyQuiverForVanillaBow(player);
        if (quiver == null) return false;
        ItemStack arrow = getStoredArrow(quiver);
        setArrowCount(quiver, getArrowCount(quiver) - 1);
        if (!player.inventory.addItemStackToInventory(arrow)) {
            // A one-arrow transfer is all-or-nothing. Keep its exact NBT on failure.
            setStoredArrow(quiver, arrow);
            setArrowCount(quiver, getArrowCount(quiver) + 1);
            markDirty(player, quiver);
            return false;
        }
        markDirty(player, quiver);
        return true;
    }

    public static int absorbPickup(EntityPlayer player, ItemStack arrows) {
        if (player == null || !isArrowStack(arrows)) {
            return arrows == null ? 0 : arrows.stackSize;
        }
        int remaining = arrows.stackSize;
        while (remaining > 0) {
            // Pickup absorption only targets an equipped quiver.  Scanning
            // mainInventory here silently removes arrows from the ground into
            // an ordinary quiver item, even when player is not wearing one.
            ItemStack quiver = findNonfullEquippedQuiver(player, arrows);
            if (quiver == null) {
                break;
            }
            int amount = Math.min(remaining, LegendGear.maxQuiverCapacity - getArrowCount(quiver));
            if (amount <= 0) {
                break;
            }
            if (getStoredArrow(quiver) == null) {
                setStoredArrow(quiver, arrows);
            }
            setArrowCount(quiver, getArrowCount(quiver) + amount);
            quiver.animationsToGo = 5;
            remaining -= amount;
            markDirty(player, quiver);
        }
        return remaining;
    }

    public static boolean loadFromInventory(ItemStack quiver, EntityPlayer player) {
        if (player == null || player.inventory == null || getArrowCount(quiver) >= LegendGear.maxQuiverCapacity) {
            return false;
        }
        boolean storedInTag = hasStoredArrowTag(quiver);
        ItemStack stored = getStoredArrow(quiver);
        ItemStack accepted = stored != null ? stored : getLockedArrow(quiver);
        for (int i = 0; i < player.inventory.mainInventory.length; i++) {
            ItemStack candidate = player.inventory.mainInventory[i];
            if (!isArrowStack(candidate) || (accepted != null && !sameArrow(accepted, candidate))) {
                continue;
            }
            int amount = Math.min(candidate.stackSize, LegendGear.maxQuiverCapacity - getArrowCount(quiver));
            if (!storedInTag) {
                setStoredArrow(quiver, candidate);
            }
            setArrowCount(quiver, getArrowCount(quiver) + amount);
            candidate.stackSize -= amount;
            if (candidate.stackSize <= 0) {
                player.inventory.mainInventory[i] = null;
            }
            player.inventory.markDirty();
            return amount > 0;
        }
        return false;
    }

    private static boolean hasStoredArrowTag(ItemStack quiver) {
        if (quiver == null || !quiver.hasTagCompound()) {
            return false;
        }
        NBTTagCompound tag = quiver.getTagCompound();
        if (!tag.hasKey(ARROW_STACK_TAG, 10)) {
            return false;
        }
        return isArrowStack(ItemStack.loadItemStackFromNBT(tag.getCompoundTag(ARROW_STACK_TAG)));
    }

    private static void setArrowCount(ItemStack quiver, int count) {
        if (quiver == null || quiver.getItem() != LegendGear.quiver) {
            return;
        }
        int clamped = Math.max(0, Math.min(LegendGear.maxQuiverCapacity, count));
        quiver.setItemDamage(clamped);
        if (clamped == 0 && quiver.hasTagCompound()) {
            quiver.getTagCompound().removeTag(ARROW_STACK_TAG);
        }
    }

    private static void setStoredArrow(ItemStack quiver, ItemStack arrow) {
        if (quiver == null || quiver.getItem() != LegendGear.quiver || !isArrowStack(arrow)) {
            return;
        }
        NBTTagCompound tag = quiver.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            quiver.setTagCompound(tag);
        }
        ItemStack stored = arrow.copy();
        stored.stackSize = 1;
        NBTTagCompound arrowTag = new NBTTagCompound();
        stored.writeToNBT(arrowTag);
        tag.setTag(ARROW_STACK_TAG, arrowTag);
    }

    private static boolean sameArrow(ItemStack first, ItemStack second) {
        return first != null && second != null
                && first.getItem() == second.getItem()
                && first.getItemDamage() == second.getItemDamage()
                && ItemStack.areItemStackTagsEqual(first, second);
    }

    private static ItemStack findNonfullEquippedQuiver(EntityPlayer player, ItemStack arrow) {
        ItemStack quiver = findMatchingNonfullQuiverInBaubles(player, arrow, true);
        if (quiver != null) {
            return quiver;
        }
        return findMatchingNonfullQuiverInBaubles(player, arrow, false);
    }

    private static ItemStack findMatchingNonfullQuiverInBaubles(EntityPlayer player, ItemStack arrow) {
        return findMatchingNonfullQuiverInBaubles(player, arrow, true);
    }

    private static ItemStack findMatchingNonfullQuiverInBaubles(EntityPlayer player, ItemStack arrow, boolean requireStored) {
        return findMatchingNonfullQuiver(getBaublesInventory(player), arrow, requireStored);
    }

    private static ItemStack findMatchingNonfullQuiver(IInventory inventory, ItemStack arrow, boolean requireStored) {
        if (inventory == null) {
            return null;
        }
        for (int i = 0; i < inventory.getSizeInventory(); i++) {
            ItemStack quiver = inventory.getStackInSlot(i);
            if (getArrowCount(quiver) >= LegendGear.maxQuiverCapacity) {
                continue;
            }
            ItemStack stored = getArrowType(quiver);
            if ((requireStored && (stored == null || !sameArrow(stored, arrow)))
                    || (!requireStored && stored != null)) {
                continue;
            }
            return quiver;
        }
        return null;
    }

    private static ItemStack findMatchingNonemptyQuiverInBaubles(EntityPlayer player, ItemStack arrow) {
        return findMatchingNonemptyQuiver(getBaublesInventory(player), arrow);
    }

    private static ItemStack findMatchingNonemptyQuiver(IInventory inventory, ItemStack arrow) {
        if (inventory == null) {
            return null;
        }
        for (int i = 0; i < inventory.getSizeInventory(); i++) {
            ItemStack quiver = inventory.getStackInSlot(i);
            ItemStack stored = getStoredArrow(quiver);
            if (stored != null && (arrow == null || sameArrow(stored, arrow))) {
                return quiver;
            }
        }
        return null;
    }

    private static ItemStack findNonemptyQuiverInBaubles(EntityPlayer player) {
        return findMatchingNonemptyQuiverInBaubles(player, null);
    }

    private static ItemStack findMatchingNonemptyQuiverInBaublesByItem(EntityPlayer player, Item arrowItem) {
        return findMatchingNonemptyQuiverByItem(getBaublesInventory(player), arrowItem);
    }

    private static ItemStack findMatchingNonemptyQuiverByItem(IInventory inventory, Item arrowItem) {
        if (inventory == null) {
            return null;
        }
        for (int i = 0; i < inventory.getSizeInventory(); i++) {
            ItemStack quiver = inventory.getStackInSlot(i);
            ItemStack stored = getStoredArrow(quiver);
            if (stored != null && (arrowItem == null || stored.getItem() == arrowItem)) {
                return quiver;
            }
        }
        return null;
    }

    private static IInventory getBaublesInventory(EntityPlayer player) {
        if (player == null || !BAUBLES_LOADED) {
            return null;
        }
        return BaublesApi.getBaubles(player);
    }

    private static void markDirty(EntityPlayer player, ItemStack quiver) {
        if (player != null && player.inventory != null) {
            player.inventory.markDirty();
        }
        IInventory baubles = getBaublesInventory(player);
        if (baubles != null) {
            baubles.markDirty();
        }
    }
}
