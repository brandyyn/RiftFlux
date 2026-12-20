package com.voidsrift.riftflux.mixin.late.tragicmc;

import java.util.UUID;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Caches TragicMC MiscEvents.onUpdate's constant Overlord Armor health AttributeModifier UUID
 * instead of calling UUID.fromString(...) on every player tick.
 */
@Pseudo
@Mixin(targets = "tragicneko.tragicmc.events.MiscEvents", remap = false)
public abstract class MixinTragicMiscEvents_CacheUuid {

    @Unique
    private static final String RIFTFLUX$OVERLORD_UUID_STR = "1fc1fb49-44ae-4cc2-a6d2-c3109188c9d2";

    @Unique
    private static final UUID RIFTFLUX$OVERLORD_UUID = UUID.fromString(RIFTFLUX$OVERLORD_UUID_STR);

    @Redirect(
            method = "onUpdate(Lnet/minecraftforge/event/entity/living/LivingEvent$LivingUpdateEvent;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/UUID;fromString(Ljava/lang/String;)Ljava/util/UUID;",
                    remap = false
            ),
            require = 0
    )
    private UUID riftflux$cacheOverlordUuid(String name) {
        if (RIFTFLUX$OVERLORD_UUID_STR.equals(name)) {
            return RIFTFLUX$OVERLORD_UUID;
        }
        return UUID.fromString(name);
    }
}
