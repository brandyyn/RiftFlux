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
        ItemStack self = (ItemStack) (Object) this;
        if (riftflux$shouldRenderCustomGlint(self)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "func_77962_s", at = @At("RETURN"), cancellable = true)
    private void riftflux$hideInnateStarSparkleGlint(CallbackInfoReturnable<Boolean> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (riftflux$shouldHideInnateStarSparkleGlint(self)) {
            cir.setReturnValue(false);
        }
    }

    /**
     * Forge's renderer uses the pass-sensitive overload for inventory, dropped,
     * and first-person rendering.  The legacy no-argument overload above is
     * retained for callers that still use it.
     */
    @Inject(method = "hasEffect(I)Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void riftflux$forceGlintWhenCustomPass(int pass, CallbackInfoReturnable<Boolean> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (riftflux$shouldRenderCustomGlint(self)) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "hasEffect(I)Z", at = @At("RETURN"), cancellable = true, remap = false)
    private void riftflux$hideInnateStarSparkleGlintPass(int pass, CallbackInfoReturnable<Boolean> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (riftflux$shouldHideInnateStarSparkleGlint(self)) {
            cir.setReturnValue(false);
        }
    }

    private static boolean riftflux$shouldRenderCustomGlint(ItemStack stack) {
        return EnchantHelper.hasCustomGlint(stack)
                && (!StarSparkleContent.hasOnlyStarSparkle(stack)
                || EnchantHelper.hasGlintRune(stack));
    }

    private static boolean riftflux$shouldHideInnateStarSparkleGlint(ItemStack stack) {
        return StarSparkleContent.hasOnlyStarSparkle(stack)
                && !EnchantHelper.hasGlintRune(stack);
    }
}
