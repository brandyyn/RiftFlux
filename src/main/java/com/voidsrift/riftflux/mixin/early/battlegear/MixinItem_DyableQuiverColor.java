package com.voidsrift.riftflux.mixin.early.battlegear;

import mods.battlegear2.api.IDyable;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Keeps Battlegear's IDyable colour available to ordinary inventory icon
 * rendering.  The native quiver renderer uses IDyable directly, but Forge's
 * fallback RenderItem path asks Item#getColorFromItemStack and otherwise gets
 * white.  This only changes the colour lookup; equipped-model rendering is
 * left on its native path.
 */
@Pseudo
@Mixin(Item.class)
public abstract class MixinItem_DyableQuiverColor {

    @Inject(
            method = "func_82790_a(Lnet/minecraft/item/ItemStack;I)I",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void riftflux$useDyableIconColor(
            ItemStack stack,
            int pass,
            CallbackInfoReturnable<Integer> cir
    ) {
        Item item = (Item) (Object) this;
        if (item instanceof IDyable) {
            cir.setReturnValue(((IDyable) item).getColor(stack));
        }
    }
}
