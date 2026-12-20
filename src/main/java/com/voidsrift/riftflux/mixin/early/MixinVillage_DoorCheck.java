package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.optimization.VillageDoorScan;
import net.minecraft.village.Village;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * {@code AllocationFreeVillageDoorChecks}: every village checks each of its doors every tick. Hodgepodge's wrap of
 * that check boxes three Integers and allocates an argument array per door. This answers it directly with the same
 * rule (a door in an unloaded chunk is gone), which also skips that wrap.
 */
@Mixin(Village.class)
public abstract class MixinVillage_DoorCheck {
    @Shadow private World worldObj;

    @Inject(method = "isBlockDoor", at = @At("HEAD"), cancellable = true)
    private void riftflux$checkDoor(int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        // Boolean.valueOf returns the shared constants.
        cir.setReturnValue(VillageDoorScan.isLoadedWoodenDoor(this.worldObj, x, y, z));
    }
}
