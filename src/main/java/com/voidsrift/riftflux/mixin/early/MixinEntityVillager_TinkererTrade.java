package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.terraarts.TerraArtsGoblinTinkererContent;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.village.MerchantRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Lets a visiting Goblin Tinkerer know he has been traded with, so he can stay past sunset. */
@Mixin(EntityVillager.class)
public abstract class MixinEntityVillager_TinkererTrade {
    @Inject(method = "useRecipe", at = @At("HEAD"))
    private void riftflux$noteTrade(MerchantRecipe recipe, CallbackInfo ci) {
        TerraArtsGoblinTinkererContent.onTrade((EntityVillager) (Object) this);
    }
}
