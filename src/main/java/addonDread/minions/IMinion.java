/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 */
package addonDread.minions;

import net.minecraft.entity.player.EntityPlayer;

public interface IMinion {
    public EntityPlayer getMaster();

    public void Harvest();

    public void setInvulnerable(boolean var1);
}


