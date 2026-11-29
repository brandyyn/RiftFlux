package com.voidsrift.riftflux.mixin.early.vortex;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import com.voidsrift.riftflux.vortex.lib.helper.EnchantHelper;
import com.voidsrift.riftflux.vortex.client.StarSparkleOverlayRenderer;
import com.voidsrift.riftflux.vortex.client.TranslucentItemGlint;
import com.voidsrift.riftflux.ModConfig;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import net.minecraft.util.ResourceLocation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ItemRenderer.class})
public abstract class MixinItemRenderer {
   private static boolean hasCustomGlint;
   private static int customGlint;
   private static float[] customColors = new float[3];
   private static boolean doNull;
   private static boolean starSparkleOverlayPending;

   @Inject(
      method = {"renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;ILnet/minecraftforge/client/IItemRenderer$ItemRenderType;)V"},
      at = {@At("HEAD")},
      remap = false
   )
   public void onRenderItem(EntityLivingBase p_78443_1_, ItemStack p_78443_2_, int p_78443_3_, ItemRenderType type, CallbackInfo ci) {
      starSparkleOverlayPending = StarSparkleOverlayRenderer.hasOverlay(p_78443_2_);
      hasCustomGlint = false;
      doNull = false;
      if (ModConfig.translucentItemRuneGlint) TranslucentItemGlint.setHeldRune(false, 0);
      if (p_78443_2_ != null && p_78443_2_.hasTagCompound() && p_78443_2_.getTagCompound().hasKey("customGlint")) {
         hasCustomGlint = p_78443_2_.getTagCompound().hasKey("customGlint");
         if (hasCustomGlint) {
            customGlint = p_78443_2_.getTagCompound().getInteger("customGlint");
            if (ModConfig.translucentItemRuneGlint) {
               doNull = customGlint == 16;
               TranslucentItemGlint.setHeldRune(!doNull, customGlint);
               return;
            }
            doNull = !EnchantHelper.fillGlintColor(customGlint, customColors);
         }
      }

   }

   @ModifyArg(method = "renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;ILnet/minecraftforge/client/IItemRenderer$ItemRenderType;)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/TextureManager;bindTexture(Lnet/minecraft/util/ResourceLocation;)V"), index = 0)
   private ResourceLocation riftflux$neutralRuneTexture(ResourceLocation texture) {
      if (!ModConfig.translucentItemRuneGlint || !hasCustomGlint || doNull) return texture;
      return TranslucentItemGlint.textureFor(texture);
   }

   // One @ModifyArg per channel: @ModifyArgs boxes every argument into an Args object on every held-item draw.
   @ModifyArg(method = "renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;ILnet/minecraftforge/client/IItemRenderer$ItemRenderType;)V",
      at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V", ordinal = 0), index = 0, remap = false)
   private float riftflux$heldRuneRed(float value) {
      return ModConfig.translucentItemRuneGlint && hasCustomGlint && !doNull ? TranslucentItemGlint.colorComponent(customGlint, 0) : value;
   }

   @ModifyArg(method = "renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;ILnet/minecraftforge/client/IItemRenderer$ItemRenderType;)V",
      at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V", ordinal = 0), index = 1, remap = false)
   private float riftflux$heldRuneGreen(float value) {
      return ModConfig.translucentItemRuneGlint && hasCustomGlint && !doNull ? TranslucentItemGlint.colorComponent(customGlint, 1) : value;
   }

   @ModifyArg(method = "renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;ILnet/minecraftforge/client/IItemRenderer$ItemRenderType;)V",
      at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V", ordinal = 0), index = 2, remap = false)
   private float riftflux$heldRuneBlue(float value) {
      return ModConfig.translucentItemRuneGlint && hasCustomGlint && !doNull ? TranslucentItemGlint.colorComponent(customGlint, 2) : value;
   }

   @WrapOperation(
      method = {"renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;ILnet/minecraftforge/client/IItemRenderer$ItemRenderType;)V"},
      at = @At(
   value = "INVOKE",
   target = "net/minecraft/client/renderer/ItemRenderer.renderItemIn2D(Lnet/minecraft/client/renderer/Tessellator;FFFFIIF)V",
   ordinal = 1
), require = 1, expect = 1
   )
   public void onRenderItemIn2D(Tessellator p_78439_0_, float p_78439_1_, float p_78439_2_, float p_78439_3_, float p_78439_4_, int p_78439_5_, int p_78439_6_, float p_78439_7_, Operation<Void> original) {
      // Preserve other mods' draw operations and their geometry/depth fixes.
      if (ModConfig.translucentItemRuneGlint) {
         if (!doNull) original.call(p_78439_0_, p_78439_1_, p_78439_2_, p_78439_3_, p_78439_4_, p_78439_5_, p_78439_6_, p_78439_7_);
         return;
      }
      if (doNull) {
         // customGlint=16 is a null-glint sentinel.  The base item was rendered
         // before vanilla entered this glint pass, so this call must be skipped.
      } else if (hasCustomGlint) {
            GL11.glPushAttrib(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_ENABLE_BIT | GL11.GL_DEPTH_BUFFER_BIT);
            try {
               if (ModConfig.translucentItemRuneGlint) {
                  TranslucentItemGlint.begin(customGlint);
               } else {
                  beginCustomGlintPass();
                  GL11.glColor4f(customColors[0], customColors[1], customColors[2], 1.0F);
               }
               original.call(p_78439_0_, p_78439_1_, p_78439_2_, p_78439_3_, p_78439_4_, p_78439_5_, p_78439_6_, p_78439_7_);
            } finally {
               if (ModConfig.translucentItemRuneGlint) TranslucentItemGlint.end();
               else endCustomGlintPass();
               GL11.glPopAttrib();
            }
      } else {
         original.call(p_78439_0_, p_78439_1_, p_78439_2_, p_78439_3_, p_78439_4_, p_78439_5_, p_78439_6_, p_78439_7_);
      }

   }

   @WrapOperation(method = "renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;ILnet/minecraftforge/client/IItemRenderer$ItemRenderType;)V",
      at = @At(value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/ItemRenderer;renderItemIn2D(Lnet/minecraft/client/renderer/Tessellator;FFFFIIF)V",
         ordinal = 2), require = 1, expect = 1)
   private void riftflux$secondHeldGlint(Tessellator tessellator, float maxU, float minV,
         float minU, float maxV, int width, int height, float thickness, Operation<Void> original) {
      onRenderItemIn2D(tessellator, maxU, minV, minU, maxV, width, height, thickness, original);
   }

   @Inject(
      method = {"renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;ILnet/minecraftforge/client/IItemRenderer$ItemRenderType;)V"},
      at = @At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glPopMatrix()V",
         ordinal = 3,
         shift = At.Shift.BEFORE
      ),
      remap = false
   )
   public void onRenderHeldStarSparkleOverlay(EntityLivingBase entity, ItemStack stack, int pass, ItemRenderType type, CallbackInfo ci) {
      if (!starSparkleOverlayPending) {
         return;
      }
      starSparkleOverlayPending = false;
      StarSparkleOverlayRenderer.renderHeldOverlay(Tessellator.instance, stack);
   }

   @Inject(method = "renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;ILnet/minecraftforge/client/IItemRenderer$ItemRenderType;)V",
      at = @At("RETURN"), remap = false)
   private void riftflux$clearHeldRune(EntityLivingBase entity, ItemStack stack, int pass,
         ItemRenderType type, CallbackInfo ci) {
      if (ModConfig.translucentItemRuneGlint) TranslucentItemGlint.setHeldRune(false, 0);
   }

   private static void beginCustomGlintPass() {
      GL11.glColorMask(true, true, true, false);
   }

   private static void endCustomGlintPass() {
      GL11.glColorMask(true, true, true, true);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }
}
