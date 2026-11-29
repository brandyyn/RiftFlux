package com.voidsrift.riftflux.mixin.late.serverutilities;

import com.voidsrift.riftflux.client.ServerUtilitiesBackupScanner;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.File;
import java.util.List;
import java.util.Set;

/**
 * GuiRestoreBackup.onGuiInit opens every backup archive on the client thread: on the first GUI init after launch
 * and whenever the backup folder gains files. The scan now runs in the background and its result is installed on
 * the client thread before the next read of the backup map. The Restore button stays disabled until then.
 */
@Pseudo
@Mixin(targets = "serverutils.client.gui.GuiRestoreBackup", remap = false)
public abstract class MixinGuiRestoreBackup_AsyncBackupScan {
    @Shadow
    private static Object2ObjectMap<String, List<File>> worldBackups;

    @Shadow
    @Final
    private static Set<File> allBackupFiles;

    @Redirect(
            method = "onGuiInit",
            at = @At(value = "INVOKE", target = "Lserverutils/client/gui/GuiRestoreBackup;preProcess()V"),
            require = 2)
    private static void riftflux$scanBackupsInBackground() {
        ServerUtilitiesBackupScanner.request();
    }

    @Inject(method = "onGuiInit", at = @At("HEAD"), require = 1)
    private static void riftflux$installScanBeforeInit(CallbackInfo ci) {
        riftflux$installFinishedScan();
    }

    // The Restore button reads the map through this synthetic accessor every frame while the world list is shown.
    @Inject(method = "access$400", at = @At("HEAD"), require = 1)
    private static void riftflux$installScanBeforeRead(CallbackInfoReturnable<Object2ObjectMap> cir) {
        riftflux$installFinishedScan();
    }

    private static void riftflux$installFinishedScan() {
        ServerUtilitiesBackupScanner.Result result = ServerUtilitiesBackupScanner.consume();
        if (result == null) {
            return;
        }
        worldBackups = result.worldBackups;
        allBackupFiles.clear();
        allBackupFiles.addAll(result.allFiles);
    }
}
