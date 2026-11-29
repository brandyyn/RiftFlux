package com.voidsrift.riftflux.mixin.early.chromaticraft;

import Reika.ChromatiCraft.API.AbilityAPI;
import Reika.ChromatiCraft.Registry.Chromabilities;
import com.voidsrift.riftflux.mixin.accessor.EntityCustomDataAccessor;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Missing ability data is false; querying it must not create entity data or empty child compounds. */
@Mixin(value = Chromabilities.class, remap = false)
public abstract class MixinChromabilities_ReadOnlyAbilityChecks {

    @Inject(method = {
            "enabledOn(Lnet/minecraft/entity/player/EntityPlayer;LReika/ChromatiCraft/API/AbilityAPI$Ability;)Z",
            "playerHasAbility(Lnet/minecraft/entity/player/EntityPlayer;LReika/ChromatiCraft/API/AbilityAPI$Ability;)Z"
    }, at = @At("HEAD"), cancellable = true, require = 1)
    private static void riftflux$rejectMissingAbilityData(EntityPlayer player, AbilityAPI.Ability ability,
            CallbackInfoReturnable<Boolean> cir) {
        // Keep the original null-player diagnostics and invalid-ability behavior.
        if (player == null || ability == null) {
            return;
        }
        NBTTagCompound data = ((EntityCustomDataAccessor) player).riftflux$getCustomEntityDataOrNull();
        if (data == null || !(data.getTag("chromabilities") instanceof NBTTagCompound)) {
            cir.setReturnValue(false);
        }
        // Existing data stays on ChromatiCraft's live read path, including external ability implementations.
    }
}
