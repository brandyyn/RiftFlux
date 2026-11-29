package com.voidsrift.riftflux.mixin.late.aether;

import com.voidsrift.riftflux.mixinhooks.EntityLivingBaseJumpAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Avoid the failed development-name lookup on every production player update. */
@Pseudo
@Mixin(targets = "com.gildedgames.the_aether.player.PlayerAether", remap = false)
public abstract class MixinPlayerAether_JumpStateAccess {
    @Redirect(
            method = "onUpdate",
            at = @At(value = "INVOKE", target = "Lcpw/mods/fml/relauncher/ReflectionHelper;getPrivateValue(Ljava/lang/Class;Ljava/lang/Object;[Ljava/lang/String;)Ljava/lang/Object;", remap = false),
            remap = false, require = 1, allow = 1)
    private Object riftflux$readJumpState(Class<?> owner, Object player, String[] fieldNames) {
        // The caller immediately unboxes this Boolean; valueOf uses the shared constants.
        return Boolean.valueOf(((EntityLivingBaseJumpAccessor) player).riftflux$isJumping());
    }
}
