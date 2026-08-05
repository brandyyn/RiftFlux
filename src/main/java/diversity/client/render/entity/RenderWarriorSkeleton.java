/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.renderer.entity.RenderLiving
 *  net.minecraft.entity.Entity
 *  net.minecraft.util.ResourceLocation
 */
package diversity.client.render.entity;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import diversity.client.model.ModelWarriorSkeleton;
import diversity.entity.EntityWarriorSkeleton;
import diversity.utils.ResourceTools;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

@SideOnly(value=Side.CLIENT)
public class RenderWarriorSkeleton
extends RenderLiving {
    private ModelWarriorSkeleton warriorSkeletonModel;

    public RenderWarriorSkeleton() {
        super((ModelBase)new ModelWarriorSkeleton(0.0f), 0.5f);
        this.warriorSkeletonModel = (ModelWarriorSkeleton)this.mainModel;
    }

    protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
        return ResourceTools.getResource(EntityWarriorSkeleton.class);
    }
}

