/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.tileentity.TileEntity
 */
package net.nmccoy.legendgear.block;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;

public class TileEntityAltar
extends TileEntity {
    /** The altar has no per-tick behaviour (its old tick searched for a nearby player and did nothing), so it never ticks. */
    @Override
    public boolean canUpdate() {
        return false;
    }

    public int checkDedication() {
        return 1;
    }
}

