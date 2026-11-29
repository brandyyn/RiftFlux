package com.voidsrift.riftflux.mixin.early.battlegear;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.voidsrift.riftflux.client.skinport.SkinPortBackfaceRenderState;
import com.voidsrift.riftflux.client.skinport.SkinPortFirstPersonLeftArm;
import com.voidsrift.riftflux.client.skinport.BattlegearSwingFrameAccess;
import com.voidsrift.riftflux.client.skinport.SkinPortLeftArmwearAccess;
import com.voidsrift.riftflux.client.skinport.SkinPortRenderFlagsAccess;
import mods.battlegear2.api.core.IBattlePlayer;
import mods.battlegear2.api.core.IInventoryPlayerBattle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keep Battlegear's native item and shield paths. Correct only its empty
 * first-person offhand arm: draw the actual left arm as the mirror image
 * of the right hand.
 */
@Mixin(targets = "mods.battlegear2.client.utils.BattlegearRenderHelper", remap = false)
public abstract class MixinBattlegearRenderHelper_LeftArm {
    @Redirect(method = "moveOffHandArm(Lnet/minecraft/entity/Entity;Lnet/minecraft/client/model/ModelBiped;F)V",
            at = @At(value = "INVOKE", target = "Lmods/battlegear2/api/core/IBattlePlayer;"
                    + "battlegear2$getOffSwingProgress(F)F", remap = false), remap = false, require = 1)
    private static float riftflux$useRenderFrameForThirdPersonSwing(IBattlePlayer player, float scale,
            Entity entity, ModelBiped model, float frame) {
        return player.battlegear2$getOffSwingProgress(
                ((BattlegearSwingFrameAccess) model).riftflux$getBattlegearSwingFrame());
    }

    private static final String FIRST_PERSON_METHOD =
            "renderItemInFirstPerson(FLnet/minecraft/client/Minecraft;"
                    + "Lnet/minecraft/client/renderer/ItemRenderer;)V";

    @Shadow
    @Final
    private static ItemStack dummyStack;

    /** First-person fist motion belongs to the render matrix, not the third-person model pose. */
    @Inject(
            method = "moveOffHandArm(Lnet/minecraft/entity/Entity;Lnet/minecraft/client/model/ModelBiped;F)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private static void riftflux$keepFirstPersonSwingOutOfThirdPersonPose(
            Entity entity, ModelBiped model, float frame, CallbackInfo ci) {
        // ModelBiped's Battlegear hook passes the model scale as frame. Applying
        // that third-person swing here duplicates the interpolated fist motion
        // with a tick-stepped arm rotation and pivot displacement.
        if (SkinPortBackfaceRenderState.getFirstPersonLeftArm() == model.bipedLeftArm) {
            ci.cancel();
        }
    }

    /**
     * Battlegear can cache null during offhand equip transitions. Resolve that
     * state from the selected slot so an occupied shield/item is never mistaken
     * for an empty fist. Its dummy sentinel means "draw nothing": entering battle
     * mode lowers it before raising the new offhand, so treating it as a fist
     * would play the equip motion twice.
     */
    @ModifyExpressionValue(
            method = FIRST_PERSON_METHOD,
            at = @At(
                    value = "INVOKE",
                    target = "Lmods/battlegear2/api/core/IOffhandRender;"
                            + "battlegear2$getOffHandItemToRender()Lnet/minecraft/item/ItemStack;",
                    remap = false
            ),
            remap = false,
            require = 1
    )
    private static ItemStack riftflux$normalizeEmptyBattleOffhand(ItemStack stack) {
        if (stack == dummyStack || stack != null && stack.stackSize > 0) {
            return stack;
        }

        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null || !((IBattlePlayer) player).battlegear2$isBattlemode()) {
            return stack;
        }

        ItemStack activeOffhand = ((IInventoryPlayerBattle) player.inventory)
                .battlegear2$getCurrentOffhandWeapon();
        return activeOffhand == null || activeOffhand.stackSize <= 0 ? null : activeOffhand;
    }

    /** An integration may cancel Battlegear's legacy fist event; keep the event, not its suppression. */
    @ModifyExpressionValue(
            method = FIRST_PERSON_METHOD,
            at = @At(
                    value = "INVOKE",
                    target = "Lcpw/mods/fml/common/eventhandler/EventBus;"
                            + "post(Lcpw/mods/fml/common/eventhandler/Event;)Z",
                    ordinal = 4,
                    remap = false
            ),
            remap = false,
            require = 1
    )
    private static boolean riftflux$allowEmptyOffhandArm(boolean canceled) {
        return false;
    }

    /**
     * Battlegear draws the offhand fist as Sx * fist * Sz * T(5.6, 0, 0) * rightArm,
     * where fist is vanilla's right-hand transform. The mirror image of the
     * right hand is Sx * fist * T * rightArm; with the real left mesh it is
     * Sx * fist * T * Sx * mirroredPose * leftArm. Drop the Z reflection here
     * and apply the X reflection at the arm draw, after the translation.
     */
    @Redirect(
            method = FIRST_PERSON_METHOD,
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glScalef(FFF)V",
                    ordinal = 3,
                    remap = false
            ),
            remap = false,
            require = 1
    )
    private static void riftflux$removeEmptyArmDepthFlip(float x, float y, float z) {
        // This is the 1, 1, -1 scale in Battlegear's empty-fist branch.
    }

    /** Use ModelBiped's quartic swing easing for the offhand, matching the right arm. */
    @ModifyVariable(
            method = "moveOffHandArm(Lnet/minecraft/entity/Entity;Lnet/minecraft/client/model/ModelBiped;F)V",
            at = @At(value = "STORE", ordinal = 1),
            index = 5,
            remap = false,
            require = 1
    )
    private static float riftflux$matchRightArmSwingEasing(float cubicEase, @Local(index = 4) float swing) {
        float remaining = 1.0F - swing;
        remaining *= remaining;
        remaining *= remaining;
        return 1.0F - remaining;
    }

    /**
     * ModelBiped sets the right arm's roll to -0.4 * sin(pi * swing) and then
     * adds its idle sway. Battlegear assigns the same sign to the left arm and
     * discards the sway. A mirrored arm takes the opposite roll on top of the
     * sway setRotationAngles already applied.
     */
    @Redirect(
            method = "moveOffHandArm(Lnet/minecraft/entity/Entity;Lnet/minecraft/client/model/ModelBiped;F)V",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/model/ModelRenderer;field_78808_h:F",
                    opcode = Opcodes.PUTFIELD,
                    remap = false
            ),
            remap = false,
            require = 1
    )
    private static void riftflux$mirrorOffhandSwingRoll(ModelRenderer arm, float rightHandedRoll) {
        arm.rotateAngleZ -= rightHandedRoll;
    }

    /** Replace RenderPlayer's hard-coded right-arm draw with the real left arm. */
    @Redirect(
            method = FIRST_PERSON_METHOD,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/RenderPlayer;"
                            + "func_82441_a(Lnet/minecraft/entity/player/EntityPlayer;)V"
            )
    )
    private static void riftflux$renderActualLeftArm(RenderPlayer renderer, EntityPlayer player) {
        ModelBiped model = renderer.modelBipedMain;
        ModelRenderer leftArm = model.bipedLeftArm;
        ModelRenderer rightArm = model.bipedRightArm;
        boolean leftArmShown = leftArm.showModel;
        boolean leftArmHidden = leftArm.isHidden;
        float leftRotationPointX = leftArm.rotationPointX;
        float leftRotationPointY = leftArm.rotationPointY;
        float leftRotationPointZ = leftArm.rotationPointZ;
        float leftRotateAngleX = leftArm.rotateAngleX;
        float leftRotateAngleY = leftArm.rotateAngleY;
        float leftRotateAngleZ = leftArm.rotateAngleZ;
        float rightRotateAngleX = rightArm.rotateAngleX;
        float rightRotateAngleY = rightArm.rotateAngleY;
        float rightRotateAngleZ = rightArm.rotateAngleZ;
        float previousOnGround = model.onGround;
        boolean skinPortRenderer = renderer instanceof SkinPortRenderFlagsAccess
                && model instanceof SkinPortLeftArmwearAccess;
        leftArm.showModel = true;
        leftArm.isHidden = false;
        SkinPortBackfaceRenderState.begin();
        ModelRenderer previousLeftArmTarget = SkinPortBackfaceRenderState.beginFirstPersonLeftArm(leftArm);
        GL11.glPushMatrix();
        try {
            // Model-space X reflection; see riftflux$removeEmptyArmDepthFlip.
            // With Battlegear's outer reflection the determinant is positive.
            GL11.glScalef(-1.0F, 1.0F, 1.0F);
            // SkinPort's first-person wrapper applies the left-sleeve flag and
            // draws the left arm in the mirrored pose. Vanilla needs the same
            // pose without aliasing both ModelBiped arm fields to one object.
            if (skinPortRenderer) {
                renderer.renderFirstPersonArm(player);
            } else {
                model.onGround = 0.0F;
                model.setRotationAngles(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F, player);
                GL11.glColor3f(1.0F, 1.0F, 1.0F);
                SkinPortFirstPersonLeftArm.mirrorPose(rightArm, leftArm);
                leftArm.render(0.0625F);
            }
        } finally {
            try {
                GL11.glPopMatrix();
                SkinPortBackfaceRenderState.endFirstPersonLeftArm(previousLeftArmTarget);
                SkinPortBackfaceRenderState.end();
            } finally {
                leftArm.rotationPointX = leftRotationPointX;
                leftArm.rotationPointY = leftRotationPointY;
                leftArm.rotationPointZ = leftRotationPointZ;
                leftArm.rotateAngleX = leftRotateAngleX;
                leftArm.rotateAngleY = leftRotateAngleY;
                leftArm.rotateAngleZ = leftRotateAngleZ;
                rightArm.rotateAngleX = rightRotateAngleX;
                rightArm.rotateAngleY = rightRotateAngleY;
                rightArm.rotateAngleZ = rightRotateAngleZ;
                model.onGround = previousOnGround;
                leftArm.showModel = leftArmShown;
                leftArm.isHidden = leftArmHidden;
            }
        }
    }
}
