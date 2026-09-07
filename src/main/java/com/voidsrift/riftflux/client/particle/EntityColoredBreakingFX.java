package com.voidsrift.riftflux.client.particle;

import net.minecraft.client.particle.EntityBreakingFX;
import net.minecraft.item.Item;
import net.minecraft.world.World;

/**
 * Vanilla item-crack particle using the eaten item's icon and its exact heart
 * colour.  Extending EntityBreakingFX keeps the normal fragment shape,
 * jitter, scale, gravity, and resource-pack icon instead of using particles.png.
 */
public class EntityColoredBreakingFX extends EntityBreakingFX {
    public EntityColoredBreakingFX(
            World world,
            double x,
            double y,
            double z,
            double velocityX,
            double velocityY,
            double velocityZ,
            Item item,
            int metadata,
            int color
    ) {
        super(world, x, y, z, velocityX, velocityY, velocityZ, item, metadata);
        this.setRBGColorF(
                (color >> 16 & 255) / 255.0F,
                (color >> 8 & 255) / 255.0F,
                (color & 255) / 255.0F
        );
    }
}
