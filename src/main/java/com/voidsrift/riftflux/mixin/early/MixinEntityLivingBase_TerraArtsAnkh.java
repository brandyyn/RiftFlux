package com.voidsrift.riftflux.mixin.early;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.BaseAttributeMap;
import net.minecraft.potion.Potion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import terraWorld.terraArts.Utils.TAUtils;

/**
 * Prevents vanilla's negative potion attribute modifiers and client-side
 * isPotionActive checks from bypassing the live Ankh equipment/mana decision.
 * The actual PotionEffect object is never removed, so its timer and status
 * icon remain.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_TerraArtsAnkh {
    @Inject(
            method = "isPotionActive(Lnet/minecraft/potion/Potion;)Z",
            at = @At("RETURN"),
            cancellable = true
    )
    private void riftflux$hideAnkhBlockedPotion(Potion potion, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()
                && TAUtils.shouldSuppressPotionAttributes((EntityLivingBase) (Object) this, potion)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(
            method = "isPotionActive(I)Z",
            at = @At("RETURN"),
            cancellable = true
    )
    private void riftflux$hideAnkhBlockedPotionId(int potionId, CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValueZ()) {
            return;
        }
        Potion potion = potionId >= 0 && potionId < Potion.potionTypes.length
                ? Potion.potionTypes[potionId] : null;
        if (TAUtils.shouldSuppressPotionAttributes((EntityLivingBase) (Object) this, potion)) {
            cir.setReturnValue(false);
        }
    }

    @Redirect(
            method = "onNewPotionEffect(Lnet/minecraft/potion/PotionEffect;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/potion/Potion;applyAttributesModifiersToEntity(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/entity/ai/attributes/BaseAttributeMap;I)V"
            )
    )
    private void riftflux$skipAnkhAttributeApply(Potion potion, EntityLivingBase entity,
                                                  BaseAttributeMap attributes, int amplifier) {
        if (!TAUtils.shouldSuppressPotionAttributes(entity, potion)) {
            potion.applyAttributesModifiersToEntity(entity, attributes, amplifier);
        }
    }

    @Redirect(
            method = "onChangedPotionEffect(Lnet/minecraft/potion/PotionEffect;Z)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/potion/Potion;removeAttributesModifiersFromEntity(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/entity/ai/attributes/BaseAttributeMap;I)V"
            )
    )
    private void riftflux$skipAnkhAttributeRemove(Potion potion, EntityLivingBase entity,
                                                   BaseAttributeMap attributes, int amplifier) {
        if (!TAUtils.shouldSuppressPotionAttributes(entity, potion)) {
            potion.removeAttributesModifiersFromEntity(entity, attributes, amplifier);
        }
    }

    @Redirect(
            method = "onChangedPotionEffect(Lnet/minecraft/potion/PotionEffect;Z)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/potion/Potion;applyAttributesModifiersToEntity(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/entity/ai/attributes/BaseAttributeMap;I)V"
            )
    )
    private void riftflux$skipAnkhChangedAttributeApply(Potion potion, EntityLivingBase entity,
                                                         BaseAttributeMap attributes, int amplifier) {
        if (!TAUtils.shouldSuppressPotionAttributes(entity, potion)) {
            potion.applyAttributesModifiersToEntity(entity, attributes, amplifier);
        }
    }

    @Redirect(
            method = "onFinishedPotionEffect(Lnet/minecraft/potion/PotionEffect;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/potion/Potion;removeAttributesModifiersFromEntity(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/entity/ai/attributes/BaseAttributeMap;I)V"
            )
    )
    private void riftflux$skipAnkhFinishedAttributeRemove(Potion potion, EntityLivingBase entity,
                                                           BaseAttributeMap attributes, int amplifier) {
        if (!TAUtils.shouldSuppressPotionAttributes(entity, potion)) {
            potion.removeAttributesModifiersFromEntity(entity, attributes, amplifier);
        }
    }
}
