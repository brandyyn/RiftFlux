package com.voidsrift.riftflux.mixin.early.minecart;

import com.llamalad7.mixinextras.injector.WrapWithCondition;
import com.voidsrift.riftflux.mixinhooks.ICombinedCartDrop;
import net.minecraft.entity.item.EntityMinecartHopper;
import net.minecraft.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Skips the separate hopper drop when the cart already dropped as one item. */
@Mixin(EntityMinecartHopper.class)
public abstract class MixinEntityMinecartHopper_CombinedDrop {
    @WrapWithCondition(method = "killMinecart", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/item/EntityMinecartHopper;func_145778_a(Lnet/minecraft/item/Item;IF)Lnet/minecraft/entity/item/EntityItem;"))
    private boolean riftflux$skipHopperDrop(EntityMinecartHopper self, Item item, int count, float offset) {
        return !((ICombinedCartDrop) self).riftflux$droppedCombined();
    }
}
