package com.voidsrift.riftflux.mixin.late.nei;

import com.voidsrift.riftflux.client.WorldSelectionCache;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;

/**
 * NEI calls reloadSaves from GuiOpenEvent whenever the world selection screen opens, including on return from its
 * rename, delete and create screens. It runs vanilla getSaveList on the client thread, fully parsing every level.dat,
 * only to delete saves/NEI/local data of worlds that no longer exist. The world selection loader performs the same
 * pruning from its own background scan.
 */
@Pseudo
@Mixin(targets = "codechicken.nei.NEIClientConfig", remap = false)
public abstract class MixinNEIClientConfig_AsyncSaveReload {
    @Inject(method = "reloadSaves()V", at = @At("HEAD"), cancellable = true, require = 1)
    private static void riftflux$reloadSavesOnWorldSelectionLoader(CallbackInfo ci) {
        ci.cancel();
        Minecraft minecraft = Minecraft.getMinecraft();
        File neiLocalDirectory = new File(minecraft.mcDataDir, "saves/NEI/local");
        if (neiLocalDirectory.exists()) {
            WorldSelectionCache.requestNeiLocalPrune(neiLocalDirectory, minecraft.getSaveLoader());
        }
    }
}
