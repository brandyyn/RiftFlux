/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiButton
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.util.ResourceLocation
 *  org.lwjgl.opengl.GL11
 */
package rpgInventory.gui;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class BookGui
extends GuiScreen {
    private static final String TITLE_KEY = "gui.rpginventory.wizard_book.title";
    public final int xSizeOfTexture = 166;
    private static final ResourceLocation gui = new ResourceLocation("rpginventorymod:textures/gui/bookgui.png");
    public final int ySizeOfTexture = 181;

    public BookGui(EntityPlayer player) {
    }

    public void actionPerformed(GuiButton button) {
        if (button.id == 0) {
            this.mc.thePlayer.closeScreen();
        }
    }

    public boolean doesGuiPauseGame() {
        return true;
    }

    public void drawScreen(int i, int j, float f) {
        this.drawDefaultBackground();
        GL11.glColor4f((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        this.mc.renderEngine.bindTexture(gui);
        int posX = (this.width - 166) / 2;
        int posY = (this.height - 181) / 2;
        this.drawTexturedModalRect(posX, posY, 0, 0, 166, 181);
        this.drawTexturedModalRect(posX + 48, posY + 32, 192, 48, 16, 16);
        this.drawTexturedModalRect(posX + 64, posY + 32, 192, 0, 16, 16);
        this.drawTexturedModalRect(posX + 80, posY + 32, 176, 16, 16, 16);
        this.drawTexturedModalRect(posX + 112, posY + 32, 176, 48, 16, 16);
        this.drawTexturedModalRect(posX + 48, posY + 64, 192, 32, 16, 16);
        this.drawTexturedModalRect(posX + 64, posY + 64, 192, 0, 16, 16);
        this.drawTexturedModalRect(posX + 80, posY + 64, 176, 16, 16, 16);
        this.drawTexturedModalRect(posX + 112, posY + 64, 176, 32, 16, 16);
        this.drawTexturedModalRect(posX + 48, posY + 92, 192, 64, 16, 16);
        this.drawTexturedModalRect(posX + 64, posY + 92, 176, 0, 16, 16);
        this.drawTexturedModalRect(posX + 80, posY + 92, 176, 16, 16, 16);
        this.drawTexturedModalRect(posX + 112, posY + 92, 176, 64, 16, 16);
        this.drawTexturedModalRect(posX + 48, posY + 124, 192, 80, 16, 16);
        this.drawTexturedModalRect(posX + 64, posY + 124, 176, 0, 16, 16);
        this.drawTexturedModalRect(posX + 80, posY + 124, 176, 16, 16, 16);
        this.drawTexturedModalRect(posX + 112, posY + 124, 176, 80, 16, 16);
        this.drawString(this.fontRendererObj, net.minecraft.util.StatCollector.translateToLocal(TITLE_KEY), posX + 40, posY + 10, 0xFFFFFF);
        super.drawScreen(i, j, f);
    }

    public void initGui() {
        this.buttonList.clear();
        int posX = (this.width - 166) / 2;
        int posY = (this.height - 181) / 2;
        this.buttonList.add(new GuiButton(0, posX + 176, posY, 20, 20, net.minecraft.util.StatCollector.translateToLocal("text.riftflux.x")));
    }
}

