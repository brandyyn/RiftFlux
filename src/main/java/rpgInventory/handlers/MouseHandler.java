/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.eventhandler.SubscribeEvent
 *  cpw.mods.fml.common.gameevent.InputEvent$MouseInputEvent
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityClientPlayerMP
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraftforge.client.event.MouseEvent
 *  org.lwjgl.input.Mouse
 */
package rpgInventory.handlers;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.MouseEvent;
import org.lwjgl.input.Mouse;
import rpgInventory.RpgInventoryMod;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import rpgInventory.handlers.packets.PacketSyncBlockShield;

public class MouseHandler {
    @SubscribeEvent
    public void mouseInput(InputEvent.MouseInputEvent ev) {
        if (Mouse.getEventButton() == 1) {
            if (Mouse.isButtonDown((int)1)) {
                RpgInventoryMod.SNW.sendToServer((IMessage)new PacketSyncBlockShield(true));
            } else {
                RpgInventoryMod.SNW.sendToServer((IMessage)new PacketSyncBlockShield(false));
            }
        }
    }

    @SubscribeEvent
    public void mouse(MouseEvent ev) {
        EntityClientPlayerMP p = Minecraft.getMinecraft().thePlayer;
        PlayerRpgInventory inv = PlayerRpgInventory.get((EntityPlayer)p);
        if (inv.getShield() == null) {
            return;
        }
        if (ev.button == 0 && PlayerRpgInventory.get((EntityPlayer)Minecraft.getMinecraft().thePlayer).isBlocking()) {
            ev.setCanceled(true);
        }
    }
}

