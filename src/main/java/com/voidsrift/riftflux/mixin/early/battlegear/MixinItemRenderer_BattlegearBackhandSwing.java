package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.client.battlegear.BattlegearBackhandRenderState;
import mods.battlegear2.api.core.IBattlePlayer;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.renderer.ItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Gives Backhand's vanilla-style item transform Battlegear's independent offhand swing. */
@Mixin(ItemRenderer.class)
public abstract class MixinItemRenderer_BattlegearBackhandSwing {
    @Redirect(
            method = "renderItemInFirstPerson(F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;getSwingProgress(F)F"
            ),
            require = 6
    )
    private float riftflux$useBattlegearOffhandSwing(EntityClientPlayerMP player, float frame) {
        if (BattlegearBackhandRenderState.isActive()) {
            return ((IBattlePlayer) player).battlegear2$getOffSwingProgress(frame);
        }
        return player.getSwingProgress(frame);
    }
}
