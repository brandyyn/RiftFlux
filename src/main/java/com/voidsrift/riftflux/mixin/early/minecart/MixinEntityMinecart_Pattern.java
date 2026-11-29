package com.voidsrift.riftflux.mixin.early.minecart;

import com.voidsrift.riftflux.mixinhooks.ICartPattern;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Cart pattern and paint state. Plain carts store and save nothing, unlike CartLivery's extended properties, which every
 * cart created and saved.
 */
@Mixin(EntityMinecart.class)
public abstract class MixinEntityMinecart_Pattern implements ICartPattern {
    @Unique
    private static final String RIFTFLUX$PATTERN_TAG = "RiftFluxPattern";

    @Unique
    private byte riftflux$paint = -1;

    @Unique
    private byte riftflux$patternColor;

    @Unique
    private String riftflux$pattern;

    @Override
    public int riftflux$getPaint() {
        return riftflux$paint;
    }

    @Override
    public int riftflux$getPatternColor() {
        return riftflux$patternColor;
    }

    @Override
    public String riftflux$getPattern() {
        return riftflux$pattern;
    }

    @Override
    public void riftflux$setPattern(int base, int patternColor, String pattern) {
        riftflux$paint = (byte) (base >= 0 && base < 16 ? base : -1);
        riftflux$patternColor = (byte) (patternColor & 15);
        riftflux$pattern = pattern == null || pattern.isEmpty() ? null : pattern;
    }

    @Override
    public boolean riftflux$hasPattern() {
        return riftflux$paint >= 0 || riftflux$pattern != null;
    }

    @Inject(method = "writeEntityToNBT", at = @At("TAIL"))
    private void riftflux$savePattern(NBTTagCompound tag, CallbackInfo ci) {
        if (!riftflux$hasPattern()) {
            return;
        }
        NBTTagCompound saved = new NBTTagCompound();
        saved.setByte("Base", riftflux$paint);
        saved.setByte("PatternColor", riftflux$patternColor);
        if (riftflux$pattern != null) {
            saved.setString("Pattern", riftflux$pattern);
        }
        tag.setTag(RIFTFLUX$PATTERN_TAG, saved);
    }

    @Inject(method = "readEntityFromNBT", at = @At("TAIL"))
    private void riftflux$loadPattern(NBTTagCompound tag, CallbackInfo ci) {
        if (!tag.hasKey(RIFTFLUX$PATTERN_TAG, 10)) {
            return;
        }
        NBTTagCompound saved = tag.getCompoundTag(RIFTFLUX$PATTERN_TAG);
        riftflux$setPattern(saved.getByte("Base"), saved.getByte("PatternColor"), saved.getString("Pattern"));
    }
}
