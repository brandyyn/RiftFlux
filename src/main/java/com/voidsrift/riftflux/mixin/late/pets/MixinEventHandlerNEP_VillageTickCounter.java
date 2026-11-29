package com.voidsrift.riftflux.mixin.late.pets;

import com.voidsrift.riftflux.mixin.accessor.VillageCollectionAccessor;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * NotEnoughPets reads VillageCollection.tickCounter through ReflectionHelper on every world tick. ReflectionHelper
 * tries the development name first, which fails (and throws NoSuchFieldException) in the obfuscated game, so every
 * tick threw before falling back. A typed accessor reads the same field.
 */
@Pseudo
@Mixin(targets = "astrotibs.notenoughpets.events.EventHandlerNEP", remap = false)
public abstract class MixinEventHandlerNEP_VillageTickCounter {
    @Redirect(method = "spawnStraysWithVillageTick", at = @At(value = "INVOKE",
            target = "Lcpw/mods/fml/relauncher/ReflectionHelper;getPrivateValue(Ljava/lang/Class;Ljava/lang/Object;[Ljava/lang/String;)Ljava/lang/Object;"),
            require = 1)
    private Object riftflux$readTickCounter(Class<?> owner, Object villages, String[] names) {
        return Integer.valueOf(((VillageCollectionAccessor) villages).riftflux$getTickCounter());
    }
}
