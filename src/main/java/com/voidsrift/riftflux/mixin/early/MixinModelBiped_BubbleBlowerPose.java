package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.bubblewand.BubbleWandContent;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelBiped.class)
public abstract class MixinModelBiped_BubbleBlowerPose {

    @Shadow
    public ModelRenderer bipedHead;

    @Shadow
    public ModelRenderer bipedRightArm;

    @Inject(method = "setRotationAngles", at = @At("RETURN"))
    private void riftflux$poseBubbleBlowerAtMouth(
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch,
            float scaleFactor,
            Entity entity,
            CallbackInfo ci
    ) {
        if (!(entity instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer)entity;
        ItemStack using = player.getItemInUse();
        if (!player.isUsingItem()
                || player.getItemInUseCount() <= 0
                || using == null
                || using.getItem() != BubbleWandContent.bubbleBlower) {
            return;
        }

        float crouchOffset = player.isSneaking() ? 0.3F : 0.0F;
        float headX = wrapRadians(this.bipedHead.rotateAngleX);
        float headY = wrapRadians(this.bipedHead.rotateAngleY);
        float pitch = MathHelper.clamp_float(headX, -1.6F, 0.8F) + 0.55F - crouchOffset;
        this.bipedRightArm.rotateAngleX = pitch - (float)Math.PI / 2.0F - 0.3F * headY;
        float yaw = 0.7F;
        this.bipedRightArm.rotateAngleY = MathHelper.clamp_float(
                -yaw * MathHelper.cos(pitch + crouchOffset) + headY,
                -1.1F,
                1.1F
        );
        this.bipedRightArm.rotateAngleZ = -yaw * MathHelper.sin(pitch + crouchOffset);
        this.bipedRightArm.rotateAngleZ -= MathHelper.cos(ageInTicks * 0.09F) * 0.05F + 0.05F;
        this.bipedRightArm.rotateAngleX += MathHelper.sin(ageInTicks * 0.067F) * 0.05F;
    }

    private static float wrapRadians(float angle) {
        float fullTurn = (float)Math.PI * 2.0F;
        angle %= fullTurn;
        if (angle >= Math.PI) {
            angle -= fullTurn;
        } else if (angle < -Math.PI) {
            angle += fullTurn;
        }
        return angle;
    }
}
