/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.eventhandler.SubscribeEvent
 *  cpw.mods.fml.common.gameevent.TickEvent$ClientTickEvent
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 */
package addonMasters;

import addonMasters.ButtonPetGui;
import addonMasters.RpgMastersAddon;
import addonMasters.packets.PacketStorePet;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import java.util.List;
import com.voidsrift.riftflux.mixin.accessor.GuiScreenAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import rpgInventory.gui.rpginv.RpgGui;

public class ClientTickHandler {
    boolean added = false;

    @SubscribeEvent
    public void tickEnd(TickEvent.ClientTickEvent ev) {
        try {
            if (Minecraft.getMinecraft().currentScreen instanceof RpgGui) {
                RpgMastersAddon.SNW.sendToServer((IMessage)new PacketStorePet());
                if (Minecraft.getMinecraft().currentScreen != null && Minecraft.getMinecraft().theWorld != null && Minecraft.getMinecraft().thePlayer != null) {
                    if (Minecraft.getMinecraft().currentScreen instanceof RpgGui) {
                        this.added = true;
                        GuiScreen gui = Minecraft.getMinecraft().currentScreen;
                        List currentButtons = ((GuiScreenAccessor)gui).getButtonList();
                        for (int i = 0; i < currentButtons.size(); ++i) {
                            if (currentButtons.get(i) instanceof ButtonPetGui) {
                                return;
                            }
                        }
                        int posX = Minecraft.getMinecraft().currentScreen.width / 2;
                        int posY = Minecraft.getMinecraft().currentScreen.height / 2;
                        currentButtons.add(new ButtonPetGui(currentButtons.size() + 1, posX + 42, posY - 60, 50, 20, gui, "Pet Gui"));
                    }
                } else {
                    this.added = false;
                }
            } else {
                this.added = false;
            }
        }
        catch (Exception exception) {
            // empty catch block
        }
    }
}
