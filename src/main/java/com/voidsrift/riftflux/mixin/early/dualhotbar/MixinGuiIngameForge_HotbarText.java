package com.voidsrift.riftflux.mixin.early.dualhotbar;

import com.voidsrift.riftflux.dualhotbar.RenderHandler;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.GuiIngameForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = GuiIngameForge.class, remap = false)
public abstract class MixinGuiIngameForge_HotbarText {
    @ModifyArg(method = "renderToolHightlight", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/FontRenderer;drawStringWithShadow(Ljava/lang/String;III)I",
            remap = true), index = 2, require = 2, expect = 2, allow = 2)
    private int riftflux$raiseTooltip(int original) {
        return original + RenderHandler.getHeldItemTooltipShiftY();
    }

    @ModifyArg(method = "renderRecordOverlay", at = @At(value = "INVOKE",
            target = "Lorg/lwjgl/opengl/GL11;glTranslatef(FFF)V"), index = 1, require = 1)
    private float riftflux$raiseOverlayMessage(float original) {
        Minecraft minecraft = Minecraft.getMinecraft();
        return RenderHandler.getCenteredOverlayTranslateY(minecraft, minecraft.thePlayer, original);
    }
}
