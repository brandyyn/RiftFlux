package com.voidsrift.riftflux.mixin.early.wolfarmor;

import com.attributestudios.wolfarmor.entity.passive.WolfArmorCarrier;
import com.attributestudios.wolfarmor.item.ItemWolfArmor;
import com.voidsrift.riftflux.net.sync.EntitySyncHelper;
import com.voidsrift.riftflux.net.sync.IEntitySyncData;
import com.voidsrift.riftflux.wolfarmor.WolfStorageItemMatcher;
import com.voidsrift.riftflux.wolfarmor.WolfArmorDamageRules;
import net.minecraft.entity.ai.EntityAISit;
import net.minecraft.util.DamageSource;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.inventory.AnimalChest;
import net.minecraft.inventory.IInvBasic;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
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
    @Unique private ItemStack riftflux$armor;
    @Unique private int riftflux$armorDamage;
    @Unique private int riftflux$armorColor = -1;
    @Unique private boolean riftflux$armorEnchanted;
    @Unique private int riftflux$pouchMask;
    @Unique private boolean riftflux$loadingInventory;
    @Unique private NBTTagList riftflux$unmappedInventoryEntries;

    @Redirect(
            method = "attackEntityFrom(Lnet/minecraft/util/DamageSource;F)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/ai/EntityAISit;setSitting(Z)V")
    )
    private void riftflux$preserveArmoredSitting(EntityAISit aiSit, boolean sitting,
                                               DamageSource source, float damage) {
        // Vanilla clears the sit command before its damage pipeline reaches armour absorption.
        // Skip that mutation for protected hits, including the hit that later breaks the armour.
        if (riftflux$armor != null && WolfArmorCarrier.isValidArmor(riftflux$armor)
                && WolfArmorDamageRules.canAbsorb(source)) {
            return;
        }
        aiSit.setSitting(sitting);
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
            riftflux$createInventory();
        }
        return riftflux$wolfInventory;
    }

    @Override
    public boolean wolfarmor$hasChest() {
        return riftflux$pouchMask != 0;
    }

    @Override
    public IInventory wolfarmor$getInventoryIfPresent() {
        return riftflux$wolfInventory;
    }

    @Override
    public boolean wolfarmor$hasPouch(int index) {
        return (riftflux$pouchMask & (1 << index)) != 0;
    }

    @Override
    public int wolfarmor$getArmorColor() {
        return riftflux$armorColor;
    }

    @Override
    public ItemStack wolfarmor$getArmor() {
        return riftflux$armor;
    }

    @Override
    public boolean wolfarmor$equipArmor(ItemStack armor) {
        if (!WolfArmorCarrier.isValidArmor(armor) || armor != null && wolfarmor$getArmor() != null) {
            return false;
        }
        wolfarmor$getInventory().setInventorySlotContents(0, armor);
        return true;
    }

    @Override
    public void wolfarmor$damageArmor(float damage) {
        ItemStack armor = wolfarmor$getArmor();
        if (armor == null || !(armor.getItem() instanceof ItemWolfArmor)) {
            return;
        }
        int previousDamage = armor.getItemDamage();
        armor.damageItem((int) Math.ceil((double) damage), (EntityWolf) (Object) this);
        // 1.7 ItemStack breaks only above maxDamage. A modern shield breaks when its last durability is spent.
        if (armor.stackSize > 0 && armor.getItemDamage() >= armor.getMaxDamage()) {
            ((EntityWolf) (Object) this).renderBrokenItemStack(armor);
            armor.stackSize = 0;
        }
        if (armor.stackSize <= 0) {
            riftflux$wolfInventory.setInventorySlotContents(0, null);
        } else if (armor.getItemDamage() != previousDamage) {
            riftflux$wolfInventory.markDirty();
        }
    }

    @Override
    public void onInventoryChanged(InventoryBasic inventory) {
        if (!riftflux$loadingInventory && riftflux$updateAppearance()) {
            EntitySyncHelper.sync((EntityWolf) (Object) this);
        }
    }

    @Override
    public void rf$writeSyncData(NBTTagCompound tag) {
        NBTTagCompound storage = new NBTTagCompound();
        // Nearby clients need appearance only. Container slot packets carry private pouch contents to GUI viewers.
        if (riftflux$armor != null) {
            storage.setTag(riftflux$ARMOR_ITEM, riftflux$armor.writeToNBT(new NBTTagCompound()));
        }
        storage.setByte("pouchMask", (byte) riftflux$pouchMask);
        tag.setTag(riftflux$SYNC, storage);
    }

    @Override
    public void rf$readSyncData(NBTTagCompound tag) {
        if (tag.hasKey(riftflux$SYNC, 10)) {
            NBTTagCompound storage = tag.getCompoundTag(riftflux$SYNC);
            ItemStack armor = storage.hasKey(riftflux$ARMOR_ITEM, 10)
                    ? ItemStack.loadItemStackFromNBT(storage.getCompoundTag(riftflux$ARMOR_ITEM)) : null;
            if (!WolfArmorCarrier.isValidArmor(armor)) {
                armor = null;
            }
            riftflux$cacheArmor(armor);
            riftflux$pouchMask = storage.getByte("pouchMask") & 3;
            // Keep an open container bound to the same inventory; never replace it during a durability update.
            if (riftflux$wolfInventory != null) {
                riftflux$loadingInventory = true;
                try {
                    riftflux$wolfInventory.setInventorySlotContents(0, armor);
                } finally {
                    riftflux$loadingInventory = false;
                }
            }
        }
    }

    @Unique
    private void riftflux$createInventory() {
        AnimalChest inventory = new AnimalChest("container.wolfarmor.wolf", riftflux$INVENTORY_SIZE);
        EntityWolf wolf = (EntityWolf) (Object) this;
        if (wolf.hasCustomNameTag()) {
            inventory.func_110133_a(wolf.getCustomNameTag());
        }
        if (riftflux$armor != null) {
            inventory.setInventorySlotContents(0, riftflux$armor);
        }
        riftflux$wolfInventory = inventory;
        inventory.func_110134_a(this);
    }

    @Unique
    private void riftflux$writeStorage(NBTTagCompound tag) {
        if (riftflux$wolfInventory == null && riftflux$unmappedInventoryEntries == null) {
            return;
        }
        tag.setBoolean(riftflux$HAS_CHEST, wolfarmor$hasChest());
        ItemStack armor = wolfarmor$getArmor();
        tag.setBoolean(riftflux$HAS_ARMOR, armor != null);
        if (armor != null) {
            tag.setTag(riftflux$ARMOR_ITEM, armor.writeToNBT(new NBTTagCompound()));
        }
        NBTTagList items = new NBTTagList();
        for (int slot = 1; riftflux$wolfInventory != null && slot < riftflux$INVENTORY_SIZE; ++slot) {
            ItemStack stack = riftflux$wolfInventory.getStackInSlot(slot);
            if (stack == null) {
                continue;
            }
            NBTTagCompound itemTag = new NBTTagCompound();
            itemTag.setByte(riftflux$SLOT, (byte) slot);
            stack.writeToNBT(itemTag);
            items.appendTag(itemTag);
        }
        if (riftflux$unmappedInventoryEntries != null) {
            for (int index = 0; index < riftflux$unmappedInventoryEntries.tagCount(); ++index) {
                items.appendTag(riftflux$unmappedInventoryEntries.getCompoundTagAt(index).copy());
            }
        }
        tag.setTag(riftflux$INVENTORY, items);
    }

    @Unique
    private void riftflux$readStorage(NBTTagCompound tag) {
        if (!tag.hasKey(riftflux$ARMOR_ITEM, 10) && !tag.hasKey(riftflux$INVENTORY, 9)
                && riftflux$wolfInventory == null && riftflux$armor == null
                && riftflux$unmappedInventoryEntries == null) {
            return;
        }
        riftflux$loadingInventory = true;
        riftflux$unmappedInventoryEntries = null;
        try {
            if (riftflux$wolfInventory != null) {
                for (int slot = 0; slot < riftflux$INVENTORY_SIZE; ++slot) {
                    riftflux$wolfInventory.setInventorySlotContents(slot, null);
                }
            }
            if (tag.getBoolean(riftflux$HAS_ARMOR) && tag.hasKey(riftflux$ARMOR_ITEM, 10)) {
                ItemStack armor = ItemStack.loadItemStackFromNBT(tag.getCompoundTag(riftflux$ARMOR_ITEM));
                if (armor != null && WolfArmorCarrier.isValidArmor(armor)) {
                    wolfarmor$getInventory().setInventorySlotContents(0, armor);
                }
            }
            if (tag.hasKey(riftflux$INVENTORY, 9)) {
                NBTTagList items = tag.getTagList(riftflux$INVENTORY, 10);
                for (int index = 0; index < items.tagCount(); ++index) {
                    NBTTagCompound itemTag = items.getCompoundTagAt(index);
                    int slot = itemTag.getByte(riftflux$SLOT) & 255;
                    if (slot > 0 && slot < riftflux$INVENTORY_SIZE) {
                        ItemStack stack = ItemStack.loadItemStackFromNBT(itemTag);
                        if (stack != null) {
                            wolfarmor$getInventory().setInventorySlotContents(slot, stack);
                        }
                    } else {
                        // Preserve unsupported persisted slots verbatim. Never convert or discard their items on load.
                        if (riftflux$unmappedInventoryEntries == null) {
                            riftflux$unmappedInventoryEntries = new NBTTagList();
                        }
                        riftflux$unmappedInventoryEntries.appendTag(itemTag.copy());
                    }
                }
            }
        } finally {
            riftflux$loadingInventory = false;
        }
        riftflux$updateAppearance();
    }

    @Unique
    private boolean riftflux$updateAppearance() {
        ItemStack armor = riftflux$wolfInventory == null ? null : riftflux$wolfInventory.getStackInSlot(0);
        int mask = 0;
        if (riftflux$wolfInventory != null) {
            if (WolfStorageItemMatcher.isAllowed(riftflux$wolfInventory.getStackInSlot(1))) mask |= 1;
            if (WolfStorageItemMatcher.isAllowed(riftflux$wolfInventory.getStackInSlot(2))) mask |= 2;
        }
        boolean changed = riftflux$cacheArmor(armor) | (mask != riftflux$pouchMask);
        riftflux$pouchMask = mask;
        return changed;
    }

    @Unique
    private boolean riftflux$cacheArmor(ItemStack armor) {
        int damage = armor == null ? 0 : armor.getItemDamage();
        int color = armor != null && armor.getItem() instanceof ItemWolfArmor
                ? ((ItemWolfArmor) armor.getItem()).getColor(armor) : -1;
        boolean enchanted = armor != null && armor.isItemEnchanted();
        boolean changed = armor != riftflux$armor || damage != riftflux$armorDamage
                || color != riftflux$armorColor || enchanted != riftflux$armorEnchanted;
        riftflux$armor = armor;
        riftflux$armorDamage = damage;
        riftflux$armorColor = color;
        riftflux$armorEnchanted = enchanted;
        return changed;
    }
}
