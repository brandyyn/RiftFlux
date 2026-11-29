package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.client.WorldSelectionCache;
import net.minecraft.world.chunk.storage.AnvilSaveConverter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.io.File;

@Mixin(AnvilSaveConverter.class)
public abstract class MixinAnvilSaveConverter_CancelWorldSelection {
    @Redirect(method = "getSaveList", at = @At(value = "INVOKE", target = "Ljava/io/File;isDirectory()Z"))
    private boolean riftflux$checkWorldSelectionCancellation(File file) {
        WorldSelectionCache.checkCancelled();
        return file.isDirectory();
    }
}
