package com.voidsrift.riftflux.mixin.early.chromaticraft;

import com.voidsrift.riftflux.compat.chromaticraft.ChromatiCraftItemNameCache;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class MixinItemStack_RemoveItemSuffix {
    private static final String RIFTFLUX_ITEM_SUFFIX = " Item";

    @Inject(method = "getDisplayName()Ljava/lang/String;", at = @At("RETURN"), cancellable = true)
    private void riftflux$removeItemSuffix(CallbackInfoReturnable<String> cir) {
        String displayName = cir.getReturnValue();
        if (!displayName.endsWith(RIFTFLUX_ITEM_SUFFIX)) {
            return;
        }

        ItemStack stack = (ItemStack) (Object) this;
        if (ChromatiCraftItemNameCache.contains(stack.getItem())) {
            cir.setReturnValue(displayName.substring(0, displayName.length() - RIFTFLUX_ITEM_SUFFIX.length()));
        }
    }
}
