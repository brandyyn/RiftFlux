package com.voidsrift.riftflux.mixin.early.minecart;

import com.voidsrift.riftflux.minecart.MinecartConfig;
import com.voidsrift.riftflux.minecart.MinecartSpeeds;
import net.minecraft.entity.item.EntityMinecartFurnace;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Scales the furnace cart push with MaxSpeed. Its cruising speed is where the push balances its 0.8 friction, so
 * it scales with the push.
 */
@Mixin(EntityMinecartFurnace.class)
public abstract class MixinEntityMinecartFurnace_Push {
    @Unique
    private float riftflux$pushMultiplier = Float.NaN;

    @ModifyConstant(method = "applyDrag", constant = @Constant(doubleValue = 0.05D))
    private double riftflux$scalePush(double push) {
        float multiplier = riftflux$pushMultiplier;
        if (Float.isNaN(multiplier)) {
            multiplier = MinecartConfig.maxSpeed / 8.0F * MinecartSpeeds.forClass(getClass())
                    * MinecartConfig.furnaceCartPushMultiplier;
            riftflux$pushMultiplier = multiplier;
        }
        return push * multiplier;
    }
}
