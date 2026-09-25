package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.entity.TntIgnitionEvents;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.management.ItemInWorldManager;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Owns the server's final player block-harvest path for placed TNT.  Forge's
 * BreakEvent is not a reliable interception point for the client digging
 * packet on every 1.7.10 installation; this runs before vanilla can remove
 * the block and converts it to a primed entity instead.
 */
@Mixin(ItemInWorldManager.class)
public abstract class MixinItemInWorldManager_TntIgnition {
    @Shadow
    public World theWorld;

    @Shadow
    public EntityPlayerMP thisPlayerMP;

    @Inject(method = "tryHarvestBlock", at = @At("HEAD"), cancellable = true)
    private void riftflux$ignitePlacedTnt(int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (TntIgnitionEvents.tryIgnitePlacedTnt(this.theWorld, x, y, z, this.thisPlayerMP)) {
            cir.setReturnValue(true);
        }
    }

    /**
     * Normal survival digging finishes through this void helper on 1.7.10.
     * Intercept it before vanilla harvests the block, otherwise TNT is dropped
     * even though the public tryHarvestBlock wrapper was mixed successfully.
     */
    @Inject(method = "uncheckedTryHarvestBlock", at = @At("HEAD"), cancellable = true)
    private void riftflux$ignitePlacedTntUnchecked(int x, int y, int z, CallbackInfo ci) {
        if (TntIgnitionEvents.tryIgnitePlacedTnt(this.theWorld, x, y, z, this.thisPlayerMP)) {
            ci.cancel();
        }
    }
}
