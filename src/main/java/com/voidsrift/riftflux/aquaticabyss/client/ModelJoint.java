package com.voidsrift.riftflux.aquaticabyss.client;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;

/**
 * A pivot with an inner part (replaces AnimationAPI's {@code ModelJoint}). Boxes and children go on the inner part,
 * so the joint and the part can be rotated separately: the joint for the pose, the part for the animation.
 */
@SideOnly(Side.CLIENT)
public class ModelJoint extends ModelRenderer {
    private final ModelRenderer model;

    public ModelJoint(ModelBase base, int textureX, int textureY) {
        super(base);
        model = new ModelRenderer(base, textureX, textureY);
        super.addChild(model);
    }

    @Override
    public ModelRenderer addBox(float x, float y, float z, int width, int height, int depth) {
        model.addBox(x, y, z, width, height, depth);
        return this;
    }

    @Override
    public void addBox(float x, float y, float z, int width, int height, int depth, float inflate) {
        model.addBox(x, y, z, width, height, depth, inflate);
    }

    @Override
    public void addChild(ModelRenderer child) {
        model.addChild(child);
    }

    public ModelRenderer getModel() {
        return model;
    }
}
