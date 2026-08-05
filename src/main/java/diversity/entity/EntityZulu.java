/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.EntityAgeable
 *  net.minecraft.entity.passive.EntityVillager
 *  net.minecraft.item.ItemStack
 *  net.minecraft.world.World
 */
package diversity.entity;

import diversity.entity.EntityGlobalVillager;
import diversity.suppliers.EnumItem;
import diversity.suppliers.EnumTribe;
import diversity.suppliers.EnumVillager;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class EntityZulu
extends EntityGlobalVillager {
    public EntityZulu(World world) {
        this(world, EnumTribe.ZULU.getRandomVillager());
    }

    public EntityZulu(World world, EnumVillager type) {
        super(world, type);
        this.setCurrentItemOrArmor(0, new ItemStack(EnumItem.stone_spear.item));
    }

    public EntityVillager createChild(EntityAgeable p_90011_1_) {
        EntityZulu entityvillager = new EntityZulu(this.worldObj);
        entityvillager.onSpawnWithEgg(null);
        return entityvillager;
    }

    @Override
    protected boolean canAskForHelp() {
        return this.getProfession() == EnumVillager.ZULU_CHIEF.profession;
    }

    @Override
    public boolean canDefend() {
        return this.getProfession() == EnumVillager.ZULU_WARRIOR.profession;
    }
}

