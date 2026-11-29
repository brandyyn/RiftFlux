package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.mixinhooks.ISpawnerOrigin;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Remembers that a mob came from a spawner block, for conditional drop rules with spawned=.
 * Registered only when such a rule exists. The tag is written only for spawner mobs.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_SpawnerOrigin implements ISpawnerOrigin {
    @Unique
    private static final String riftflux$FROM_SPAWNER_TAG = "RiftFluxFromSpawner";

    @Unique
    private boolean riftflux$fromSpawner;

    @Override
    public boolean riftflux$isFromSpawner() {
        return this.riftflux$fromSpawner;
    }

    @Override
    public void riftflux$markFromSpawner() {
        this.riftflux$fromSpawner = true;
    }

    @Inject(method = "writeEntityToNBT", at = @At("TAIL"))
    private void riftflux$writeSpawnerOrigin(NBTTagCompound tag, CallbackInfo ci) {
        if (this.riftflux$fromSpawner) {
            tag.setBoolean(riftflux$FROM_SPAWNER_TAG, true);
        }
    }

    @Inject(method = "readEntityFromNBT", at = @At("TAIL"))
    private void riftflux$readSpawnerOrigin(NBTTagCompound tag, CallbackInfo ci) {
        this.riftflux$fromSpawner = tag.getBoolean(riftflux$FROM_SPAWNER_TAG);
    }
}
