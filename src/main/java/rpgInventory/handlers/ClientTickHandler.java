/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.eventhandler.SubscribeEvent
 *  cpw.mods.fml.common.gameevent.TickEvent$ClientTickEvent
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.gui.inventory.GuiContainerCreative
 *  net.minecraft.client.gui.inventory.GuiInventory
 */
package rpgInventory.handlers;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import com.voidsrift.riftflux.mixin.accessor.GuiScreenAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiInventory;
import rpgInventory.gui.ButtonInventory;

public class ClientTickHandler {
    boolean added = false;

    @SideOnly(value=Side.CLIENT)
    @SubscribeEvent
    public void clientTick(TickEvent.ClientTickEvent ev) {
        if (Minecraft.getMinecraft().currentScreen != null && Minecraft.getMinecraft().theWorld != null && Minecraft.getMinecraft().thePlayer != null) {
            if (Minecraft.getMinecraft().currentScreen instanceof GuiInventory || Minecraft.getMinecraft().currentScreen instanceof GuiContainerCreative) {
                if (!this.added) {
                    this.added = true;
                    GuiScreen gui = Minecraft.getMinecraft().currentScreen;
                    List currentButtons = ((GuiScreenAccessor)gui).getButtonList();
                    int offsetx = 40;
                    int offsety = 188;
                    int posX = Minecraft.getMinecraft().currentScreen.width / 2;
                    int posY = Minecraft.getMinecraft().currentScreen.height / 2;
                    currentButtons.add(new ButtonInventory(currentButtons.size() + 1, posX - offsetx, posY + offsety, 80, 20, "Rpg Inventory"));
                }
            } else {
                this.added = false;
            }
        } else {
            this.added = false;
        }
    }
}
