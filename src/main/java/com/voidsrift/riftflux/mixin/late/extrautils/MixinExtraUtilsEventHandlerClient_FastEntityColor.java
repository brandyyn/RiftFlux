package com.voidsrift.riftflux.mixin.late.extrautils;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderLivingEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips Extra Utilities' EventHandlerClient.entityColorRender(RenderLivingEvent.Pre) easter-egg
 * name check (Entity.getCommandSenderName -> StatCollector.translateToLocal + formatting strip)
 * for non-player entities without a custom name tag.
 */
@Pseudo
@Mixin(targets = "com.rwtema.extrautils.EventHandlerClient", remap = false)
public abstract class MixinExtraUtilsEventHandlerClient_FastEntityColor {

    @Inject(
            method = "entityColorRender(Lnet/minecraftforge/client/event/RenderLivingEvent$Pre;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private void riftflux$skipUnnamedEntityColorCheck(RenderLivingEvent.Pre event, CallbackInfo ci) {
        EntityLivingBase entity = event == null ? null : event.entity;
        if (entity == null || entity instanceof EntityPlayer) {
            return;
        }
        if (!(entity instanceof EntityLiving) || !((EntityLiving) entity).hasCustomNameTag()) {
            ci.cancel();
        }
    }
}
