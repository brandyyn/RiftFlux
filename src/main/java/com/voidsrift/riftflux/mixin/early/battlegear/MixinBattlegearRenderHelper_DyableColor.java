package com.voidsrift.riftflux.mixin.early.battlegear;

import mods.battlegear2.api.IDyable;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Battlegear's shared player-render helper asks Item for its vanilla colour,
 * but ItemQuiver stores dye through Battlegear's IDyable contract instead.
 * Keep the helper's normal path for every other item and use the item's live
 * dye colour only at this Battlegear boundary.
 */
@Pseudo
@Mixin(targets = "mods.battlegear2.client.utils.BattlegearRenderHelper", remap = false)
public abstract class MixinBattlegearRenderHelper_DyableColor {

    @Redirect(
            method = "applyColorFromItemStack(Lnet/minecraft/item/ItemStack;I)V",
            at = @At(
                    value = "INVOKE",
                    // This mixin targets Battlegear's already-obfuscated
                    // external bytecode.  With remap=false the call must use
                    // Item.func_82790_a, otherwise the redirect silently
                    // misses and ItemQuiver falls back to vanilla white.
                    target = "Lnet/minecraft/item/Item;func_82790_a(Lnet/minecraft/item/ItemStack;I)I"
            )
    )
    private static int riftflux$useDyableColor(Item item, ItemStack stack, int pass) {
        if (item instanceof IDyable) {
            return ((IDyable) item).getColor(stack);
        }
        return item.getColorFromItemStack(stack, pass);
    }
}
