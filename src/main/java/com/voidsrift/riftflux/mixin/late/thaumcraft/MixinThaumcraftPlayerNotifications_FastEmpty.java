package com.voidsrift.riftflux.mixin.late.thaumcraft;

import java.util.ArrayList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Avoids allocating a fresh ArrayList and Iterator on every HUD render frame in Thaumcraft's
 * PlayerNotifications.getListAndUpdate and getAspectListAndUpdate when the lists are empty.
 */
@Pseudo
@Mixin(targets = "thaumcraft.client.lib.PlayerNotifications", remap = false)
public abstract class MixinThaumcraftPlayerNotifications_FastEmpty {

    @Shadow(remap = false)
    public static ArrayList<?> notificationList;

    @Shadow(remap = false)
    public static ArrayList<?> aspectList;

    @Inject(
            method = "getListAndUpdate(J)Ljava/util/ArrayList;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private static void riftflux$fastEmptyNotifications(long time, CallbackInfoReturnable<ArrayList<?>> cir) {
        ArrayList<?> list = notificationList;
        if (list != null && list.isEmpty()) {
            cir.setReturnValue(list);
        }
    }

    @Inject(
            method = "getAspectListAndUpdate(J)Ljava/util/ArrayList;",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 0
    )
    private static void riftflux$fastEmptyAspectNotifications(long time, CallbackInfoReturnable<ArrayList<?>> cir) {
        ArrayList<?> list = aspectList;
        if (list != null && list.isEmpty()) {
            cir.setReturnValue(list);
        }
    }
}
