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
import diversity.suppliers.EnumTribe;
import diversity.suppliers.EnumVillager;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class EntityDwarf
extends EntityGlobalVillager {
    public EntityDwarf(World world) {
        this(world, EnumTribe.DWARF.getRandomVillager());
    }

    public EntityDwarf(World world, EnumVillager type) {
        super(world, type);
        this.setSize(0.6f, 1.2f);
        if (this.rand.nextBoolean()) {
            this.setCurrentItemOrArmor(0, new ItemStack(Items.iron_axe));
        } else {
            this.setCurrentItemOrArmor(0, new ItemStack(Items.iron_sword));
        }
    }

    @Override
    public ItemStack getHeldItem() {
        return this.canDefend() && !this.isChild() ? super.getHeldItem() : (this.isMiner() && !this.isChild() ? new ItemStack(Items.iron_pickaxe) : null);
    }

    public EntityVillager createChild(EntityAgeable p_90011_1_) {
        EntityDwarf entityvillager = new EntityDwarf(this.worldObj);
        entityvillager.onSpawnWithEgg(null);
        return entityvillager;
    }

    @Override
    protected boolean canAskForHelp() {
        return this.getProfession() == EnumVillager.DWARF_KING.profession;
    }

    public boolean isMiner() {
        return this.getProfession() == EnumVillager.DWARF_MINER.profession;
    }

    @Override
    public boolean canDefend() {
        return this.getProfession() == EnumVillager.DWARF_WARRIOR.profession;
    }
}

