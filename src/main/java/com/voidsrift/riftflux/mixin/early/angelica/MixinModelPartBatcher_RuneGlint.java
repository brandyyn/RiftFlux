package com.voidsrift.riftflux.mixin.early.angelica;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.util.ResourceLocation;
import com.voidsrift.riftflux.vortex.client.TranslucentItemGlint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Apply the rune texture and tint to Angelica's batched held-item glint. */
@Pseudo
@Mixin(targets = "com.gtnewhorizons.angelica.rendering.tesr.ModelPartBatcher", remap = false)
public abstract class MixinModelPartBatcher_RuneGlint {
    @ModifyExpressionValue(method = "queueSkippedHeldGlint", at = @At(value = "INVOKE",
            target = "Lcom/gtnewhorizons/angelica/rendering/items/HeldItemGlint;texture()Lnet/minecraft/util/ResourceLocation;"), require = 0)
    private ResourceLocation riftflux$neutralRuneTexture(ResourceLocation original) {
        return TranslucentItemGlint.hasHeldRune() ? TranslucentItemGlint.textureFor(original) : original;
    }

    /** The ABGR colour argument only; @ModifyArg avoids @ModifyArgs' per-call boxing of all ten arguments. */
    @ModifyArg(method = "queueSkippedHeldGlint", index = 5, at = @At(value = "INVOKE",
            target = "Lcom/gtnewhorizons/angelica/rendering/tesr/RetainedTesrGroups;queueGlintLayers(Lcom/gtnewhorizons/angelica/rendering/tesr/TemplateBuffer;Lcom/gtnewhorizons/angelica/compat/mojang/RenderLayer;Lcom/gtnewhorizons/angelica/api/tesr/TesrMaterial;Lorg/joml/Matrix4f;IIIJLorg/joml/Matrix4f;Lorg/joml/Matrix4f;)V"), require = 0)
    private int riftflux$runeColor(int color) {
        return TranslucentItemGlint.hasHeldRune() ? TranslucentItemGlint.heldColorAbgr() : color;
    }

    @ModifyExpressionValue(method = "queueSkippedItemGlint", at = @At(value = "INVOKE",
            target = "Lcom/gtnewhorizons/angelica/rendering/items/ItemGlint;texture()Lnet/minecraft/util/ResourceLocation;"), require = 0)
    private ResourceLocation riftflux$queuedRuneTexture(ResourceLocation original) {
        return riftflux$neutralRuneTexture(original);
    }

    // Both the retained draw and the recorded shadow replay consume the same packed vanilla colour.
    @ModifyExpressionValue(method = "queueSkippedItemGlint", at = @At(value = "FIELD",
            target = "Lcom/gtnewhorizons/angelica/rendering/tesr/ModelPartBatcher;VANILLA_GLINT_COLOR:I"), require = 0)
    private int riftflux$queuedRuneColor(int color) {
        return riftflux$runeColor(color);
    }
}
