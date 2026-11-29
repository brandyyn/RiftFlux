package com.voidsrift.riftflux.mixin.early;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/** Preserves vanilla's null result while remembering that it was already computed. */
@Mixin(ItemPotion.class)
public abstract class MixinItemPotion_EmptyEffectCache {
    @Unique
    private final IntOpenHashSet riftflux$emptyEffectMetadata = new IntOpenHashSet();

    @Inject(method = "getEffects(I)Ljava/util/List;", at = @At("HEAD"), cancellable = true)
    private void riftflux$cachedEmptyEffects(int metadata, CallbackInfoReturnable<List> cir) {
        if (riftflux$emptyEffectMetadata.contains(metadata)) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "getEffects(Lnet/minecraft/item/ItemStack;)Ljava/util/List;",
            at = @At("HEAD"), cancellable = true)
    private void riftflux$cachedEmptyStackEffects(ItemStack stack, CallbackInfoReturnable<List> cir) {
        if (riftflux$emptyEffectMetadata.contains(stack.getItemDamage())
                && !(stack.hasTagCompound() && stack.getTagCompound().hasKey("CustomPotionEffects", 9))) {
            cir.setReturnValue(null);
        }
    }

    // Only the metadata path calls PotionHelper here; custom NBT and subclass overrides stay intact.
    // Non-null results continue to use vanilla's existing effect cache and list identity.
    @Redirect(method = {"getEffects(I)Ljava/util/List;",
            "getEffects(Lnet/minecraft/item/ItemStack;)Ljava/util/List;"},
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/potion/PotionHelper;getPotionEffects(IZ)Ljava/util/List;"),
            require = 2)
    private List riftflux$rememberEmptyEffects(int metadata, boolean includeUsable) {
        List effects = PotionHelper.getPotionEffects(metadata, includeUsable);
        if (effects == null) {
            riftflux$emptyEffectMetadata.add(metadata);
        }
        return effects;
    }
}
