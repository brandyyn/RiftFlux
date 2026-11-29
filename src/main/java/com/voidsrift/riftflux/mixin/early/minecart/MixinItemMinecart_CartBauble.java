package com.voidsrift.riftflux.mixin.early.minecart;

import baubles.api.BaubleType;
import baubles.api.IBauble;
import baubles.api.expanded.IBaubleExpanded;
import com.voidsrift.riftflux.minecart.CartBaubles;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemMinecart;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Makes cart items listed in EquippableCartItems wearable in the Cart Bauble slot. Baubles casts every slot item to
 * {@link IBauble}, so the interface is added to {@link ItemMinecart} itself; items that are not listed report no slot
 * types and fit nowhere. Modded cart items extending ItemMinecart inherit this.
 */
@Mixin(ItemMinecart.class)
public abstract class MixinItemMinecart_CartBauble implements IBauble, IBaubleExpanded {
    @Override
    public String[] getBaubleTypes(ItemStack stack) {
        return CartBaubles.typesFor((ItemMinecart) (Object) this);
    }

    @Override
    public BaubleType getBaubleType(ItemStack stack) {
        return null;
    }

    @Override
    public void onWornTick(ItemStack stack, EntityLivingBase wearer) {
    }

    @Override
    public void onEquipped(ItemStack stack, EntityLivingBase wearer) {
    }

    @Override
    public void onUnequipped(ItemStack stack, EntityLivingBase wearer) {
        CartBaubles.onCartUnequipped(wearer);
    }

    @Override
    public boolean canEquip(ItemStack stack, EntityLivingBase wearer) {
        return CartBaubles.isEquippable((ItemMinecart) (Object) this);
    }

    @Override
    public boolean canUnequip(ItemStack stack, EntityLivingBase wearer) {
        return true;
    }
}
