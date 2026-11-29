package com.voidsrift.riftflux.mixin.late.lightsabers;

import com.fiskmods.lightsabers.common.data.ALEntityData;
import com.fiskmods.lightsabers.common.event.CommonEventHandler;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.UUID;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Lightsabers' LivingUpdateEvent handler runs for every living entity every tick, and for each one parses two
 * constant UUIDs, builds two attribute modifiers, then removes and re-applies its stun/speed modifiers. That block is
 * skipped when the speed-attribute lookup reports no attribute, so the lookup reports none for an entity with no
 * Lightsabers status effects and neither modifier applied: the original block would remove nothing and apply nothing.
 */
@Mixin(value = CommonEventHandler.class, remap = false)
public abstract class MixinCommonEventHandler_IdleSpeedModifiers {
    @Unique
    private static final UUID riftflux$STUN_MODIFIER = UUID.fromString("B2AB4DE3-8276-4B86-A448-230FA6FDC689");

    @Unique
    private static final UUID riftflux$SPEED_MODIFIER = UUID.fromString("A1AB4DE3-8276-4B86-A448-480FA6DDB389");

    @WrapOperation(method = "onLivingUpdate", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/entity/EntityLivingBase;getEntityAttribute(Lnet/minecraft/entity/ai/attributes/IAttribute;)Lnet/minecraft/entity/ai/attributes/IAttributeInstance;"),
            remap = false, require = 1)
    private IAttributeInstance riftflux$skipIdleEntities(EntityLivingBase entity, IAttribute attribute,
            Operation<IAttributeInstance> original, @Local ALEntityData data) {
        IAttributeInstance instance = original.call(entity, attribute);
        if (instance != null && data.activeEffects.isEmpty()
                && instance.getModifier(riftflux$STUN_MODIFIER) == null && instance.getModifier(riftflux$SPEED_MODIFIER) == null) {
            return null;
        }
        return instance;
    }
}
