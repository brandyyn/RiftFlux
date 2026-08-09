/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.command.IEntitySelector
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.monster.IMob
 *  net.minecraft.entity.passive.EntityTameable
 *  net.minecraft.entity.player.EntityPlayer
 */
package addonDread.minions;

import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;

public class CustomMinionEntitySelector
implements IEntitySelector {
    EntityPlayer owner;

    public CustomMinionEntitySelector(EntityPlayer owner) {
        this.owner = owner;
    }

    public boolean isEntityApplicable(Entity var1) {
        if (var1 != this.owner) {
            if (var1 instanceof EntityTameable) {
                return ((EntityTameable)var1).getOwner() != this.owner;
            }
            if (var1 instanceof IMob) {
                return true;
            }
        }
        return false;
    }
}


