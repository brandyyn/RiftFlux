package com.voidsrift.riftflux.mixin.early.minecart;

import com.voidsrift.riftflux.minecart.CartLooks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.item.ItemMinecart;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A broken cart's item keeps the cart's pattern and shader (see {@link CartLooks}). Hooked where every cart drops its
 * items, vanilla's and Railcraft's alike; other entities leave on the first type check.
 */
@Mixin(Entity.class)
public abstract class MixinEntity_CartLooksDrop {
    @Inject(method = "entityDropItem", at = @At("HEAD"))
    private void riftflux$keepCartLooks(ItemStack stack, float offset, CallbackInfoReturnable<EntityItem> cir) {
        if ((Object) this instanceof EntityMinecart && stack != null && stack.getItem() instanceof ItemMinecart) {
            CartLooks.store(stack, CartLooks.capture((EntityMinecart) (Object) this));
        }
    }
}
