package com.voidsrift.riftflux.mixin.early.angelica;

import com.voidsrift.riftflux.mixin.early.FallbackResourceManagerAccessor;
import com.voidsrift.riftflux.mixin.early.SimpleReloadableResourceManagerAccessor;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.FallbackResourceManager;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.SimpleReloadableResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Replaces MCPatcher TexturePackAPI's per-frame full-map scan over all mod resource domains
 * with an O(1) domain lookup and allocation-free default-pack check.
 */
@Mixin(targets = "com.prupe.mcpatcher.mal.resource.TexturePackAPI", remap = false)
public abstract class MixinTexturePackAPI_FastResourcePacks {
    @Inject(method = "getResourcePacks(Ljava/lang/String;)Ljava/util/List;", at = @At("HEAD"), cancellable = true, require = 1)
    private static void riftflux$fastGetResourcePacks(String namespace, CallbackInfoReturnable<List<IResourcePack>> cir) {
        if (namespace == null) {
            return;
        }
        IResourceManager manager = Minecraft.getMinecraft().getResourceManager();
        if (!(manager instanceof SimpleReloadableResourceManager)) {
            return;
        }
        Map<?, ?> domains = ((SimpleReloadableResourceManagerAccessor) manager).riftflux$getDomainResourceManagers();
        if (domains == null) {
            cir.setReturnValue(new ArrayList<IResourcePack>(0));
            return;
        }
        Object domainManager = domains.get(namespace);
        if (!(domainManager instanceof FallbackResourceManager)) {
            cir.setReturnValue(new ArrayList<IResourcePack>(0));
            return;
        }
        List<IResourcePack> packs = ((FallbackResourceManagerAccessor) domainManager).riftflux$getResourcePacks();
        if (packs == null || packs.isEmpty()) {
            cir.setReturnValue(new ArrayList<IResourcePack>(0));
            return;
        }
        ArrayList<IResourcePack> result = new ArrayList<IResourcePack>(packs.size());
        result.addAll(packs);
        cir.setReturnValue(result);
    }

    @Inject(method = "isDefaultTexturePack()Z", at = @At("HEAD"), cancellable = true, require = 1)
    private static void riftflux$fastIsDefaultTexturePack(CallbackInfoReturnable<Boolean> cir) {
        IResourceManager manager = Minecraft.getMinecraft().getResourceManager();
        if (!(manager instanceof SimpleReloadableResourceManager)) {
            return;
        }
        Map<?, ?> domains = ((SimpleReloadableResourceManagerAccessor) manager).riftflux$getDomainResourceManagers();
        if (domains == null) {
            cir.setReturnValue(Boolean.TRUE);
            return;
        }
        Object domainManager = domains.get("minecraft");
        if (!(domainManager instanceof FallbackResourceManager)) {
            cir.setReturnValue(Boolean.TRUE);
            return;
        }
        List<IResourcePack> packs = ((FallbackResourceManagerAccessor) domainManager).riftflux$getResourcePacks();
        cir.setReturnValue(packs == null || packs.size() <= 1 ? Boolean.TRUE : Boolean.FALSE);
    }
}
