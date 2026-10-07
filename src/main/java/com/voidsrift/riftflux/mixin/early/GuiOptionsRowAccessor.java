package com.voidsrift.riftflux.mixin.early;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptionsRowList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiOptionsRowList.Row.class)
public interface GuiOptionsRowAccessor {
    @Accessor("field_148323_b") GuiButton riftflux$getLeft();
    @Accessor("field_148324_c") GuiButton riftflux$getRight();
}
