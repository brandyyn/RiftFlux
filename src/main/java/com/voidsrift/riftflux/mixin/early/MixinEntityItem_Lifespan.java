package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.tweaks.SurvivalTweaks;
import net.minecraft.entity.item.EntityItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Applies the configured lifespan once when a new item drop is created, so there is no per-tick or
 * per-join cost. Items loaded from saves use another constructor and keep their stored lifespan.
 */
@Mixin(EntityItem.class)
public abstract class MixinEntityItem_Lifespan {
    @Inject(method = "<init>(Lnet/minecraft/world/World;DDDLnet/minecraft/item/ItemStack;)V", at = @At("RETURN"))
    private void riftflux$applyLifespan(CallbackInfo ci) {
        EntityItem item = (EntityItem) (Object) this;
        // Items whose mod sets its own lifespan keep it.
        if (item.lifespan == SurvivalTweaks.VANILLA_LIFESPAN) {
            item.lifespan = SurvivalTweaks.newItemLifespan();
        }
    }
}
