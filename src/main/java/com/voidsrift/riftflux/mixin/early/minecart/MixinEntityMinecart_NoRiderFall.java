package com.voidsrift.riftflux.mixin.early.minecart;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A cart passes its fall distance to its rider when it lands (Entity.fall). Ridden carts restart their fall count
 * every tick; an airborne cart falls at most about 0.8 blocks per tick, well below the 3 blocks that hurt. Unridden
 * carts keep counting, so TNT carts still explode on a long drop.
 */
@Mixin(EntityMinecart.class)
public abstract class MixinEntityMinecart_NoRiderFall extends Entity {
    protected MixinEntityMinecart_NoRiderFall(World world) {
        super(world);
    }

    @Inject(method = "onUpdate", at = @At("HEAD"))
    private void riftflux$resetRiderFall(CallbackInfo ci) {
        if (riddenByEntity != null) {
            fallDistance = 0.0F;
            riddenByEntity.fallDistance = 0.0F;
        }
    }
}
