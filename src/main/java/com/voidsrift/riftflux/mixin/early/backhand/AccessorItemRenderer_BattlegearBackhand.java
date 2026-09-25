package com.voidsrift.riftflux.mixin.early.backhand;

import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Gives the Battlegear/Backhand bridge temporary access to vanilla's render cache. */
@Mixin(ItemRenderer.class)
public interface AccessorItemRenderer_BattlegearBackhand {
    @Accessor("itemToRender")
    ItemStack riftflux$getItemToRender();

    @Accessor("itemToRender")
    void riftflux$setItemToRender(ItemStack stack);

    @Accessor("equippedProgress")
    float riftflux$getEquippedProgress();

    @Accessor("equippedProgress")
    void riftflux$setEquippedProgress(float progress);

    @Accessor("prevEquippedProgress")
    float riftflux$getPrevEquippedProgress();

    @Accessor("prevEquippedProgress")
    void riftflux$setPrevEquippedProgress(float progress);
}
