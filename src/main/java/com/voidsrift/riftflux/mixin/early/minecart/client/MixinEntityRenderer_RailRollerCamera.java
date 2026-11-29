package com.voidsrift.riftflux.mixin.early.minecart.client;

import com.voidsrift.riftflux.minecart.entity.EntityRailRoller;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * In first person, a Rail Roller rider's view leans and pitches with the cart. Applied in view space before the
 * camera's own rotation, so only the view tilts; the player's look direction is untouched.
 */
@Mixin(EntityRenderer.class)
public abstract class MixinEntityRenderer_RailRollerCamera {
    @Shadow
    @Final
    private Minecraft mc;

    @Inject(method = "orientCamera(F)V", at = @At("HEAD"))
    private void riftflux$tiltWithRailRoller(float partialTicks, CallbackInfo ci) {
        Entity viewer = mc.renderViewEntity;
        // The rider sits in the roller's cart, which rides the wheel.
        Entity cart = viewer == null ? null : viewer.ridingEntity;
        if (cart == null || !(cart.ridingEntity instanceof EntityRailRoller) || mc.gameSettings.thirdPersonView != 0) {
            return;
        }
        EntityRailRoller roller = (EntityRailRoller) cart.ridingEntity;
        GL11.glRotatef((float) Math.toDegrees(roller.lean(partialTicks)), 0.0F, 0.0F, 1.0F);
        GL11.glRotatef((float) -Math.toDegrees(roller.cartTilt(partialTicks)), 1.0F, 0.0F, 0.0F);
    }
}
