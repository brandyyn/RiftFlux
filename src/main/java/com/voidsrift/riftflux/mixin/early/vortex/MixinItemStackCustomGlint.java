package com.voidsrift.riftflux.mixin.early.vortex;
import com.voidsrift.riftflux.vortex.enchantment.StarSparkleContent;
import com.voidsrift.riftflux.vortex.lib.helper.EnchantHelper;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Ensures items with our "customGlint" tag actually render an enchantment glint.
 * Many items are otherwise unenchanted, so RenderItem never draws the glint layer.
 */
@Mixin(ItemStack.class)
public abstract class MixinItemStackCustomGlint {

    @Inject(method = "func_77962_s", at = @At("HEAD"), cancellable = true)
    private void riftflux$forceGlintWhenCustom(CallbackInfoReturnable<Boolean> cir) {
        try {
            ItemStack self = (ItemStack) (Object) this;
            if (EnchantHelper.hasCustomGlint(self)
                    && (!StarSparkleContent.hasOnlyStarSparkle(self)
                    || EnchantHelper.hasGlintRune(self))) {
                cir.setReturnValue(true);
            }
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "func_77962_s", at = @At("RETURN"), cancellable = true)
    private void riftflux$hideInnateStarSparkleGlint(CallbackInfoReturnable<Boolean> cir) {
        try {
            ItemStack self = (ItemStack) (Object) this;
            if (StarSparkleContent.hasOnlyStarSparkle(self)
                    && !EnchantHelper.hasGlintRune(self)) {
                cir.setReturnValue(false);
            }
        } catch (Throwable ignored) {
        }
    }
}
