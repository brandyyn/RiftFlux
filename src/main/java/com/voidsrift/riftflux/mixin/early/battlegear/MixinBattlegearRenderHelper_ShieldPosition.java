package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.ModConfig;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.voidsrift.riftflux.asgardshield.ItemAsgardShield;
import com.voidsrift.riftflux.client.battlegear.AsgardBattlegearShieldRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.IItemRenderer;
import mods.battlegear2.api.core.IInventoryPlayerBattle;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;

@Mixin(targets = "mods.battlegear2.client.utils.BattlegearRenderHelper", remap = false)
public abstract class MixinBattlegearRenderHelper_ShieldPosition {
    // This push belongs only to the shield branch, before its rotations.
    @Inject(method = "renderItemInFirstPerson(FLnet/minecraft/client/Minecraft;Lnet/minecraft/client/renderer/ItemRenderer;)V",
            at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glPushMatrix()V",
                    ordinal = 1, shift = At.Shift.AFTER), require = 1)
    private static void riftflux$lowerShield(float frame, Minecraft mc, ItemRenderer renderer, CallbackInfo ci) {
        ItemStack shield = ((IInventoryPlayerBattle) mc.thePlayer.inventory).battlegear2$getCurrentOffhandWeapon();
        float lowering = shield != null && shield.getItem() instanceof ItemAsgardShield
                ? ModConfig.battlegearAsgardShieldFirstPersonLowering : ModConfig.battlegearShieldFirstPersonLowering;
        GL11.glTranslatef(0.0F, -lowering, 0.0F);
    }

    /** Native Battlegear shields use a custom renderer; Asgard shields have a separate colored overlay pass. */
    @WrapOperation(method = "renderItemInFirstPerson(FLnet/minecraft/client/Minecraft;Lnet/minecraft/client/renderer/ItemRenderer;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemRenderer;renderItem(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;I)V",
                    ordinal = 0, remap = true), require = 1)
    private static void riftflux$renderAsgardOverlay(ItemRenderer renderer, EntityLivingBase entity,
            ItemStack stack, int pass, Operation<Void> original) {
        if (!(stack.getItem() instanceof ItemAsgardShield)) {
            original.call(renderer, entity, stack, pass);
            return;
        }
        // Match ItemRenderer's custom shield dispatch, including Forge's
        // equipped-item grip transform. The renderer only supplies the sprite.
        ForgeHooksClient.renderEquippedItem(IItemRenderer.ItemRenderType.EQUIPPED,
                AsgardBattlegearShieldRenderer.INSTANCE, null, entity, stack);
    }

    @Inject(method = "renderItemAllPasses(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;)V",
            at = @At("HEAD"), cancellable = true, require = 1)
    private static void riftflux$uprightThirdPersonShield(EntityLivingBase entity, ItemStack stack, CallbackInfo ci) {
        if (stack.getItem() instanceof ItemAsgardShield) {
            ForgeHooksClient.renderEquippedItem(IItemRenderer.ItemRenderType.EQUIPPED,
                    AsgardBattlegearShieldRenderer.INSTANCE, null, entity, stack);
            ci.cancel();
        }
    }

}
