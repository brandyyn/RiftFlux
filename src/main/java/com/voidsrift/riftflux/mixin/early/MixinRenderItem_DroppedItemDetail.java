package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Vanilla renders a dropped stack as up to five stacked copies. Beyond droppedItemDetailDistance a single copy
 * is drawn, through Forge's own copy-count hooks. Rendering runs on the client thread only.
 */
@Mixin(RenderItem.class)
public abstract class MixinRenderItem_DroppedItemDetail {
    @Unique
    private boolean riftflux$farItem;

    @Inject(method = "doRender(Lnet/minecraft/entity/item/EntityItem;DDDFF)V", at = @At("HEAD"))
    private void riftflux$measureDistance(EntityItem item, double x, double y, double z, float yaw, float partialTicks,
            CallbackInfo ci) {
        double limit = ModConfig.droppedItemDetailDistance;
        this.riftflux$farItem = x * x + y * y + z * z > limit * limit;
    }

    @Inject(method = "getMiniBlockCount", at = @At("RETURN"), cancellable = true, remap = false)
    private void riftflux$singleBlockCopy(ItemStack stack, byte original, CallbackInfoReturnable<Byte> cir) {
        if (this.riftflux$farItem) {
            cir.setReturnValue((byte) 1);
        }
    }

    @Inject(method = "getMiniItemCount", at = @At("RETURN"), cancellable = true, remap = false)
    private void riftflux$singleItemCopy(ItemStack stack, byte original, CallbackInfoReturnable<Byte> cir) {
        if (this.riftflux$farItem) {
            cir.setReturnValue((byte) 1);
        }
    }
}
