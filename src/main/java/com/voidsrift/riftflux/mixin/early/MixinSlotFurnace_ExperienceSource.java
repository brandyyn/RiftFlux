package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.tweaks.SurvivalTweaks;
import net.minecraft.inventory.SlotFurnace;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tags experience orbs spawned by taking furnace output with the smelting source percentage. */
@Mixin(SlotFurnace.class)
public abstract class MixinSlotFurnace_ExperienceSource {
    @Unique
    private int riftflux$previousXpSource;

    @Inject(method = "onCrafting(Lnet/minecraft/item/ItemStack;)V", at = @At("HEAD"))
    private void riftflux$beginXpSource(net.minecraft.item.ItemStack stack, CallbackInfo ci) {
        this.riftflux$previousXpSource = SurvivalTweaks.beginExperienceSource(SurvivalTweaks.XP_SMELTING);
    }

    @Inject(method = "onCrafting(Lnet/minecraft/item/ItemStack;)V", at = @At("RETURN"))
    private void riftflux$endXpSource(net.minecraft.item.ItemStack stack, CallbackInfo ci) {
        SurvivalTweaks.endExperienceSource(this.riftflux$previousXpSource);
    }
}
