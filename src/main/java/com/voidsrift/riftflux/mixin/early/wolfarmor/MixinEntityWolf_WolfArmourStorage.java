package com.voidsrift.riftflux.mixin.early.wolfarmor;

import com.attributestudios.wolfarmor.entity.passive.WolfArmorCarrier;
import com.attributestudios.wolfarmor.item.ItemWolfArmor;
import com.attributestudios.wolfarmor.common.inventory.WolfPouchInventory;
import com.voidsrift.riftflux.net.sync.EntitySyncHelper;
import com.voidsrift.riftflux.net.sync.IEntitySyncData;
import com.voidsrift.riftflux.wolfarmor.WolfStorageItemMatcher;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.inventory.AnimalChest;
import net.minecraft.inventory.IInvBasic;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityWolf.class)
public abstract class MixinEntityWolf_WolfArmourStorage
        implements WolfArmorCarrier, IInvBasic, IEntitySyncData {
    @Unique private static final String riftflux$HAS_CHEST = "hasChest";
    @Unique private static final String riftflux$INVENTORY = "inventory";
    @Unique private static final String riftflux$SLOT = "slot";
    @Unique private static final String riftflux$HAS_ARMOR = "hasArmor";
    @Unique private static final String riftflux$ARMOR_ITEM = "armorItem";
    @Unique private static final String riftflux$SYNC = "WolfArmourStorage";
    @Unique private static final int riftflux$INVENTORY_SIZE = 3;

    @Unique private AnimalChest riftflux$wolfInventory;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void riftflux$initializeWolfInventory(World world, CallbackInfo ci) {
        riftflux$createInventory(null);
    }

    @Inject(method = "writeEntityToNBT", at = @At("RETURN"))
    private void riftflux$writeWolfInventory(NBTTagCompound tag, CallbackInfo ci) {
        riftflux$writeStorage(tag);
    }

    @Inject(method = "readEntityFromNBT", at = @At("RETURN"))
    private void riftflux$readWolfInventory(NBTTagCompound tag, CallbackInfo ci) {
        riftflux$readStorage(tag);
    }

    @Override
    public IInventory wolfarmor$getInventory() {
        if (riftflux$wolfInventory == null) {
            riftflux$createInventory(null);
        }
        return riftflux$wolfInventory;
    }

    @Override
    public boolean wolfarmor$hasChest() {
        return riftflux$wolfInventory != null
                && (WolfStorageItemMatcher.isAllowed(riftflux$wolfInventory.getStackInSlot(1))
                || WolfStorageItemMatcher.isAllowed(riftflux$wolfInventory.getStackInSlot(2)));
    }

    @Override
    public ItemStack wolfarmor$getArmor() {
        return riftflux$wolfInventory == null ? null : riftflux$wolfInventory.getStackInSlot(0);
    }

    @Override
    public boolean wolfarmor$equipArmor(ItemStack armor) {
        if (!WolfArmorCarrier.isValidArmor(armor) || armor != null && wolfarmor$getArmor() != null) {
            return false;
        }
        ((IInventory) wolfarmor$getInventory()).setInventorySlotContents(0, armor);
        return true;
    }

    @Override
    public void wolfarmor$damageArmor(float damage) {
        ItemStack armor = wolfarmor$getArmor();
        if (armor == null || !(armor.getItem() instanceof ItemWolfArmor)) {
            return;
        }
        armor.damageItem((int) Math.ceil((double) damage), (EntityWolf) (Object) this);
        if (armor.stackSize <= 0) {
            riftflux$wolfInventory.setInventorySlotContents(0, null);
        } else {
            riftflux$wolfInventory.markDirty();
        }
    }

    @Override
    public void onInventoryChanged(InventoryBasic inventory) {
        riftflux$sync();
    }

    @Override
    public void rf$writeSyncData(NBTTagCompound tag) {
        NBTTagCompound storage = new NBTTagCompound();
        riftflux$writeStorage(storage);
        tag.setTag(riftflux$SYNC, storage);
    }

    @Override
    public void rf$readSyncData(NBTTagCompound tag) {
        if (tag.hasKey(riftflux$SYNC, 10)) {
            riftflux$readStorage(tag.getCompoundTag(riftflux$SYNC));
        }
    }

    @Unique
    private void riftflux$createInventory(AnimalChest oldInventory) {
        AnimalChest inventory = new AnimalChest("container.wolfarmor.wolf", riftflux$INVENTORY_SIZE);
        EntityWolf wolf = (EntityWolf) (Object) this;
        if (wolf.hasCustomNameTag()) {
            inventory.func_110133_a(wolf.getCustomNameTag());
        }
        if (oldInventory != null) {
            oldInventory.func_110132_b(this);
            int copySlots = Math.min(inventory.getSizeInventory(), oldInventory.getSizeInventory());
            for (int slot = 0; slot < copySlots; ++slot) {
                ItemStack stack = oldInventory.getStackInSlot(slot);
                if (stack != null) {
                    inventory.setInventorySlotContents(slot, stack.copy());
                }
            }
        }
        riftflux$wolfInventory = inventory;
        inventory.func_110134_a(this);
    }

    @Unique
    private void riftflux$writeStorage(NBTTagCompound tag) {
        tag.setBoolean(riftflux$HAS_CHEST, wolfarmor$hasChest());
        ItemStack armor = wolfarmor$getArmor();
        tag.setBoolean(riftflux$HAS_ARMOR, armor != null);
        if (armor != null) {
            tag.setTag(riftflux$ARMOR_ITEM, armor.writeToNBT(new NBTTagCompound()));
        }
        if (riftflux$wolfInventory == null) {
            return;
        }

        NBTTagList items = new NBTTagList();
        for (int slot = 1; slot < riftflux$wolfInventory.getSizeInventory(); ++slot) {
            ItemStack stack = riftflux$wolfInventory.getStackInSlot(slot);
            if (stack == null) {
                continue;
            }
            NBTTagCompound itemTag = new NBTTagCompound();
            itemTag.setByte(riftflux$SLOT, (byte) slot);
            stack.writeToNBT(itemTag);
            items.appendTag(itemTag);
        }
        tag.setTag(riftflux$INVENTORY, items);
    }

    @Unique
    private void riftflux$readStorage(NBTTagCompound tag) {
        AnimalChest oldInventory = riftflux$wolfInventory;
        riftflux$createInventory(null);

        if (tag.hasKey(riftflux$HAS_ARMOR, 1) && tag.getBoolean(riftflux$HAS_ARMOR)) {
            ItemStack armor = ItemStack.loadItemStackFromNBT(tag.getCompoundTag(riftflux$ARMOR_ITEM));
            if (WolfArmorCarrier.isValidArmor(armor)) {
                riftflux$wolfInventory.setInventorySlotContents(0, armor);
            }
        }

        NBTTagList items = tag.getTagList(riftflux$INVENTORY, 10);
        for (int index = 0; index < items.tagCount(); ++index) {
            NBTTagCompound itemTag = items.getCompoundTagAt(index);
            int slot = itemTag.getByte(riftflux$SLOT) & 255;
            if (slot > 0 && slot < riftflux$wolfInventory.getSizeInventory()) {
                riftflux$wolfInventory.setInventorySlotContents(slot, ItemStack.loadItemStackFromNBT(itemTag));
            }
        }

        // Recover contents written by the brief nine-slot implementation by moving
        // each old storage row into its pouch ItemStack, matching Satchels behavior.
        for (int index = 0; index < items.tagCount(); ++index) {
            NBTTagCompound itemTag = items.getCompoundTagAt(index);
            int oldSlot = itemTag.getByte(riftflux$SLOT) & 255;
            if (oldSlot < 3 || oldSlot > 8) {
                continue;
            }
            int pouchSlot = 1 + (oldSlot - 3) / 3;
            int pouchContentSlot = (oldSlot - 3) % 3;
            WolfPouchInventory.importLegacyStack(
                    riftflux$wolfInventory.getStackInSlot(pouchSlot),
                    pouchContentSlot,
                    ItemStack.loadItemStackFromNBT(itemTag)
            );
        }

        if (oldInventory != null) {
            oldInventory.func_110132_b(this);
        }
    }

    @Unique
    private void riftflux$sync() {
        EntitySyncHelper.sync((EntityWolf) (Object) this);
    }
}
