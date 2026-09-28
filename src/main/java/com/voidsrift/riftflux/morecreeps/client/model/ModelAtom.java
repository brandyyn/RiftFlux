package com.voidsrift.riftflux.morecreeps.client.model;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

/**
 * 1.2.5 Atom: a nucleus with three orbiting electrons. 1.2.5 advanced the spin by a fixed step on every rendered
 * frame of a shared model; here the angles come from the entity's age (three steps per tick, about the 1.2.5 speed
 * at 60 frames per second), so every atom spins on its own and nothing moves while the game is paused.
 */
@SideOnly(Side.CLIENT)
public class ModelAtom extends ModelBase {
    private static final float FRAMES_PER_TICK = 3.0F;

    public ModelRenderer box1;
    public ModelRenderer box2;
    public ModelRenderer box3;
    public ModelRenderer head;

    public ModelAtom() {
        box1 = new ModelRenderer(this, 0, 18);
        box1.addBox(0.0F, 7.0F, 0.0F, 2, 2, 2, 0.0F);
        box1.setRotationPoint(0.0F, 16.0F, 0.0F);
        box2 = new ModelRenderer(this, 0, 6);
        box2.addBox(0.0F, -7.0F, 0.0F, 2, 2, 2, 0.0F);
        box2.setRotationPoint(0.0F, 15.0F, 0.0F);
        box3 = new ModelRenderer(this, 0, 12);
        box3.addBox(5.0F, -2.0F, 0.0F, 2, 2, 2, 0.0F);
        box3.setRotationPoint(0.0F, 15.0F, 0.0F);
        head = new ModelRenderer(this, 0, 0);
        head.addBox(-1.0F, -1.0F, -1.0F, 3, 3, 3, 0.0F);
        head.setRotationPoint(0.0F, 15.0F, 0.0F);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
        setRotationAngles(f, f1, f2, f3, f4, f5, entity);
        box1.render(f5);
        box2.render(f5);
        box3.render(f5);
        head.render(f5);
    }

    @Override
    public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity entity) {
        float frames = (f2 + entity.getEntityId() * 7.0F) * FRAMES_PER_TICK;
        head.rotateAngleX = frames * 0.055F;
        head.rotateAngleZ = frames * 0.055F;
        box1.rotateAngleX = 0.52184F + frames * 0.5F;
        box1.rotateAngleY = -0.67804F;
        box1.rotateAngleZ = 0.0452F + frames * 0.5F;
        box2.rotateAngleX = frames * 0.25F;
        box2.rotateAngleZ = frames * 0.25F;
        box3.rotateAngleX = 3.14159F + frames * 0.15F;
        box3.rotateAngleY = 0.58764F;
        box3.rotateAngleZ = 0.27122F + frames * 0.15F;
    }
}
