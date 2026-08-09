/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 */
package rpgInventory.handlers.packets;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import rpgInventory.RpgInventoryMod;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import rpgInventory.handlers.packets.PacketSyncOwnInventory;

public class PacketHelper {
    public static void syncOwnInventory(EntityPlayerMP player, PlayerRpgInventory inv) {
        RpgInventoryMod.SNW.sendTo((IMessage)new PacketSyncOwnInventory((EntityPlayer)player), player);
    }
}

