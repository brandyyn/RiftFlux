package com.voidsrift.riftflux.mixin.early.notenoughpets;

import com.voidsrift.riftflux.notenoughpets.MooshroomVariant;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Saves the brown mooshroom colour. EntityMooshroom has no NBT methods of its own, so this hooks the inherited
 * EntityAnimal ones and rejects every other animal with one type check (NBT saving is not a hot path).
 */
@Mixin(EntityAnimal.class)
public abstract class MixinEntityAnimal_MooshroomNbt {
    private static final String NBT_KEY = "RiftFluxMooshroomType";

    @Inject(method = "writeEntityToNBT", at = @At("RETURN"))
    private void riftflux$writeMooshroomType(NBTTagCompound tag, CallbackInfo ci) {
        if (!((Object) this instanceof EntityMooshroom)) return;
        int type = ((MooshroomVariant) this).riftflux$getMooshroomType();
        if (type != MooshroomVariant.RED) tag.setByte(NBT_KEY, (byte) type);
    }

    @Inject(method = "readEntityFromNBT", at = @At("RETURN"))
    private void riftflux$readMooshroomType(NBTTagCompound tag, CallbackInfo ci) {
        if (!((Object) this instanceof EntityMooshroom)) return;
        ((MooshroomVariant) this).riftflux$setMooshroomType(tag.getByte(NBT_KEY));
    }
}
