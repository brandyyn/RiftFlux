/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.client.model.ModelSkeleton
 *  net.minecraft.entity.EntityLivingBase
 */
package diversity.client.model;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelSkeleton;
import net.minecraft.entity.EntityLivingBase;

@SideOnly(value=Side.CLIENT)
public class ModelWarriorSkeleton
extends ModelSkeleton {
    public ModelWarriorSkeleton(float p_i1163_1_) {
        super(p_i1163_1_);
    }

    public void setLivingAnimations(EntityLivingBase p_78086_1_, float p_78086_2_, float p_78086_3_, float p_78086_4_) {
    }
}

