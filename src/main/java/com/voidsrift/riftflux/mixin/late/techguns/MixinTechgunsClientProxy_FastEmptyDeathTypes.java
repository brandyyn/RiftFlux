package com.voidsrift.riftflux.mixin.late.techguns;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.HashMap;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Short-circuits Techguns ClientProxy.hasDeathType when entityDeathTypes is empty,
 * avoiding per-entity-per-frame String/byte[] key construction and HashMap lookup
 * inside RenderLivingEvent.Pre when no entities have an active death animation override.
 */
@Pseudo
@Mixin(targets = "techguns.client.ClientProxy", remap = false)
public abstract class MixinTechgunsClientProxy_FastEmptyDeathTypes {
    @Shadow
    private HashMap<?, ?> entityDeathTypes;

    @WrapMethod(method = "hasDeathType")
    private boolean riftflux$fastHasDeathType(EntityLivingBase entity, Operation<Boolean> original) {
        HashMap<?, ?> map = this.entityDeathTypes;
        if (map == null || map.isEmpty()) {
            return false;
        }
        return original.call(entity);
    }
}
