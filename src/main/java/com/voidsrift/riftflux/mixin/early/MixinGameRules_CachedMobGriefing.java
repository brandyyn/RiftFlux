package com.voidsrift.riftflux.mixin.early;

import net.minecraft.world.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * mobGriefing is checked by name many times per tick (loot pickup, creepers, endermen, door breaking, modded mobs);
 * each check walks the rule TreeMap and compares the stored text with "true". The result is remembered per GameRules
 * instance and forgotten whenever any rule is added or set, which is the only way rule values change (NBT loading and
 * /gamerule both go through setOrCreateGameRule).
 */
@Mixin(GameRules.class)
public abstract class MixinGameRules_CachedMobGriefing {
    @Unique private static final String RIFTFLUX$MOB_GRIEFING = "mobGriefing";
    @Unique private boolean riftflux$mobGriefingKnown;
    @Unique private boolean riftflux$mobGriefing;

    @Inject(method = "getGameRuleBooleanValue", at = @At("HEAD"), cancellable = true)
    private void riftflux$cachedRead(String name, CallbackInfoReturnable<Boolean> cir) {
        if (this.riftflux$mobGriefingKnown && RIFTFLUX$MOB_GRIEFING.equals(name)) {
            cir.setReturnValue(this.riftflux$mobGriefing);
        }
    }

    @Inject(method = "getGameRuleBooleanValue", at = @At("RETURN"))
    private void riftflux$remember(String name, CallbackInfoReturnable<Boolean> cir) {
        if (!this.riftflux$mobGriefingKnown && RIFTFLUX$MOB_GRIEFING.equals(name)) {
            this.riftflux$mobGriefing = cir.getReturnValueZ();
            this.riftflux$mobGriefingKnown = true;
        }
    }

    @Inject(method = {"setOrCreateGameRule", "addGameRule"}, at = @At("TAIL"))
    private void riftflux$forget(CallbackInfo ci) {
        this.riftflux$mobGriefingKnown = false;
    }
}
