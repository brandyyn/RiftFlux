package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.combat.BowCenteringHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Captures the actual item-use stack around any bow's release callback. */
@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer_BowCenteringContext {

    @Inject(method = "stopUsingItem()V", at = @At("HEAD"))
    private void riftflux$beginBowReleaseContext(CallbackInfo ci) {
        EntityPlayer player = (EntityPlayer) (Object) this;
        ItemStack itemInUse = player.getItemInUse();
        // Keep a stack entry even for a non-bow release. This preserves nested
        // callback scope so it cannot expose an outer bow context by accident.
        // This is a generic vanilla use-state snapshot, not proof of which
        // Battlegear hand released the arrow. ItemBow/Battlegear's own release
        // callbacks publish an authoritative stack inside this scope.
        BowCenteringHelper.setFiringBow(player, itemInUse, false);
    }

    @Inject(method = "stopUsingItem()V", at = @At("RETURN"))
    private void riftflux$endBowReleaseContext(CallbackInfo ci) {
        BowCenteringHelper.clearFiringBow();
    }
}
