package com.voidsrift.riftflux.mixin.early;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiOptionsRowList;
import net.minecraft.client.settings.GameSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Repack actual row-list controls without relying on a field in the parent screen. */
@Mixin(value = GuiOptionsRowList.class, priority = 2000)
public abstract class MixinGuiOptionsRowList_DisableMipmapping {
    @Shadow @Final private List<GuiOptionsRowList.Row> field_148184_k;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void riftflux$compactRows(Minecraft minecraft, int width, int height, int top,
            int bottom, int slotHeight, GameSettings.Options[] options, CallbackInfo ci) {
        List<GuiButton> buttons = new ArrayList<GuiButton>(field_148184_k.size() * 2);
        int mipmapId = GameSettings.Options.MIPMAP_LEVELS.returnEnumOrdinal();
        for (GuiOptionsRowList.Row row : field_148184_k) {
            GuiOptionsRowAccessor access = (GuiOptionsRowAccessor) (Object) row;
            GuiButton left = access.riftflux$getLeft();
            GuiButton right = access.riftflux$getRight();
            if (left != null && left.id != mipmapId) buttons.add(left);
            if (right != null && right.id != mipmapId) buttons.add(right);
        }
        field_148184_k.clear();
        for (int index = 0; index < buttons.size(); index += 2) {
            GuiButton left = buttons.get(index);
            GuiButton right = index + 1 < buttons.size() ? buttons.get(index + 1) : null;
            left.xPosition = width / 2 - 155;
            if (right != null) right.xPosition = width / 2 + 5;
            // Row.mousePressed assumes the left button is always present.
            field_148184_k.add(new GuiOptionsRowList.Row(left, right));
        }
    }
}
