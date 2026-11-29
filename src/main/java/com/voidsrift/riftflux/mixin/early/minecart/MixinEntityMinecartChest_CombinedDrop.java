package com.voidsrift.riftflux.mixin.early.minecart;

import com.llamalad7.mixinextras.injector.WrapWithCondition;
import com.voidsrift.riftflux.mixinhooks.ICombinedCartDrop;
import net.minecraft.entity.item.EntityMinecartChest;
import net.minecraft.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Skips the separate chest drop when the cart already dropped as one item. */
@Mixin(EntityMinecartChest.class)
public abstract class MixinEntityMinecartChest_CombinedDrop {
    @WrapWithCondition(method = "killMinecart", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/item/EntityMinecartChest;func_145778_a(Lnet/minecraft/item/Item;IF)Lnet/minecraft/entity/item/EntityItem;"))
    private boolean riftflux$skipChestDrop(EntityMinecartChest self, Item item, int count, float offset) {
        return !((ICombinedCartDrop) self).riftflux$droppedCombined();
    }
}
