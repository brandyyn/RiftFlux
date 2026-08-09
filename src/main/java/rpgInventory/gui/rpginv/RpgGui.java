/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityClientPlayerMP
 *  net.minecraft.client.gui.GuiButton
 *  net.minecraft.client.gui.inventory.GuiContainer
 *  net.minecraft.client.renderer.OpenGlHelper
 *  net.minecraft.client.renderer.RenderHelper
 *  net.minecraft.client.renderer.entity.RenderManager
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.inventory.Container
 *  net.minecraft.util.ResourceLocation
 *  org.lwjgl.opengl.GL11
 */
package rpgInventory.gui.rpginv;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import rpgInventory.RpgInventoryMod;
import rpgInventory.gui.rpginv.PlayerRpgContainer;
import rpgInventory.gui.rpginv.PlayerRpgInventory;

@SideOnly(value=Side.CLIENT)
public class RpgGui
extends GuiContainer {
    private float xSize_lo;
    private float ySize_lo;
    public static String rpg = "Rpg";
    public static String hi = "Inventory";
    public static final ResourceLocation gui = new ResourceLocation("rpginventorymod:textures/gui/RpgInv.png");

    public static void renderPlayerinInv(Minecraft par0Minecraft, int par1, int par2, int par3, float par4, float par5) {
        GL11.glEnable((int)2903);
        GL11.glPushMatrix();
        GL11.glTranslatef((float)par1, (float)par2, (float)50.0f);
        GL11.glScalef((float)(-par3), (float)par3, (float)par3);
        GL11.glRotatef((float)180.0f, (float)0.0f, (float)0.0f, (float)1.0f);
        float var6 = par0Minecraft.thePlayer.renderYawOffset;
        float var7 = par0Minecraft.thePlayer.rotationYaw;
        float var8 = par0Minecraft.thePlayer.rotationPitch;
        GL11.glRotatef((float)135.0f, (float)0.0f, (float)1.0f, (float)0.0f);
        RenderHelper.enableStandardItemLighting();
        GL11.glRotatef((float)-135.0f, (float)0.0f, (float)1.0f, (float)0.0f);
        GL11.glRotatef((float)(-((float)Math.atan(par5 / 40.0f)) * 20.0f), (float)1.0f, (float)0.0f, (float)0.0f);
        par0Minecraft.thePlayer.renderYawOffset = (float)Math.atan(par4 / 40.0f) * 20.0f;
        par0Minecraft.thePlayer.rotationYaw = (float)Math.atan(par4 / 40.0f) * 40.0f;
        par0Minecraft.thePlayer.rotationPitch = -((float)Math.atan(par5 / 40.0f)) * 20.0f;
        par0Minecraft.thePlayer.rotationYawHead = par0Minecraft.thePlayer.rotationYaw;
        GL11.glTranslatef((float)0.0f, (float)par0Minecraft.thePlayer.yOffset, (float)0.0f);
        RenderManager.instance.playerViewY = 180.0f;
        RenderManager.instance.renderEntityWithPosYaw((Entity)par0Minecraft.thePlayer, 0.0, 0.0, 0.0, 0.0f, 1.0f);
        par0Minecraft.thePlayer.renderYawOffset = var6;
        par0Minecraft.thePlayer.rotationYaw = var7;
        par0Minecraft.thePlayer.rotationPitch = var8;
        GL11.glPopMatrix();
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable((int)32826);
        OpenGlHelper.setActiveTexture((int)OpenGlHelper.lightmapTexUnit);
        GL11.glDisable((int)3553);
        OpenGlHelper.setActiveTexture((int)OpenGlHelper.defaultTexUnit);
    }

    public RpgGui(EntityPlayer player, PlayerRpgInventory inv) {
        super((Container)new PlayerRpgContainer(player, inv));
    }

    public void actionPerformed(GuiButton button) {
        EntityClientPlayerMP p = Minecraft.getMinecraft().thePlayer;
        if (button.id == 0) {
            RpgInventoryMod.proxy.openGUI((EntityPlayer)p, 1);
        }
    }

    public boolean doesGuiPauseGame() {
        return false;
    }

    protected void drawGuiContainerBackgroundLayer(float var1, int var2, int var3) {
        GL11.glColor4f((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        this.mc.renderEngine.bindTexture(gui);
        int posX = (this.width - this.xSize) / 2;
        int posY = (this.height - this.ySize) / 2;
        this.drawTexturedModalRect(posX, posY, 0, 0, this.xSize, this.ySize);
        this.drawString(this.fontRendererObj, rpg, this.width / 2 + 39, this.height / 2 - 23, 0xFFFFFF);
        this.drawString(this.fontRendererObj, hi, this.width / 2 + 39, this.height / 2 - 15, 0xFFFFFF);
        RpgGui.renderPlayerinInv(this.mc, posX + 51, posY + 75, 30, (float)(posX + 51) - this.xSize_lo, (float)(posY + 75 - 50) - this.ySize_lo);
    }

    public void drawScreen(int par1, int par2, float par3) {
        super.drawScreen(par1, par2, par3);
        this.xSize_lo = par1;
        this.ySize_lo = par2;
    }

    public void initGui() {
        super.initGui();
        this.buttonList.clear();
        int posX = (this.width - this.xSize) / 2;
        int posY = (this.height - this.ySize) / 2;
        this.buttonList.add(new GuiButton(0, posX + 130, posY + 1, 50, 20, "Back"));
    }

    protected void keyTyped(char c, int i) {
        super.keyTyped(c, i);
        if (i == 1) {
            this.mc.thePlayer.closeScreen();
        }
    }
}

