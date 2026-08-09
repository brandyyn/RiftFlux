/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.network.simpleimpl.IMessage
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityClientPlayerMP
 *  net.minecraft.client.gui.GuiButton
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.entity.player.EntityPlayer
 */
package addonMasters;

import addonMasters.RpgMastersAddon;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.EntityPlayer;
import rpgInventory.gui.rpginv.PacketNotify;
import rpgInventory.gui.rpginv.PlayerRpgContainer;
import rpgInventory.gui.rpginv.RpgGui;

@SideOnly(value=Side.CLIENT)
public class ButtonPetGui
extends GuiButton {
    private EntityPlayer player;
    private GuiScreen gui;

    public ButtonPetGui(int par1, int par2, int par3, int x, int y, GuiScreen gui, String par4Str) {
        super(par1, par2, par3, par4Str);
        this.player = Minecraft.getMinecraft().thePlayer;
        this.width = x;
        this.height = y;
        this.field_146123_n = true;
        this.enabled = true;
        this.gui = gui;
    }

    public boolean mousePressed(Minecraft par1Minecraft, int par2, int par3) {
        if (par2 >= this.xPosition && par2 <= this.xPosition + this.width && par3 >= this.yPosition && par3 <= this.yPosition + this.height) {
            EntityClientPlayerMP p = Minecraft.getMinecraft().thePlayer;
            PlayerRpgContainer container = (PlayerRpgContainer)((RpgGui)this.gui).inventorySlots;
            if (container.inventory.getCrystal() != null && container.inventory.getCrystal().getTagCompound() == null) {
                Minecraft.getMinecraft().thePlayer.closeScreen();
                RpgMastersAddon.SNW.sendToServer((IMessage)new PacketNotify("You need to summon your pet at least once !"));
            }
            if (container.inventory.getCrystal() != null && container.inventory.getCrystal().getTagCompound() != null && container.inventory.getCrystal().getItemDamage() > 0) {
                RpgMastersAddon.proxy.openGUI((EntityPlayer)p, container.inventory);
            }
            return false;
        }
        return super.mousePressed(par1Minecraft, par2, par3);
    }
}

