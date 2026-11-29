package com.voidsrift.riftflux.mixin.early.vortex;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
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
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin({RenderItem.class})
public abstract class MixinRenderItem {
   private static boolean hasCustomGlintGuiStack;
   private static int customGlintGuiStack;
   private static float[] customColorsGuiStack = new float[3];
   private static boolean doNullGuiStack;
   private static boolean hasCustomGlintDroppedStack;
   private static int customGlintDroppedStack;
   private static float[] customColorsDroppedStack = new float[3];
   private static boolean doNullDroppedStack;
   private static ItemStack starSparkleGuiStack;
   private static ItemStack starSparkleDroppedStack;
   private static boolean starSparkleDroppedOverlayPending;

   @Inject(
      method = {"renderItemIntoGUI(Lnet/minecraft/client/gui/FontRenderer;Lnet/minecraft/client/renderer/texture/TextureManager;Lnet/minecraft/item/ItemStack;IIZ)V"},
      at = {@At("HEAD")},
      remap = false
   )
   public void onRenderItemIntoGUI(FontRenderer fontRenderer, TextureManager textureManager, ItemStack itemStack, int p_77015_4_, int p_77015_5_, boolean renderEffect, CallbackInfo ci) {
      starSparkleGuiStack = itemStack;
      hasCustomGlintGuiStack = false;
      doNullGuiStack = false;
      if (itemStack != null && renderEffect && itemStack.hasTagCompound()) {
         hasCustomGlintGuiStack = itemStack.getTagCompound().hasKey("customGlint");
         if (hasCustomGlintGuiStack) {
            customGlintGuiStack = itemStack.getTagCompound().getInteger("customGlint");
            if (ModConfig.translucentItemRuneGlint) {
               doNullGuiStack = customGlintGuiStack == 16;
               return;
            }
            doNullGuiStack = !EnchantHelper.fillGlintColor(customGlintGuiStack, customColorsGuiStack);
         }
      }

   }

   @Inject(
      method = {"renderEffect"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   public void onRenderEffect(TextureManager manager, int x, int y, CallbackInfo ci) {
      if (doNullGuiStack) {
         ci.cancel();
      }

   }

   @ModifyArg(method = "renderEffect", at = @At(value = "INVOKE",
      target = "Lnet/minecraft/client/renderer/texture/TextureManager;bindTexture(Lnet/minecraft/util/ResourceLocation;)V", remap = true), index = 0, remap = false)
   private ResourceLocation riftflux$neutralInventoryRuneTexture(ResourceLocation texture) {
      if (!ModConfig.translucentItemRuneGlint || !hasCustomGlintGuiStack || doNullGuiStack) return texture;
      return TranslucentItemGlint.textureFor(texture);
   }

   @ModifyArg(method = "renderDroppedItem(Lnet/minecraft/entity/item/EntityItem;Lnet/minecraft/util/IIcon;IFFFFI)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/RenderItem;bindTexture(Lnet/minecraft/util/ResourceLocation;)V"), index = 0)
   private ResourceLocation riftflux$neutralDroppedRuneTexture(ResourceLocation texture) {
      if (!ModConfig.translucentItemRuneGlint || !hasCustomGlintDroppedStack || doNullDroppedStack) return texture;
      return TranslucentItemGlint.textureFor(texture);
   }

   // One @ModifyArg per channel: @ModifyArgs boxes every argument into an Args object on every GUI item draw.
   // GUI glint uses DST_ALPHA rather than SRC_COLOR, so its colour is the squared (linear) component.
   @ModifyArg(method = "renderEffect", index = 0, remap = false, at = @At(value = "INVOKE",
      target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V", ordinal = 0))
   private float riftflux$inventoryRuneRed(float value) {
      return riftflux$inventoryRuneChannel(0, value);
   }

   @ModifyArg(method = "renderEffect", index = 1, remap = false, at = @At(value = "INVOKE",
      target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V", ordinal = 0))
   private float riftflux$inventoryRuneGreen(float value) {
      return riftflux$inventoryRuneChannel(1, value);
   }

   @ModifyArg(method = "renderEffect", index = 2, remap = false, at = @At(value = "INVOKE",
      target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V", ordinal = 0))
   private float riftflux$inventoryRuneBlue(float value) {
      return riftflux$inventoryRuneChannel(2, value);
   }

   private static float riftflux$inventoryRuneChannel(int channel, float value) {
      if (!ModConfig.translucentItemRuneGlint || !hasCustomGlintGuiStack || doNullGuiStack) return value;
      float color = TranslucentItemGlint.colorComponent(customGlintGuiStack, channel);
      return color * color;
   }

   @WrapOperation(
      method = {"renderGlint"},
      at = @At(
   value = "INVOKE",
   target = "net/minecraft/client/renderer/Tessellator.draw()I"
)
   )
   public int onDraw(Tessellator tessellator, Operation<Integer> original) {
      if (ModConfig.translucentItemRuneGlint) return original.call(tessellator);
      if (hasCustomGlintGuiStack) {
         GL11.glPushAttrib(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_ENABLE_BIT | GL11.GL_DEPTH_BUFFER_BIT);
         try {
            if (ModConfig.translucentItemRuneGlint) {
               TranslucentItemGlint.begin(customGlintGuiStack);
            } else {
               beginCustomGlintPass();
               GL11.glColor4f(customColorsGuiStack[0], customColorsGuiStack[1], customColorsGuiStack[2], 1.0F);
            }
            return original.call(tessellator);
         } finally {
            if (ModConfig.translucentItemRuneGlint) TranslucentItemGlint.end();
            else endCustomGlintPass();
            GL11.glPopAttrib();
         }
      } else {
         return original.call(tessellator);
      }
   }

   @Inject(
      method = {"renderItemIntoGUI(Lnet/minecraft/client/gui/FontRenderer;Lnet/minecraft/client/renderer/texture/TextureManager;Lnet/minecraft/item/ItemStack;IIZ)V"},
      at = {@At("RETURN")},
      remap = false
   )
   public void onRenderStarSparkleOverlay(FontRenderer fontRenderer, TextureManager textureManager, ItemStack itemStack, int x, int y, boolean renderEffect, CallbackInfo ci) {
      StarSparkleOverlayRenderer.renderInventoryOverlay((RenderItem) (Object) this, textureManager, starSparkleGuiStack, x, y);
      starSparkleGuiStack = null;
   }

   @Inject(
      method = {"renderDroppedItem(Lnet/minecraft/entity/item/EntityItem;Lnet/minecraft/util/IIcon;IFFFFI)V"},
      at = {@At(
   value = "INVOKE",
   target = "org/lwjgl/opengl/GL11.glTranslatef(FFF)V",
   ordinal = 0
)},
      locals = LocalCapture.CAPTURE_FAILSOFT,
      remap = false
   )
   public void onRenderDroppedItem(EntityItem p_77020_1_, IIcon p_77020_2_, int p_77020_3_, float p_77020_4_, float p_77020_5_, float p_77020_6_, float p_77020_7_, int pass, CallbackInfo ci, Tessellator tessellator, float f14, float f15, float f4, float f5, float f6, float f7, float f8, float f10, float f9, ItemStack itemStack) {
      starSparkleDroppedStack = itemStack;
      starSparkleDroppedOverlayPending = StarSparkleOverlayRenderer.hasOverlay(itemStack);
      hasCustomGlintDroppedStack = false;
      doNullDroppedStack = false;
      if (itemStack != null && itemStack.hasTagCompound() && itemStack.getTagCompound().hasKey("customGlint")) {
         hasCustomGlintDroppedStack = itemStack.getTagCompound().hasKey("customGlint");
         if (hasCustomGlintDroppedStack) {
            customGlintDroppedStack = itemStack.getTagCompound().getInteger("customGlint");
            if (ModConfig.translucentItemRuneGlint) {
               doNullDroppedStack = customGlintDroppedStack == 16;
               return;
            }
            doNullDroppedStack = !EnchantHelper.fillGlintColor(customGlintDroppedStack, customColorsDroppedStack);
         }
      }

   }

   // One @ModifyArg per channel: @ModifyArgs boxes every argument into an Args object on every dropped-item draw.
   @ModifyArg(method = "renderDroppedItem(Lnet/minecraft/entity/item/EntityItem;Lnet/minecraft/util/IIcon;IFFFFI)V",
      at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V", ordinal = 1), index = 0, remap = false)
   private float riftflux$droppedRuneRed(float value) {
      return riftflux$droppedRuneChannel(0, value);
   }

   @ModifyArg(method = "renderDroppedItem(Lnet/minecraft/entity/item/EntityItem;Lnet/minecraft/util/IIcon;IFFFFI)V",
      at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V", ordinal = 1), index = 1, remap = false)
   private float riftflux$droppedRuneGreen(float value) {
      return riftflux$droppedRuneChannel(1, value);
   }

   @ModifyArg(method = "renderDroppedItem(Lnet/minecraft/entity/item/EntityItem;Lnet/minecraft/util/IIcon;IFFFFI)V",
      at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V", ordinal = 1), index = 2, remap = false)
   private float riftflux$droppedRuneBlue(float value) {
      return riftflux$droppedRuneChannel(2, value);
   }

   private static float riftflux$droppedRuneChannel(int channel, float value) {
      if (!ModConfig.translucentItemRuneGlint || !hasCustomGlintDroppedStack || doNullDroppedStack) return value;
      return TranslucentItemGlint.colorComponent(customGlintDroppedStack, channel);
   }

   @WrapOperation(
      method = {"renderDroppedItem(Lnet/minecraft/entity/item/EntityItem;Lnet/minecraft/util/IIcon;IFFFFI)V"},
      at = @At(
   value = "INVOKE",
   target = "net/minecraft/client/renderer/ItemRenderer.renderItemIn2D(Lnet/minecraft/client/renderer/Tessellator;FFFFIIF)V",
   ordinal = 1
),
      require = 1,
      expect = 1
   )
   public void onRenderItemIn2D(Tessellator p_78439_0_, float p_78439_1_, float p_78439_2_, float p_78439_3_, float p_78439_4_, int p_78439_5_, int p_78439_6_, float p_78439_7_, Operation<Void> original) {
      if (ModConfig.translucentItemRuneGlint) {
         if (!doNullDroppedStack) original.call(p_78439_0_, p_78439_1_, p_78439_2_, p_78439_3_, p_78439_4_, p_78439_5_, p_78439_6_, p_78439_7_);
         return;
      }
      if (doNullDroppedStack) {
            // The base dropped item was drawn before vanilla entered its glint pass.
            // Do not draw that pass for the null-glint sentinel.
      } else if (hasCustomGlintDroppedStack) {
            GL11.glPushAttrib(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_ENABLE_BIT | GL11.GL_DEPTH_BUFFER_BIT);
            try {
               if (ModConfig.translucentItemRuneGlint) {
                  TranslucentItemGlint.begin(customGlintDroppedStack);
               } else {
                  beginCustomGlintPass();
                  GL11.glColor4f(customColorsDroppedStack[0], customColorsDroppedStack[1], customColorsDroppedStack[2], 1.0F);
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

   // The three static draw sites are base item (0), first glint (1), second
   // glint (2). Select both glint sites explicitly: the old hasEffect slice
   // also intercepted the base draw in the transformed client.
   @WrapOperation(
      method = "renderDroppedItem(Lnet/minecraft/entity/item/EntityItem;Lnet/minecraft/util/IIcon;IFFFFI)V",
      at = @At(value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/ItemRenderer;renderItemIn2D(Lnet/minecraft/client/renderer/Tessellator;FFFFIIF)V",
         ordinal = 2),
      require = 1,
      expect = 1
   )
   private void riftflux$secondDroppedGlint(Tessellator tessellator, float maxU, float minV,
         float minU, float maxV, int width, int height, float thickness, Operation<Void> original) {
      onRenderItemIn2D(tessellator, maxU, minV, minU, maxV, width, height, thickness, original);
   }

   @Inject(
      method = {"renderDroppedItem(Lnet/minecraft/entity/item/EntityItem;Lnet/minecraft/util/IIcon;IFFFFI)V"},
      at = @At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glMatrixMode(I)V",
         ordinal = 1,
         shift = At.Shift.AFTER
      ),
      remap = false
   )
   public void onRenderDroppedStarSparkleOverlay(EntityItem entity, IIcon icon, int copies, float partialTicks, float red, float green, float blue, int pass, CallbackInfo ci) {
      if (!starSparkleDroppedOverlayPending) {
         return;
      }
      starSparkleDroppedOverlayPending = false;
      StarSparkleOverlayRenderer.renderHeldOverlay(Tessellator.instance, starSparkleDroppedStack);
   }

   private static void beginCustomGlintPass() {
      GL11.glColorMask(true, true, true, false);

   }

   private static void endCustomGlintPass() {

      GL11.glColorMask(true, true, true, true);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }
}
