package com.voidsrift.riftflux.mixin.late.network;

import com.llamalad7.mixinextras.injector.WrapWithCondition;
import cpw.mods.fml.common.eventhandler.EventBus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** DPU deliberately leaves this handler absent when its native version-check setting is off. */
@Pseudo
@Mixin(targets = "me.superckl.dpu.proxy.CommonProxy", remap = false)
public abstract class MixinDpuOptionalVersionHandler {
    @WrapWithCondition(method = "registerHandlers", at = @At(value = "INVOKE",
            target = "Lcpw/mods/fml/common/eventhandler/EventBus;register(Ljava/lang/Object;)V",
            ordinal = 3), require = 1)
    private boolean riftflux$registerExistingVersionHandler(EventBus bus, Object versionChecker) {
        // Only the fourth registration is the optional updater; gameplay/config handlers remain unchanged.
        return versionChecker != null;
    }
}
