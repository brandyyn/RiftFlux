/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  addonDread.RpgDreadAddon
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityClientPlayerMP
 *  net.minecraft.item.ItemStack
 */
package addonDread;

import addonDread.RpgDreadAddon;
import addonDread.packets.PacketNecroSpecial;
import addonDread.packets.PacketPalaSpecial;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.item.ItemStack;
import rpgInventory.utils.ISpecialAbility;

public class SpecialAbility
implements ISpecialAbility {
    @Override
    public void specialAbility(ItemStack item) {
        EntityClientPlayerMP p = Minecraft.getMinecraft().thePlayer;
        if (item.getItem().equals(RpgDreadAddon.necroSkull)) {
            RpgDreadAddon.SNW.sendToServer((IMessage)new PacketNecroSpecial());
        } else if (item.getItem().equals(RpgDreadAddon.paladinSword)) {
            RpgDreadAddon.SNW.sendToServer((IMessage)new PacketPalaSpecial());
        }
    }
}

