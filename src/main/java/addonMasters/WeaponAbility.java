/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityClientPlayerMP
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 */
package addonMasters;

import addonMasters.RpgMastersAddon;
import addonMasters.packets.PacketTeleport;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import rpgInventory.utils.ISpecialAbility;
import rpgInventory.utils.RpgUtility;

public class WeaponAbility
implements ISpecialAbility {
    @Override
    public void specialAbility(ItemStack item) {
        EntityClientPlayerMP p = Minecraft.getMinecraft().thePlayer;
        if (RpgUtility.canSpecial((EntityPlayer)p, RpgMastersAddon.daggers)) {
            RpgMastersAddon.SNW.sendToServer((IMessage)new PacketTeleport());
        }
    }
}

