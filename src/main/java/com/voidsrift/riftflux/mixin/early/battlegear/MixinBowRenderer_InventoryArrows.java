package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.battlegear.BattlegearInventoryArrowEvents;
import mods.battlegear2.api.quiver.QuiverArrowRegistry;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets = {"mods.battlegear2.client.renderer.BowRenderer",
        "mods.battlegear2.client.renderer.BowRendererIron",
        "mods.battlegear2.client.renderer.BowRendererDiamond"}, remap = false)
public abstract class MixinBowRenderer_InventoryArrows {
    @ModifyVariable(method = "renderEquippedBow(Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/EntityLivingBase;Z)V",
            at = @At("STORE"), ordinal = 1, require = 1)
    private ItemStack riftflux$useFiringAmmo(ItemStack arrow, ItemStack bow, EntityLivingBase entity, boolean firstPerson) {
        if (ModConfig.battlegearInventoryArrowsEnabled && entity instanceof EntityPlayer) {
            ItemStack selected = BattlegearInventoryArrowEvents.findInventoryArrowStack((EntityPlayer) entity);
            if (selected != null) {
                return selected;
            }
        }
        return arrow;
    }

    @Redirect(method = "renderEquippedBow(Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/EntityLivingBase;Z)V",
            at = @At(value = "INVOKE", target = "Lmods/battlegear2/api/quiver/QuiverArrowRegistry;isKnownArrow(Lnet/minecraft/item/ItemStack;)Z"), require = 2)
    private boolean riftflux$recognizeDrawnArrow(ItemStack arrow) {
        return QuiverArrowRegistry.isKnownArrow(arrow)
                || BattlegearInventoryArrowEvents.isUsableInventoryArrow(arrow);
    }
}
