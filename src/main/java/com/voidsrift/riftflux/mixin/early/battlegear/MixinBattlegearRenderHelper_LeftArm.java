package com.voidsrift.riftflux.mixin.early.battlegear;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.voidsrift.riftflux.client.skinport.SkinPortBackfaceRenderState;
import com.voidsrift.riftflux.client.skinport.SkinPortFirstPersonLeftArm;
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
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keep Battlegear's native item and shield paths. Correct only its empty
 * first-person offhand arm: draw the actual left arm without the
 * legacy right-arm mirror transform.
 */
@Mixin(targets = "mods.battlegear2.client.utils.BattlegearRenderHelper", remap = false)
public abstract class MixinBattlegearRenderHelper_LeftArm {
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
     * Battlegear can cache null or its dummy sentinel during offhand equip
     * transitions. Resolve that state from the selected slot so an occupied
     * shield/item is never mistaken for an empty fist.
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
        if (stack != null && stack != dummyStack && stack.stackSize > 0) {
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

    /** Remove only Battlegear's X reflection from its empty-arm branch. */
    @Redirect(
            method = FIRST_PERSON_METHOD,
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glScalef(FFF)V",
                    ordinal = 2,
                    remap = false
            ),
            remap = false,
            require = 1
    )
    private static void riftflux$removeEmptyArmMirror(float x, float y, float z) {
        // This is the -1, 1, 1 scale in Battlegear's empty-fist branch.
    }

    /** Reflect only the X offsets in Battlegear's empty-arm transform. */
    @ModifyArgs(
            method = FIRST_PERSON_METHOD,
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glTranslatef(FFF)V",
                    remap = false
            ),
            slice = @Slice(from = @At(
                    value = "INVOKE",
                    target = "Lmods/battlegear2/api/core/IBattlePlayer;"
                            + "battlegear2$getOffSwingProgress(F)F",
                    ordinal = 2,
                    remap = false
            )),
            remap = false,
            require = 4
    )
    private static void riftflux$positionActualLeftArm(Args args) {
        args.set(0, -args.<Float>get(0));
    }

    /** Conjugate Battlegear's fist rotations across X when using the real left arm. */
    @ModifyArgs(
            method = FIRST_PERSON_METHOD,
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glRotatef(FFFF)V",
                    remap = false
            ),
            slice = @Slice(from = @At(
                    value = "INVOKE",
                    target = "Lmods/battlegear2/api/core/IBattlePlayer;"
                            + "battlegear2$getOffSwingProgress(F)F",
                    ordinal = 2,
                    remap = false
            )),
            remap = false,
            require = 6
    )
    private static void riftflux$orientActualLeftArm(Args args) {
        float axisY = args.get(2);
        float axisZ = args.get(3);
        if (axisY != 0.0F || axisZ != 0.0F) {
            args.set(0, -args.<Float>get(0));
        }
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
        float leftRotateAngleX = leftArm.rotateAngleX;
        float leftRotateAngleY = leftArm.rotateAngleY;
        float leftRotateAngleZ = leftArm.rotateAngleZ;
        float rightRotateAngleX = rightArm.rotateAngleX;
        float rightRotateAngleY = rightArm.rotateAngleY;
        float rightRotateAngleZ = rightArm.rotateAngleZ;
        float previousOnGround = model.onGround;
        int previousFrontFace = GL11.glGetInteger(GL11.GL_FRONT_FACE);
        boolean skinPortRenderer = renderer instanceof SkinPortRenderFlagsAccess
                && model instanceof SkinPortLeftArmwearAccess;
        leftArm.showModel = true;
        leftArm.isHidden = false;
        SkinPortBackfaceRenderState.begin();
        ModelRenderer previousLeftArmTarget = SkinPortBackfaceRenderState.beginFirstPersonLeftArm(leftArm);
        try {
            // SkinPort's first-person wrapper applies the left-sleeve flag and
            // draws the corrected left mesh. Vanilla needs the same mesh and
            // pose without aliasing both ModelBiped arm fields to one object.
            if (skinPortRenderer) {
                renderer.renderFirstPersonArm(player);
            } else {
                model.onGround = 0.0F;
                model.setRotationAngles(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F, player);
                GL11.glColor3f(1.0F, 1.0F, 1.0F);
                // The empty-fist transform retains Battlegear's Z reflection.
                // Removing its X reflection leaves a negative determinant, so
                // reverse winding for this draw instead of disabling culling.
                GL11.glFrontFace(previousFrontFace == GL11.GL_CCW ? GL11.GL_CW : GL11.GL_CCW);
                SkinPortFirstPersonLeftArm.get(model, leftArm).render(0.0625F);
            }
        } finally {
            try {
                SkinPortBackfaceRenderState.endFirstPersonLeftArm(previousLeftArmTarget);
                SkinPortBackfaceRenderState.end();
            } finally {
                GL11.glFrontFace(previousFrontFace);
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
