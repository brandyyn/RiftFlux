/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.EntityAgeable
 *  net.minecraft.entity.passive.EntityVillager
 *  net.minecraft.init.Items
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
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class EntityEgyptian
extends EntityGlobalVillager {
    public EntityEgyptian(World world) {
        this(world, EnumTribe.EGYPTIAN.getRandomVillager());
    }

    public EntityEgyptian(World world, EnumVillager type) {
        super(world, type);
        if (this.rand.nextBoolean()) {
            this.setCurrentItemOrArmor(0, new ItemStack(Items.iron_sword));
        } else {
            this.setCurrentItemOrArmor(0, new ItemStack(EnumItem.iron_spear.item));
        }
    }

    public EntityVillager createChild(EntityAgeable p_90011_1_) {
        EntityEgyptian entityvillager = new EntityEgyptian(this.worldObj);
        entityvillager.onSpawnWithEgg(null);
        return entityvillager;
    }

    @Override
    protected boolean canAskForHelp() {
        return this.getProfession() == EnumVillager.EGYPTIAN_PHARAOH.profession;
    }

    @Override
    public boolean canDefend() {
        return this.getProfession() == EnumVillager.EGYPTIAN_GUARD.profession;
    }
}

