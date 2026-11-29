package com.voidsrift.riftflux.mixin.early.minecart;

import com.voidsrift.riftflux.minecart.MinecartDrops;
import com.voidsrift.riftflux.mixinhooks.ICombinedCartDrop;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Replaces the minecart item dropped by a broken block cart with the combined cart item. */
@Mixin(EntityMinecart.class)
public abstract class MixinEntityMinecart_CombinedDrop implements ICombinedCartDrop {
    @Unique
    private Item riftflux$combinedDrop;

    @Inject(method = "killMinecart", at = @At("HEAD"))
    private void riftflux$chooseDrop(DamageSource source, CallbackInfo ci) {
        riftflux$combinedDrop = MinecartDrops.combinedItem(getClass(), source);
    }

    @ModifyArg(method = "killMinecart", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/item/EntityMinecart;entityDropItem(Lnet/minecraft/item/ItemStack;F)Lnet/minecraft/entity/item/EntityItem;"),
            index = 0)
    private ItemStack riftflux$dropCombined(ItemStack minecart) {
        if (riftflux$combinedDrop == null) {
            return minecart;
        }
        ItemStack combined = new ItemStack(riftflux$combinedDrop);
        if (minecart.hasDisplayName()) {
            combined.setStackDisplayName(minecart.getDisplayName());
        }
        return combined;
    }

    @Override
    public boolean riftflux$droppedCombined() {
        return riftflux$combinedDrop != null;
    }
}
