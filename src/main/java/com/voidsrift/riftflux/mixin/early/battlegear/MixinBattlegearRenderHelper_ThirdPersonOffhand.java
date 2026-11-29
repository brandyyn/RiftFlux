package com.voidsrift.riftflux.mixin.early.battlegear;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import mods.battlegear2.api.core.IInventoryPlayerBattle;
import mods.battlegear2.api.shield.IShield;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Mirror the ordinary held-item coordinate system, not the model or the sheathed-item renderer. */
@Mixin(targets = "mods.battlegear2.client.utils.BattlegearRenderHelper", remap = false)
public abstract class MixinBattlegearRenderHelper_ThirdPersonOffhand {
    private static final String METHOD =
            "renderItemIn3rdPerson(Lnet/minecraft/entity/player/EntityPlayer;"
                    + "Lnet/minecraft/client/model/ModelBiped;F)V";

    @Inject(method = METHOD, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/model/ModelRenderer;postRender(F)V",
            shift = At.Shift.AFTER, remap = true))
    private static void riftflux$mirrorHeldItemBasis(EntityPlayer player, ModelBiped model, float frame,
            CallbackInfo ci) {
        if (!riftflux$isOrdinaryOffhand(player)) {
            return;
        }
        // Use Backhand's existing arm-local mirror. Undo the arm pivot before
        // reflecting X, then restore its reflected pivot; this also respects
        // SkinPort's arm pivot instead of rotating individual item models.
        ModelRenderer arm = model.bipedLeftArm;
        GL11.glTranslatef(-arm.rotationPointX * 0.0625F, -arm.rotationPointY * 0.0625F,
                -arm.rotationPointZ * 0.0625F);
        GL11.glScalef(-1.0F, 1.0F, 1.0F);
        GL11.glTranslatef(-arm.rotationPointX * 0.0625F, arm.rotationPointY * 0.0625F,
                -arm.rotationPointZ * 0.0625F);
    }

    // @ModifyArg (not @ModifyArgs, which boxes every argument per call): runs for every player's offhand each frame.
    @ModifyArg(method = METHOD, index = 0, at = @At(value = "INVOKE",
            target = "Lorg/lwjgl/opengl/GL11;glTranslatef(FFF)V", ordinal = 0))
    private static float riftflux$mirrorGripX(float x, @Local(argsOnly = true) EntityPlayer player) {
        return riftflux$isOrdinaryOffhand(player) ? -x : x;
    }

    @WrapOperation(method = METHOD, at = @At(value = "INVOKE",
            target = "Lmods/battlegear2/client/utils/BattlegearRenderHelper;"
                    + "renderItemAllPasses(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;)V"),
            require = 2)
    private static void riftflux$renderMirroredWinding(EntityLivingBase entity, ItemStack stack,
            Operation<Void> original) {
        if (stack.getItem() instanceof IShield) {
            original.call(entity, stack);
            return;
        }
        // Reflection reverses triangle winding. Restore the incoming polygon
        // state after the draw so this cannot affect other items or players.
        GL11.glPushAttrib(GL11.GL_POLYGON_BIT);
        try {
            GL11.glFrontFace(GL11.GL_CW);
            original.call(entity, stack);
        } finally {
            GL11.glPopAttrib();
        }
    }

    private static boolean riftflux$isOrdinaryOffhand(EntityPlayer player) {
        ItemStack stack = ((IInventoryPlayerBattle) player.inventory).battlegear2$getCurrentOffhandWeapon();
        return stack != null && !(stack.getItem() instanceof IShield);
    }
}
