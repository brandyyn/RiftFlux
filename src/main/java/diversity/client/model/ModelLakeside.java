/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 */
package diversity.client.model;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import diversity.client.model.ModelGlobalVillager;

@SideOnly(value=Side.CLIENT)
public class ModelLakeside
extends ModelGlobalVillager {
    public ModelLakeside(float p_i1163_1_) {
        this(p_i1163_1_, 0.0f, 64, 64);
    }

    public ModelLakeside(float p_i1164_1_, float p_i1164_2_, int p_i1164_3_, int p_i1164_4_) {
        super(p_i1164_1_, p_i1164_2_, p_i1164_3_, p_i1164_4_);
        this.bipedHead.setTextureOffset(32, 0).addBox(-4.0f, -10.0f, -4.0f, 8, 7, 8, p_i1164_1_ + 0.5f);
        this.bipedHead.setTextureOffset(32, 15).addBox(-4.0f, -2.0f, -4.0f, 8, 4, 1, p_i1164_1_ + 0.3f);
    }
}

