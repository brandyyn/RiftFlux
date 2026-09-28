package com.voidsrift.riftflux.morecreeps.client.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.World;

/** 1.2.5 {@code CREEPSFxPee}: small yellow drops (the gold-helmet sprite, index 4) arcing forward from a Bum. */
@SideOnly(Side.CLIENT)
public class FxPee extends CreepsFx {
    /** 1.2.5 items.png slot 4, the gold helmet, which the Bum passed for its yellow drops. */
    public static final int GOLD_HELMET_SPRITE = 4 + CreepsParticleSprites.LEGACY_OFFSET;

    public FxPee(World world, double x, double y, double z, int part, float scale) {
        super(world, x, y, z, part, Cut.QUARTER_NEAR_CORNER);
        setSize(0.3F, 0.3F);
        particleGravity = 3.55F;
        particleScale *= 0.2F * scale;
    }

    /** One drop pushed along the heading {@code (d, d1)} as 1.2.5 {@code CREEPSEntityBum} did. */
    public FxPee(World world, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed,
                 double d, double d1) {
        this(world, x, y, z, GOLD_HELMET_SPRITE, 1.0F);
        motionX += xSpeed + d * 0.24D;
        motionY += ySpeed;
        motionZ += zSpeed + d1 * 0.24D;
    }
}
