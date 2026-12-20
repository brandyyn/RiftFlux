package com.voidsrift.riftflux.mixin.late.fairylights;

import com.voidsrift.riftflux.optimization.FairyLightsFastenerIndex;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Maintains the client-side Fairy Lights fastener lifecycle index on load, validation,
 * invalidation, and chunk unload.
 */
@Pseudo
@Mixin(targets = "com.pau101.fairylights.tileentity.TileEntityConnectionFastener", remap = false)
public abstract class MixinTileEntityConnectionFastener_Index extends TileEntity {
    @Inject(method = {"func_145834_a", "setWorldObj"}, at = @At("HEAD"), require = 1)
    private void riftflux$untrackPreviousWorld(World worldIn, CallbackInfo ci) {
        if (this.worldObj != null && this.worldObj != worldIn) {
            FairyLightsFastenerIndex.untrack(this.worldObj, this);
        }
    }

    @Inject(method = {"func_145834_a", "setWorldObj"}, at = @At("RETURN"), require = 1)
    private void riftflux$trackNewWorld(World worldIn, CallbackInfo ci) {
        if (worldIn != null && worldIn.isRemote && !this.isInvalid()) {
            FairyLightsFastenerIndex.track(worldIn, this);
        }
    }

    @Override
    public void validate() {
        super.validate();
        if (this.worldObj != null && this.worldObj.isRemote) {
            FairyLightsFastenerIndex.track(this.worldObj, this);
        }
    }

    @Override
    public void invalidate() {
        if (this.worldObj != null && this.worldObj.isRemote) {
            FairyLightsFastenerIndex.untrack(this.worldObj, this);
        }
        super.invalidate();
    }

    @Override
    public void onChunkUnload() {
        if (this.worldObj != null && this.worldObj.isRemote) {
            FairyLightsFastenerIndex.untrack(this.worldObj, this);
        }
        super.onChunkUnload();
    }
}
