package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.battlegear.BattlegearInventoryBridge;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Installs weapon slots after Baubles and before the initial server window sync. */
@Mixin(value = Container.class, priority = 900)
public abstract class MixinContainer_BattlegearSlotBridge {
    @Inject(
            method = "addCraftingToCrafters",
            at = @At("HEAD")
    )
    private void rf$installBattlegearSlotsBeforeSync(ICrafting listener, CallbackInfo ci) {
        if (listener instanceof EntityPlayer) {
            BattlegearInventoryBridge.install((Container) (Object) this, (EntityPlayer) listener);
        }
    }
}
