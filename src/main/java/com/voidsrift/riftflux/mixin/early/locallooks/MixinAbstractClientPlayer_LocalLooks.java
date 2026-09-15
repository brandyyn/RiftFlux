package com.voidsrift.riftflux.mixin.early.locallooks;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.legendgear.locallooks.LocalLooksPlayerData;
import com.voidsrift.riftflux.legendgear.locallooks.client.LocalLooksSkinClient;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public abstract class MixinAbstractClientPlayer_LocalLooks {
    @Inject(method = "getLocationSkin()Lnet/minecraft/util/ResourceLocation;", at = @At("HEAD"), cancellable = true)
    private void riftflux$useLocalLooksSkin(CallbackInfoReturnable<ResourceLocation> callback) {
        if (!ModConfig.enableLocalLooksModule) {
            return;
        }
        AbstractClientPlayer player = (AbstractClientPlayer) (Object) this;
        LocalLooksPlayerData data = LocalLooksPlayerData.get(player);
        if (data != null && data.hasCustomSkin()) {
            ResourceLocation skin = LocalLooksSkinClient.getSkinForPlayer(player);
            if (skin != null) {
                callback.setReturnValue(skin);
            }
        }
    }
}
