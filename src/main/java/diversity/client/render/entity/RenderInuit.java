/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 */
package diversity.client.render.entity;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import diversity.client.model.ModelInuit;
import diversity.client.render.entity.RenderGlobalVillager;

@SideOnly(value=Side.CLIENT)
public class RenderInuit
extends RenderGlobalVillager {
    protected ModelInuit villagerModel;

    public RenderInuit() {
        super(new ModelInuit(0.0f), 0.5f);
        this.villagerModel = (ModelInuit)this.mainModel;
    }
}

