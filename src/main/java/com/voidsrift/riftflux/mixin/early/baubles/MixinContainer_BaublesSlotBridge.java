package com.voidsrift.riftflux.mixin.early.baubles;

import com.voidsrift.riftflux.baubles.BaublesInventoryBridge;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Installs server window slots before its initial contents are sent to the player. */
@Mixin(Container.class)
public abstract class MixinContainer_BaublesSlotBridge {
    @Inject(
            method = "addCraftingToCrafters",
            at = @At("HEAD")
    )
    private void rf$installBaubleSlotsBeforeSync(ICrafting listener, CallbackInfo ci) {
        if (listener instanceof EntityPlayer) {
            BaublesInventoryBridge.install((Container) (Object) this, (EntityPlayer) listener);
        }
    }
}
