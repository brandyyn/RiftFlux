/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.inventory.GuiContainer
 *  net.minecraft.entity.player.InventoryPlayer
 *  net.minecraft.inventory.Container
 *  net.minecraft.util.ResourceLocation
 *  net.minecraft.util.StatCollector
 *  org.lwjgl.opengl.GL11
 */
package rpgInventory.block.te;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import org.lwjgl.opengl.GL11;
import rpgInventory.block.te.MoldContainer;
import rpgInventory.block.te.TEMold;

public class GuiMF
extends GuiContainer {
    private TEMold forgeInventory;
    public static final ResourceLocation icons = new ResourceLocation("rpginventorymod:textures/gui/RPGinventoryTM.png");
    public static final ResourceLocation gui = new ResourceLocation("rpginventorymod:textures/gui/Forge.png");

    public GuiMF(InventoryPlayer inventory, TEMold te) {
        super((Container)new MoldContainer(inventory, te));
        this.forgeInventory = te;
        this.xSize = 176;
        this.ySize = 184;
    }

    protected void drawGuiContainerBackgroundLayer(float par1, int par2, int par3) {
        // Tint the original grey forge panel red, matching RiftFlux's tinted container GUIs.
        GL11.glColor4f(0.72F, 0.28F, 0.28F, 1.0F);
        int j = (this.width - this.xSize) / 2;
        int k = (this.height - this.ySize) / 2;
        this.mc.renderEngine.bindTexture(gui);
        this.drawTexturedModalRect(j, k, 0, 0, this.xSize, this.ySize);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        if (this.forgeInventory.isBurning()) {
            int burn = this.forgeInventory.getTimeRemainingScaled(33);
            this.drawTexturedModalRect(j + 33, k + 58, 176, 0, 45, burn);
        }
        int update = this.forgeInventory.getProgressScaled(60);
        this.drawTexturedModalRect(j + 78, k + 43, 176, 33, update, 15);
        j += 96;
        k += 51;
        float ratio = 0.0625f;
        float x = 1.0f * ratio;
        float y = 6.0f * ratio;
        this.mc.renderEngine.bindTexture(icons);
        GL11.glEnable((int)3042);
        GL11.glBlendFunc((int)770, (int)771);
        GL11.glColor4f((float)1.0f, (float)1.0f, (float)1.0f, (float)0.85f);
        GL11.glBegin((int)7);
        GL11.glTexCoord2f((float)x, (float)y);
        GL11.glVertex3f((float)j, (float)k, (float)0.0f);
        GL11.glTexCoord2f((float)x, (float)(y + ratio));
        GL11.glVertex3f((float)j, (float)(k + 16), (float)0.0f);
        GL11.glTexCoord2f((float)(x + ratio), (float)(y + ratio));
        GL11.glVertex3f((float)(j + 16), (float)(k + 16), (float)0.0f);
        GL11.glTexCoord2f((float)(x + ratio), (float)y);
        GL11.glVertex3f((float)(j + 16), (float)k, (float)0.0f);
        GL11.glEnd();
        x = 2.0f * ratio;
        GL11.glBegin((int)7);
        GL11.glTexCoord2f((float)x, (float)y);
        GL11.glVertex3f((float)(j -= 48), (float)(k -= 19), (float)0.0f);
        GL11.glTexCoord2f((float)x, (float)(y + ratio));
        GL11.glVertex3f((float)j, (float)(k + 16), (float)0.0f);
        GL11.glTexCoord2f((float)(x + ratio), (float)(y + ratio));
        GL11.glVertex3f((float)(j + 16), (float)(k + 16), (float)0.0f);
        GL11.glTexCoord2f((float)(x + ratio), (float)y);
        GL11.glVertex3f((float)(j + 16), (float)k, (float)0.0f);
        GL11.glEnd();
        x = 0.0f * ratio;
        GL11.glBegin((int)7);
        GL11.glTexCoord2f((float)x, (float)y);
        GL11.glVertex3f((float)(j += 48), (float)k, (float)0.0f);
        GL11.glTexCoord2f((float)x, (float)(y + ratio));
        GL11.glVertex3f((float)j, (float)(k + 16), (float)0.0f);
        GL11.glTexCoord2f((float)(x + ratio), (float)(y + ratio));
        GL11.glVertex3f((float)(j + 16), (float)(k + 16), (float)0.0f);
        GL11.glTexCoord2f((float)(x + ratio), (float)y);
        GL11.glVertex3f((float)(j + 16), (float)k, (float)0.0f);
        GL11.glEnd();
        GL11.glColor4f((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
    }

    protected void drawGuiContainerForegroundLayer(int par1, int par2) {
        this.fontRendererObj.drawString(StatCollector.translateToLocal((String)"container.inventory"), 8, this.ySize - 96 + 2, 0xFFFFFF);
        this.fontRendererObj.drawString(StatCollector.translateToLocal(this.forgeInventory.getInventoryName()), 5, this.ySize - 180, 0xFFFFFF);
    }
}
