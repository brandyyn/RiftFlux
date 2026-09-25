package com.voidsrift.riftflux.mixin.early;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Preserves potion IDs when a mod replaces PotionEffect's NBT reader.
 *
 * EndlessIDs stores IDs above the legacy byte range in IdExtended.  Some
 * compatibility mixins overwrite the vanilla reader and only inspect Id,
 * which turns a valid extended effect into an unrelated or missing potion
 * before EntityLivingBase can apply it.
 */
@Mixin(value = PotionEffect.class, priority = 500)
public abstract class MixinPotionEffect_ReadExtendedIds {

    @Inject(method = "readCustomPotionEffectFromNBT", at = @At("HEAD"), cancellable = true)
    private static void riftflux$readExtendedPotionId(
            NBTTagCompound tag,
            CallbackInfoReturnable<PotionEffect> cir
    ) {
        final int potionId;
        if (tag.hasKey("IdExtended", 3)) {
            potionId = tag.getInteger("IdExtended");
        } else if (tag.hasKey("Id", 3)) {
            // DragonAPI writes widened legacy IDs as an NBT integer.
            potionId = tag.getInteger("Id");
        } else if (tag.hasKey("Id", 1)) {
            // Vanilla and EndlessIDs' compact form use an NBT byte.
            potionId = tag.getByte("Id") & 255;
        } else {
            cir.setReturnValue(null);
            return;
        }

        Potion[] potionTypes = Potion.potionTypes;
        if (potionId < 0 || potionId >= potionTypes.length || potionTypes[potionId] == null) {
            cir.setReturnValue(null);
            return;
        }

        cir.setReturnValue(new PotionEffect(
                potionId,
                tag.getInteger("Duration"),
                tag.getByte("Amplifier"),
                tag.getBoolean("Ambient")
        ));
    }
}
