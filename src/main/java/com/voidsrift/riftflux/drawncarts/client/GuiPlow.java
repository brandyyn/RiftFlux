package com.voidsrift.riftflux.drawncarts.client;

import com.voidsrift.riftflux.drawncarts.entity.EntityPlow;
import com.voidsrift.riftflux.drawncarts.gui.ContainerPlow;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/** Plow tool screen. Port of AstikorCarts' {@code PlowScreen}. */
public final class GuiPlow extends GuiContainer {
    private static final ResourceLocation TEXTURE = new ResourceLocation("riftflux", "textures/gui/drawncarts/plow.png");
    private final InventoryPlayer playerInv;
    private final EntityPlow plow;

    public GuiPlow(InventoryPlayer playerInv, EntityPlow plow) {
        super(new ContainerPlow(playerInv, plow));
        this.playerInv = playerInv;
        this.plow = plow;
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        this.fontRendererObj.drawString(I18n.format(this.plow.getInventoryName()), 8, 6, 0x404040);
        this.fontRendererObj.drawString(I18n.format(this.playerInv.getInventoryName()), 8, this.ySize - 96 + 2, 0x404040);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.getTextureManager().bindTexture(TEXTURE);
        drawTexturedModalRect((this.width - this.xSize) / 2, (this.height - this.ySize) / 2, 0, 0, this.xSize, this.ySize);
    }
}
