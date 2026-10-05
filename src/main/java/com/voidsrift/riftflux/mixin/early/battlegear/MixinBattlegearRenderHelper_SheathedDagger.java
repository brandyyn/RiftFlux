package com.voidsrift.riftflux.mixin.early.battlegear;

import addonMasters.render.RenderDagger;
import addonMasters.RpgMastersAddon;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.client.model.ModelBiped;
import mods.battlegear2.client.BattlegearClientTickHandeler;
import mods.battlegear2.utils.BattlegearConfig;
import mods.battlegear2.utils.Sheath;
import org.lwjgl.opengl.GL11;

@Mixin(targets = "mods.battlegear2.client.utils.BattlegearRenderHelper", remap = false)
public abstract class MixinBattlegearRenderHelper_SheathedDagger {
    @Inject(method = "renderSheathedItems(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/client/model/ModelBiped;F)V",
            at = @At("HEAD"), require = 1)
    private static void riftflux$torsoDaggers(EntityPlayer player, ModelBiped model, float frame, CallbackInfo ci) {
        if (BattlegearConfig.forceSheath == Sheath.NONE) return;
        riftflux$drawTorsoDagger(player, model, BattlegearClientTickHandeler.getPreviousMainhand(player), -0.15F);
        riftflux$drawTorsoDagger(player, model, BattlegearClientTickHandeler.getPreviousOffhand(player), 0.15F);
    }

    private static void riftflux$drawTorsoDagger(EntityPlayer player, ModelBiped model, ItemStack stack, float side) {
        if (stack == null || stack.getItem() != RpgMastersAddon.daggers) return;
        IItemRenderer renderer = MinecraftForgeClient.getItemRenderer(stack, IItemRenderer.ItemRenderType.EQUIPPED);
        GL11.glPushMatrix();
        model.bipedBody.postRender(0.0625F);
        GL11.glTranslatef(side, 0.10F, player.getCurrentArmor(2) == null ? 0.18F : 0.24F);
        ((RenderDagger) renderer).renderSheathed(player);
        GL11.glPopMatrix();
    }

    @ModifyExpressionValue(method = "renderSheathedItems(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/client/model/ModelBiped;F)V",
            at = {@At(value = "INVOKE", target = "Lmods/battlegear2/client/BattlegearClientTickHandeler;getPreviousMainhand(Lnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/item/ItemStack;"),
                  @At(value = "INVOKE", target = "Lmods/battlegear2/client/BattlegearClientTickHandeler;getPreviousOffhand(Lnet/minecraft/entity/player/EntityPlayer;)Lnet/minecraft/item/ItemStack;")}, require = 2)
    private static ItemStack riftflux$omitIconSheathForDagger(ItemStack stack) {
        return stack != null && stack.getItem() == RpgMastersAddon.daggers ? null : stack;
    }
}
