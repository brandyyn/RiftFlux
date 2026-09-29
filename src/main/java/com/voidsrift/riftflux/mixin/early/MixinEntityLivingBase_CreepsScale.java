package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.morecreeps.util.ICreepsScalable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Shrink/grow ray scale for every living entity ({@code CreepsEntityScale}).
 *
 * <p>The unscaled size is whatever the entity last passed to {@code setSize} ({@link #riftflux$afterSetSize}, called by
 * {@code MixinEntity_CreepsScaleSize}); the scaled hitbox is written straight to the size fields and bounding box, never
 * through {@code setSize}. Resizing through {@code setSize} fed the scaled size back into entities that store their size
 * and re-apply it every tick (every {@code EntityAgeable}: pigs, cows, villagers...), so the scale compounded each tick
 * until the hitbox was huge enough to hang the server, or small enough to vanish.</p>
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_CreepsScale extends Entity implements ICreepsScalable {
    @Unique
    private static final String riftflux$SCALE_TAG = "RiftFluxRayScale";

    @Unique
    private float riftflux$creepsScale = 1.0F;
    @Unique
    private float riftflux$baseWidth = -1.0F;
    @Unique
    private float riftflux$baseHeight;
    /** Set by NBT loading: apply the scale on the first tick, once subclasses have loaded their own size. */
    @Unique
    private boolean riftflux$pendingScale;
    /** Set by NBT loading; mob sizes only roll a size for newly created entities. */
    @Unique
    private boolean riftflux$loadedFromSave;

    @Override
    public boolean riftflux$wasLoadedFromSave() {
        return riftflux$loadedFromSave;
    }

    public MixinEntityLivingBase_CreepsScale(World world) {
        super(world);
    }

    @Override
    public float riftflux$getCreepsScale() {
        return riftflux$creepsScale;
    }

    @Override
    public void riftflux$setCreepsScale(float scale) {
        if (riftflux$baseWidth < 0.0F) {
            riftflux$baseWidth = width;
            riftflux$baseHeight = height;
        }
        riftflux$creepsScale = scale;
        riftflux$applyScale();
    }

    @Override
    public void riftflux$afterSetSize() {
        riftflux$baseWidth = width;
        riftflux$baseHeight = height;
        // 0 only while Entity's constructor calls setSize, before this class's field initialisers ran.
        if (riftflux$creepsScale != 1.0F && riftflux$creepsScale != 0.0F) {
            riftflux$applyScale();
        }
    }

    /** Writes the scaled size to the fields and re-centres the bounding box, like {@code setSize} plus {@code setPosition}. */
    @Unique
    private void riftflux$applyScale() {
        width = riftflux$baseWidth * riftflux$creepsScale;
        height = riftflux$baseHeight * riftflux$creepsScale;
        setPosition(posX, posY, posZ);
    }

    @Inject(method = "onUpdate()V", at = @At("HEAD"))
    private void riftflux$applyLoadedCreepsScale(CallbackInfo ci) {
        if (riftflux$pendingScale) {
            riftflux$pendingScale = false;
            riftflux$setCreepsScale(riftflux$creepsScale);
        }
    }

    @Inject(method = "writeEntityToNBT(Lnet/minecraft/nbt/NBTTagCompound;)V", at = @At("RETURN"))
    private void riftflux$writeCreepsScale(NBTTagCompound tag, CallbackInfo ci) {
        if (riftflux$creepsScale != 1.0F) {
            tag.setFloat(riftflux$SCALE_TAG, riftflux$creepsScale);
        }
    }

    @Inject(method = "readEntityFromNBT(Lnet/minecraft/nbt/NBTTagCompound;)V", at = @At("RETURN"))
    private void riftflux$readCreepsScale(NBTTagCompound tag, CallbackInfo ci) {
        riftflux$loadedFromSave = true;
        if (tag.hasKey(riftflux$SCALE_TAG)) {
            riftflux$creepsScale = tag.getFloat(riftflux$SCALE_TAG);
            riftflux$pendingScale = true;
        }
    }
}
