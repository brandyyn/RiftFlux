package com.voidsrift.riftflux.client.particle;

import net.minecraft.block.Block;
import net.minecraft.client.particle.EntityDiggingFX;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import tk.nukeduck.hearts.HeartColorData;
import tk.nukeduck.hearts.renderer.BakedHeartCrystalTextures;

/** Heart Crystal block-crack particle using a baked block-atlas variant. */
public final class EntityColoredHeartCrystalDiggingFX extends EntityDiggingFX {
    public EntityColoredHeartCrystalDiggingFX(
            World world,
            double x,
            double y,
            double z,
            double velocityX,
            double velocityY,
            double velocityZ,
            Block block,
            int metadata,
            ItemStack stack
        ) {
        super(world, x, y, z, velocityX, velocityY, velocityZ, block, metadata);
        int color = HeartColorData.getColor(stack);
        IIcon icon = color != HeartColorData.NO_TINT
                ? BakedHeartCrystalTextures.getBlockIcon(color)
                : stack != null && stack.getItem() != null
                ? stack.getIconIndex()
                : null;
        if (icon != null) {
            this.setParticleIcon(icon);
        } else {
            // EntityDiggingFX starts with the base red crystal icon. Never
            // leave that fallback active for a custom colour.
            this.setDead();
        }
    }
}
