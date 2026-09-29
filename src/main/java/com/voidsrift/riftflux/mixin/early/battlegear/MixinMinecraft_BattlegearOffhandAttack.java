package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.battlegear.BattlegearOffhandAttack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.GameSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds Backhand-style right-click attacks for Battlegear offhand weapons. */
// Run before Battlegear/Backhand right-click handlers so their shield/use
// branch cannot consume the click before RiftFlux checks the offhand weapon.
@Mixin(value = Minecraft.class, priority = 2000)
public abstract class MixinMinecraft_BattlegearOffhandAttack {
    @Shadow
    private int rightClickDelayTimer;

    @Shadow
    public GameSettings gameSettings;

    @Unique
    private boolean riftflux$wasUseItemKeyDown;

    @Inject(method = "runTick", at = @At("HEAD"), require = 1)
    private void riftflux$resetUseItemKeyState(CallbackInfo ci) {
        if (gameSettings == null || !gameSettings.keyBindUseItem.getIsKeyPressed()) {
            riftflux$wasUseItemKeyDown = false;
            BattlegearOffhandAttack.clearRepeatedUseClick();
        }
    }

    @Inject(method = "func_147121_ag", at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$attackWithOffhand(CallbackInfo ci) {
        boolean useItemKeyDown = gameSettings != null && gameSettings.keyBindUseItem.getIsKeyPressed();
        boolean repeatedUseClick = riftflux$wasUseItemKeyDown && useItemKeyDown;
        riftflux$wasUseItemKeyDown = useItemKeyDown;
        BattlegearOffhandAttack.setRepeatedUseClick(repeatedUseClick);

        if (BattlegearOffhandAttack.tryRightClickAttack((Minecraft) (Object) this, repeatedUseClick)) {
            rightClickDelayTimer = 4;
            BattlegearOffhandAttack.clearRepeatedUseClick();
            ci.cancel();
        }
    }

    @Inject(method = "func_147121_ag", at = @At("RETURN"), require = 1)
    private void riftflux$clearRepeatedUseClick(CallbackInfo ci) {
        BattlegearOffhandAttack.clearRepeatedUseClick();
    }
}
