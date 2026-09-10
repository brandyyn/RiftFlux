package com.voidsrift.riftflux.mixin.early;

import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import terraWorld.terraArts.Utils.TAUtils;

/**
 * Lets water-only TerraArts accessories use the normal lightmap without
 * inserting a vanilla Night Vision potion into the player's effect list.
 */
@Mixin(EntityRenderer.class)
public abstract class MixinEntityRenderer_TerraArtsNightVision {
    @Redirect(
            method = "updateLightmap(F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;isPotionActive(Lnet/minecraft/potion/Potion;)Z"
            )
    )
    private boolean riftflux$includeInnateNightVision(EntityClientPlayerMP player, Potion potion) {
        return player.isPotionActive(potion)
                || potion == Potion.nightVision && TAUtils.hasInnateNightVision(player);
    }

    @Redirect(
            method = "updateFogColor(F)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/EntityLivingBase;isPotionActive(Lnet/minecraft/potion/Potion;)Z"
            )
    )
    private boolean riftflux$includeInnateNightVisionInFog(EntityLivingBase entity, Potion potion) {
        return entity.isPotionActive(potion)
                || potion == Potion.nightVision
                && entity instanceof EntityPlayer
                && TAUtils.hasInnateNightVision((EntityPlayer) entity);
    }

    @Redirect(
            method = {"updateLightmap(F)V", "updateFogColor(F)V"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/EntityRenderer;getNightVisionBrightness(Lnet/minecraft/entity/player/EntityPlayer;F)F"
            )
    )
    private float riftflux$resolveInnateNightVisionBrightness(
            EntityRenderer renderer, EntityPlayer player, float partialTicks) {
        if (TAUtils.hasInnateNightVision(player) && !player.isPotionActive(Potion.nightVision)) {
            return 1.0F;
        }
        PotionEffect effect = player.getActivePotionEffect(Potion.nightVision);
        if (effect == null) return 1.0F;
        int duration = effect.getDuration();
        return duration > 200
                ? 1.0F
                : 0.7F + net.minecraft.util.MathHelper.sin((duration - partialTicks)
                        * (float) Math.PI * 0.2F) * 0.3F;
    }
}
