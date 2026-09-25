package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.battlegear.InventoryArrowPickup;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import mods.battlegear2.items.arrows.AbstractMBArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Keeps Battlegear arrow pickup in visible vanilla inventory slots. */
@Mixin(value = AbstractMBArrow.class, remap = false)
@Pseudo
public abstract class MixinAbstractMBArrow_InventoryPickup {

    @Redirect(
            method = "tryPickArrow",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/player/InventoryPlayer;func_70441_a"
                            + "(Lnet/minecraft/item/ItemStack;)Z"
            ),
            remap = false
    )
    private boolean riftflux$pickIntoVisibleInventory(InventoryPlayer inventory, ItemStack arrow) {
        return InventoryArrowPickup.addToMainInventory(inventory, arrow);
    }
}
