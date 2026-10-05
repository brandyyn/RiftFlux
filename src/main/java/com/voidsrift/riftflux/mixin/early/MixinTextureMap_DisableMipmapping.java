package com.voidsrift.riftflux.mixin.early;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.data.IMetadataSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TextureMap.class, priority = 2000)
public abstract class MixinTextureMap_DisableMipmapping {
    @Shadow private int mipmapLevels;

    @Inject(method = {"loadTexture", "loadTextureAtlas"}, at = @At("HEAD"))
    private void riftflux$baseLevelOnly(IResourceManager resources, CallbackInfo ci) {
        mipmapLevels = 0;
    }

    @ModifyVariable(method = "setMipmapLevels", at = @At("HEAD"), argsOnly = true)
    private int riftflux$disableRequestedLevels(int levels) {
        return 0;
    }

    // This values() call belongs solely to the mipmap-generation loop. The
    // earlier entrySet() texture-loading loop remains untouched.
    @Redirect(method = "loadTextureAtlas", at = @At(value = "INVOKE",
            target = "Ljava/util/Map;values()Ljava/util/Collection;", remap = false))
    private Collection<?> riftflux$skipMipmapIteration(Map<?, ?> sprites) {
        return Collections.emptyList();
    }

    @ModifyArg(method = "loadTextureAtlas", at = @At(value = "INVOKE",
            target = "Lcpw/mods/fml/common/ProgressManager;push(Ljava/lang/String;I)Lcpw/mods/fml/common/ProgressManager$ProgressBar;",
            ordinal = 1, remap = false), index = 1)
    private int riftflux$noMipmapProgressTasks(int tasks) {
        // Forge requires all declared tasks to finish before pop(). This
        // phase has no tasks because its sprite iteration is bypassed.
        return 0;
    }

    @Redirect(method = "loadTextureAtlas", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;generateMipmaps(I)V"))
    private void riftflux$skipMissingSpriteMipmaps(TextureAtlasSprite sprite, int levels) {
        // Includes the missing sprite; level zero is already loaded.
    }

    @Redirect(method = "loadTextureAtlas", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/resources/IResource;getMetadata(Ljava/lang/String;)Lnet/minecraft/client/resources/data/IMetadataSection;"))
    private IMetadataSection riftflux$skipExtraLevelMetadata(IResource resource, String section) {
        return "texture".equals(section) ? null : resource.getMetadata(section);
    }
}
