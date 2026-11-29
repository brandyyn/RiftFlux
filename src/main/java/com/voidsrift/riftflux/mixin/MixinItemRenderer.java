package com.voidsrift.riftflux.mixin;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import com.voidsrift.riftflux.vortex.lib.helper.EnchantHelper;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ItemRenderer.class})
public abstract class MixinItemRenderer {
   private static boolean hasCustomGlint;
   private static int customGlint;
   private static float[] customColors = new float[3];
   private static boolean doNull;

   @Inject(
      method = {"renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;ILnet/minecraftforge/client/IItemRenderer$ItemRenderType;)V"},
      at = {@At("HEAD")},
      remap = false
   )
   public void onRenderItem(EntityLivingBase p_78443_1_, ItemStack p_78443_2_, int p_78443_3_, ItemRenderType type, CallbackInfo ci) {
      hasCustomGlint = false;
      doNull = false;
      if (p_78443_2_ != null && p_78443_2_.isItemEnchanted()) {
         hasCustomGlint = p_78443_2_.getTagCompound().hasKey("customGlint");
         if (hasCustomGlint) {
            customGlint = p_78443_2_.getTagCompound().getInteger("customGlint");
            doNull = !EnchantHelper.fillGlintColor(customGlint, customColors);
         }
      }

   }

   @Redirect(
      slice = @Slice(
   from = @At(
   value = "INVOKE",
   target = "net/minecraft/item/ItemStack.hasEffect(I)Z"
)
),
      method = {"renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;ILnet/minecraftforge/client/IItemRenderer$ItemRenderType;)V"},
      at = @At(
   value = "INVOKE",
   target = "net/minecraft/client/renderer/ItemRenderer.renderItemIn2D(Lnet/minecraft/client/renderer/Tessellator;FFFFIIF)V"
)
   )
   public void onRenderItemIn2D(Tessellator p_78439_0_, float p_78439_1_, float p_78439_2_, float p_78439_3_, float p_78439_4_, int p_78439_5_, int p_78439_6_, float p_78439_7_) {
      if (doNull) {
            // The base item was rendered before vanilla entered this glint pass.
      } else if (hasCustomGlint) {

            GL11.glColor4f(customColors[0], customColors[1], customColors[2], 1.0F);
            ItemRenderer.renderItemIn2D(p_78439_0_, p_78439_1_, p_78439_2_, p_78439_3_, p_78439_4_, p_78439_5_, p_78439_6_, p_78439_7_);
      } else {
         ItemRenderer.renderItemIn2D(p_78439_0_, p_78439_1_, p_78439_2_, p_78439_3_, p_78439_4_, p_78439_5_, p_78439_6_, p_78439_7_);
      }

   }
}
