package com.voidsrift.riftflux.mixin.early.locallooks;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.legendgear.locallooks.LocalLooksPlayerData;
import net.minecraft.client.entity.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Makes SkinPort select its normal/slim renderer from the server-authoritative LocalLooks choice. */
@Mixin(targets = "lain.mods.skinport.init.forge.ClientProxy", remap = false)
@Pseudo
public abstract class MixinSkinPortClientProxy_LocalLooks {
    @Inject(method = "getSkinType(Lnet/minecraft/client/entity/AbstractClientPlayer;)Ljava/lang/String;",
            at = @At("HEAD"), cancellable = true)
    private static void riftflux$useLocalLooksSkinType(
            AbstractClientPlayer player,
            CallbackInfoReturnable<String> callback
    ) {
        if (!ModConfig.enableLocalLooksModule || player == null) {
            return;
        }
        LocalLooksPlayerData data = LocalLooksPlayerData.get(player);
        if (data != null && data.hasCustomSkin()) {
            callback.setReturnValue(data.hasSlimArms() ? "slim" : "default");
        }
    }
}
