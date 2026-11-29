package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.mixinhooks.IAgeLockable;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Magic Powder age lock. The in-memory flag mirrors the saved tag so the per-tick check is a
 * field read; only the server-side age counter is frozen, the client follows the synced child flag.
 */
@Mixin(EntityAgeable.class)
public abstract class MixinEntityAgeable_AgeLock implements IAgeLockable {
    @Unique
    private static final String riftflux$AGE_LOCK_TAG = "RiftFluxAgeLocked";

    @Unique
    private boolean riftflux$ageLocked;

    @Override
    public boolean riftflux$isAgeLocked() {
        return this.riftflux$ageLocked;
    }

    @Override
    public void riftflux$setAgeLocked(boolean locked) {
        this.riftflux$ageLocked = locked;
    }

    @Redirect(method = "onLivingUpdate",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityAgeable;setGrowingAge(I)V"))
    private void riftflux$freezeAgeTick(EntityAgeable self, int age) {
        if (!this.riftflux$ageLocked) {
            self.setGrowingAge(age);
        }
    }

    @Inject(method = "addGrowth", at = @At("HEAD"), cancellable = true)
    private void riftflux$blockFedGrowth(int amount, CallbackInfo ci) {
        if (this.riftflux$ageLocked) {
            ci.cancel();
        }
    }

    @Inject(method = "writeEntityToNBT", at = @At("TAIL"))
    private void riftflux$writeAgeLock(NBTTagCompound tag, CallbackInfo ci) {
        if (this.riftflux$ageLocked) {
            tag.setBoolean(riftflux$AGE_LOCK_TAG, true);
        }
    }

    @Inject(method = "readEntityFromNBT", at = @At("TAIL"))
    private void riftflux$readAgeLock(NBTTagCompound tag, CallbackInfo ci) {
        this.riftflux$ageLocked = tag.getBoolean(riftflux$AGE_LOCK_TAG);
    }
}
