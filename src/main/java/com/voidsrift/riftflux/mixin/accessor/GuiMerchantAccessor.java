package com.voidsrift.riftflux.mixin.accessor;

import net.minecraft.client.gui.GuiMerchant;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiMerchant.class)
public interface GuiMerchantAccessor {
    @Accessor("field_147041_z")
    int riftflux$getCurrentRecipeIndex();
}
