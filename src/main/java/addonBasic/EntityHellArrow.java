/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.projectile.EntityArrow
 *  net.minecraft.util.MathHelper
 *  net.minecraft.world.World
 */
package addonBasic;

import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityHellArrow
extends EntityArrow {
    World world;

    public EntityHellArrow(World par1World) {
        super(par1World);
        this.world = par1World;
    }

    public EntityHellArrow(World par1World, double par2, double par4, double par6) {
        super(par1World, par2, par4, par6);
        this.world = par1World;
    }

    public void onUpdate() {
        super.onUpdate();
        if (!this.world.isRemote) {
            if (!this.world.isAirBlock(MathHelper.floor_double((double)this.posX), MathHelper.floor_double((double)this.posY), MathHelper.floor_double((double)this.posZ))) {
                this.setDead();
            } else if (!this.world.isAirBlock(MathHelper.floor_double((double)this.posX), MathHelper.floor_double((double)this.posY) - 1, MathHelper.floor_double((double)this.posZ))) {
                this.setDead();
            }
        }
    }
}

