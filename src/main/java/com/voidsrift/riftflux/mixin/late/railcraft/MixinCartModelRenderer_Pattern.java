package com.voidsrift.riftflux.mixin.late.railcraft;

import com.llamalad7.mixinextras.sugar.Local;
import com.voidsrift.riftflux.minecart.pattern.client.PatternRenderer;
import com.voidsrift.riftflux.mixinhooks.ICartPattern;
import it.unimi.dsi.fastutil.objects.Reference2BooleanOpenHashMap;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.item.EntityMinecart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Railcraft draws every cart, vanilla ones included, with its own renderer; this draws the pattern after its core
 * model. Carts using Railcraft's low-sided model (tank and cargo carts) are skipped: the pattern box would float
 * above their missing sides.
 */
@Pseudo
@Mixin(targets = "mods.railcraft.client.render.carts.CartModelRenderer", remap = false)
public abstract class MixinCartModelRenderer_Pattern {
    /** Model class to whether it is a full-height cart; resolved once per class on the render thread. */
    @Unique
    private static final Reference2BooleanOpenHashMap<Class<?>> RIFTFLUX$FULL_HEIGHT = new Reference2BooleanOpenHashMap<Class<?>>();

    @Inject(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/model/ModelBase;func_78088_a(Lnet/minecraft/entity/Entity;FFFFFF)V",
            shift = At.Shift.AFTER))
    private void riftflux$renderPattern(CallbackInfoReturnable<Boolean> cir,
            @Local(argsOnly = true) EntityMinecart cart, @Local ModelBase core) {
        if (((ICartPattern) cart).riftflux$hasPattern() && riftflux$isFullHeight(core)) {
            PatternRenderer.renderCartOverlay(cart);
        }
    }

    @Unique
    private static boolean riftflux$isFullHeight(ModelBase core) {
        Class<?> modelClass = core.getClass();
        if (RIFTFLUX$FULL_HEIGHT.containsKey(modelClass)) {
            return RIFTFLUX$FULL_HEIGHT.getBoolean(modelClass);
        }
        boolean fullHeight = !modelClass.getName().contains("LowSides");
        RIFTFLUX$FULL_HEIGHT.put(modelClass, fullHeight);
        return fullHeight;
    }
}
