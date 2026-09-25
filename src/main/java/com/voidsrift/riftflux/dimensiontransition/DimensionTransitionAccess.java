package com.voidsrift.riftflux.dimensiontransition;

import com.voidsrift.riftflux.compat.BackhandCompat;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

final class DimensionTransitionAccess {
    private static final String UNLOCKS_TAG = "RiftFluxWorldDropUnlocks";

    private DimensionTransitionAccess() {
    }

    static void observeHeldItem(EntityPlayerMP player) {
        if (player != null) {
            observeAcquiredItem(player, BackhandCompat.getMainhandItem(player));
            observeAcquiredItem(player, BackhandCompat.getOffhandItem(player));
        }
    }

    static void observeAcquiredItem(EntityPlayer player, ItemStack stack) {
        if (player == null || player.worldObj == null || player.worldObj.isRemote || stack == null) {
            return;
        }
        DimensionTransitionAccessRule[] rules = DimensionTransitionConfig.getAcquisitionRules();
        for (int i = 0; i < rules.length; i++) {
            DimensionTransitionAccessRule rule = rules[i];
            if (rule.matches(stack) && !isUnlocked(player, rule.unlockKey)) {
                setUnlocked(player, rule.unlockKey);
            }
        }
    }

    static DimensionTransitionAccessRule findMissingRule(
            EntityPlayerMP player,
            DimensionTransitionRoute route
    ) {
        if (route.requiredItemRule != null && !isSatisfied(player, route.requiredItemRule)) {
            return route.requiredItemRule;
        }

        DimensionTransitionAccessRule[] rules = DimensionTransitionConfig.getAccessRules(route.sourceDimension);
        for (int i = 0; i < rules.length; i++) {
            DimensionTransitionAccessRule rule = rules[i];
            if (!isSatisfied(player, rule)) {
                return rule;
            }
        }
        return null;
    }

    private static boolean isSatisfied(EntityPlayerMP player, DimensionTransitionAccessRule rule) {
        return rule.requirementMode == DimensionTransitionAccessRule.RequirementMode.ACQUIRED_ONCE
                ? isUnlocked(player, rule.unlockKey)
                : hasInInventory(player, rule);
    }

    private static boolean hasInInventory(EntityPlayerMP player, DimensionTransitionAccessRule rule) {
        ItemStack[] main = player.inventory.mainInventory;
        for (int i = 0; i < main.length; i++) {
            if (rule.matches(main[i])) {
                return true;
            }
        }
        ItemStack[] armor = player.inventory.armorInventory;
        for (int i = 0; i < armor.length; i++) {
            if (rule.matches(armor[i])) {
                return true;
            }
        }
        return false;
    }

    private static boolean isUnlocked(EntityPlayer player, String key) {
        NBTTagCompound persisted = getPersistedData(player, false);
        if (persisted == null || !persisted.hasKey(UNLOCKS_TAG, 10)) {
            return false;
        }
        return persisted.getCompoundTag(UNLOCKS_TAG).getBoolean(key);
    }

    private static void setUnlocked(EntityPlayer player, String key) {
        NBTTagCompound persisted = getPersistedData(player, true);
        NBTTagCompound unlocks = persisted.hasKey(UNLOCKS_TAG, 10)
                ? persisted.getCompoundTag(UNLOCKS_TAG)
                : new NBTTagCompound();
        unlocks.setBoolean(key, true);
        persisted.setTag(UNLOCKS_TAG, unlocks);
    }

    private static NBTTagCompound getPersistedData(EntityPlayer player, boolean create) {
        NBTTagCompound entityData = player.getEntityData();
        if (entityData.hasKey(EntityPlayer.PERSISTED_NBT_TAG, 10)) {
            return entityData.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
        }
        if (!create) {
            return null;
        }
        NBTTagCompound persisted = new NBTTagCompound();
        entityData.setTag(EntityPlayer.PERSISTED_NBT_TAG, persisted);
        return persisted;
    }
}
