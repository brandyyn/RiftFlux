package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.mixinhooks.EntityExperienceInvoker;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Type-safe access to the protected experience value, used by Legend Gear's loot drops instead of reflection. */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_ExperienceInvoker implements EntityExperienceInvoker {
    @Override
    @Invoker("getExperiencePoints")
    public abstract int riftflux$getExperiencePoints(EntityPlayer player);
}
