package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntitySlime.class)
public abstract class MixinEntitySlime_Swim extends EntityLiving {

    private MixinEntitySlime_Swim(World world) {
        super(world);
    }

    /**
     * Slime AI clears isJumping whenever it is off the ground, so it sinks in liquids.
     * Holding jump while submerged uses the vanilla EntityLivingBase water/lava swim impulse.
     */
    @Inject(method = "updateEntityActionState", at = @At("TAIL"))
    private void riftflux$swim(CallbackInfo ci) {
        if (ModConfig.slimesSwim && (this.isInWater() || this.handleLavaMovement())) {
            this.isJumping = true;
        }
    }
}
