package com.voidsrift.riftflux.mixin.early.baubles;

import baubles.api.BaubleType;
import baubles.api.IBauble;
import baubles.api.expanded.BaubleExpandedSlots;
import baubles.api.expanded.IBaubleExpanded;
import com.voidsrift.riftflux.baubles.BaubleSlotCompatibility;
import makamys.satchels.compat.BaublesCompat;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * Item facade used only while Baubles Expanded chooses shift-click destinations.
 * Kept outside the mixin class so Mixin does not rewrite an inner proxy type in
 * the redirected method's return frame.
 */
final class ConfiguredBaubleShiftClickItem extends Item implements IBaubleExpanded {
    private final IBauble delegate;

    private ConfiguredBaubleShiftClickItem(IBauble delegate) {
        this.delegate = delegate;
    }

    static Item forStack(ItemStack stack, Item item) {
        if (!(item instanceof IBauble) || BaublesCompat.getConfiguredTypes(stack) == null) {
            return item;
        }
        return new ConfiguredBaubleShiftClickItem((IBauble) item);
    }

    @Override
    public String[] getBaubleTypes(ItemStack stack) {
        String[] configured = BaublesCompat.getConfiguredTypes(stack);
        if (configured != null) {
            return BaubleSlotCompatibility.expandCompatibleTypes(configured);
        }
        if (delegate instanceof IBaubleExpanded) {
            String[] declared = ((IBaubleExpanded) delegate).getBaubleTypes(stack);
            return declared == null ? new String[0] : declared;
        }
        String type = BaubleExpandedSlots.getTypeFromBaubleType(delegate.getBaubleType(stack));
        return type == null || type.length() == 0 ? new String[0] : new String[]{type};
    }

    @Override
    public BaubleType getBaubleType(ItemStack stack) {
        return delegate.getBaubleType(stack);
    }

    @Override
    public void onWornTick(ItemStack stack, EntityLivingBase player) {
        delegate.onWornTick(stack, player);
    }

    @Override
    public void onEquipped(ItemStack stack, EntityLivingBase player) {
        delegate.onEquipped(stack, player);
    }

    @Override
    public void onUnequipped(ItemStack stack, EntityLivingBase player) {
        delegate.onUnequipped(stack, player);
    }

    @Override
    public boolean canEquip(ItemStack stack, EntityLivingBase player) {
        return delegate.canEquip(stack, player);
    }

    @Override
    public boolean canUnequip(ItemStack stack, EntityLivingBase player) {
        return delegate.canUnequip(stack, player);
    }

    @Override
    public void onPlayerLoad(ItemStack stack, EntityLivingBase player) {
        delegate.onPlayerLoad(stack, player);
    }
}
