/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.EntityAgeable
 *  net.minecraft.entity.passive.EntityVillager
 *  net.minecraft.world.World
 */
package diversity.entity;

import diversity.entity.EntityGlobalVillager;
import diversity.suppliers.EnumTribe;
import diversity.suppliers.EnumVillager;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.world.World;

public class EntityTibetan
extends EntityGlobalVillager {
    public EntityTibetan(World world) {
        this(world, EnumTribe.TIBETAN.getRandomVillager());
    }

    public EntityTibetan(World world, EnumVillager type) {
        super(world, type);
    }

    public EntityVillager createChild(EntityAgeable p_90011_1_) {
        EntityTibetan entityvillager = new EntityTibetan(this.worldObj);
        entityvillager.onSpawnWithEgg(null);
        return entityvillager;
    }

    @Override
    protected boolean canAskForHelp() {
        return false;
    }

    @Override
    public boolean canDefend() {
        return false;
    }
}

