package com.voidsrift.riftflux.mixin.early.minecart;

import com.llamalad7.mixinextras.injector.WrapWithCondition;
import com.voidsrift.riftflux.mixinhooks.ICombinedCartDrop;
import net.minecraft.entity.item.EntityMinecartTNT;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Skips the separate TNT drop when the cart already dropped as one item. */
@Mixin(EntityMinecartTNT.class)
public abstract class MixinEntityMinecartTNT_CombinedDrop {
    @WrapWithCondition(method = "killMinecart", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/item/EntityMinecartTNT;entityDropItem(Lnet/minecraft/item/ItemStack;F)Lnet/minecraft/entity/item/EntityItem;"))
    private boolean riftflux$skipTntDrop(EntityMinecartTNT self, ItemStack stack, float offset) {
        return !((ICombinedCartDrop) self).riftflux$droppedCombined();
    }
}
