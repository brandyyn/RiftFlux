package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.specialarmor.SlimeyBootsEvents.Bounce;
import com.voidsrift.riftflux.specialarmor.SlimeyBootsEvents.BounceHolder;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_SlimeyBounce implements BounceHolder {
    @Unique
    private Bounce riftflux$slimeyBounce;

    @Override
    public Bounce riftflux$getSlimeyBounce() {
        return riftflux$slimeyBounce;
    }

    @Override
    public void riftflux$setSlimeyBounce(Bounce bounce) {
        riftflux$slimeyBounce = bounce;
    }
}
