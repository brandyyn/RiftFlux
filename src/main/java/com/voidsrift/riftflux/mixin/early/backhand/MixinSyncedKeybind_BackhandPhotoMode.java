package com.voidsrift.riftflux.mixin.early.backhand;

import com.voidsrift.riftflux.client.photomode.PhotoModeExternalKeySuppressions;
import cpw.mods.fml.common.gameevent.TickEvent;
import com.gtnewhorizon.gtnhlib.keybind.SyncedKeybind;
import com.voidsrift.riftflux.compat.BackhandSwapKeyAccess;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.gtnewhorizon.gtnhlib.keybind.SyncedKeybind", remap = false)
public abstract class MixinSyncedKeybind_BackhandPhotoMode {

    @Inject(method = "isKeyDown", at = @At("HEAD"), cancellable = true)
    private void riftflux$suppressBackhandSwapInPhotoCamera(EntityPlayer player, CallbackInfoReturnable<Boolean> cir) {
        if (riftflux$shouldSuppress(this)) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }

    @Inject(method = "onClientTick", at = @At("HEAD"), require = 0)
    private static void riftflux$suppressBackhandSwapBeforeClientTick(TickEvent.ClientTickEvent event, CallbackInfo ci) {
        if (event.phase != TickEvent.Phase.START) return;
        riftflux$releaseBackhandSwapKey();
    }

    @Unique
    private static boolean riftflux$shouldSuppress(Object keybind) {
        if (!PhotoModeExternalKeySuppressions.shouldSuppressBackhandSwapKey()
                || keybind == null
                || keybind != BackhandSwapKeyAccess.get()) {
            return false;
        }

        KeyBinding keyBinding = ((SyncedKeybind) keybind).getKeybinding();
        if (keyBinding != null && keyBinding.getIsKeyPressed()) {
            KeyBinding.setKeyBindState(keyBinding.getKeyCode(), false);
        }
        return true;
    }

    @Unique
    private static void riftflux$releaseBackhandSwapKey() {
        if (!PhotoModeExternalKeySuppressions.shouldSuppressBackhandSwapKey()) {
            return;
        }

        SyncedKeybind swapKey = BackhandSwapKeyAccess.get();
        KeyBinding keyBinding = swapKey == null ? null : swapKey.getKeybinding();
        if (keyBinding != null && keyBinding.getIsKeyPressed()) {
            KeyBinding.setKeyBindState(keyBinding.getKeyCode(), false);
        }
    }

}
