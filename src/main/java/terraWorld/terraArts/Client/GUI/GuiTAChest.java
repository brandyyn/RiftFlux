/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  cpw.mods.fml.relauncher.SideOnly
 *  net.minecraft.client.gui.inventory.GuiContainer
 *  net.minecraft.entity.player.InventoryPlayer
 *  net.minecraft.inventory.Container
 *  net.minecraft.inventory.IInventory
 *  net.minecraft.util.ResourceLocation
 *  net.minecraft.util.StatCollector
 *  org.lwjgl.opengl.GL11
 */
package terraWorld.terraArts.Client.GUI;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import org.lwjgl.opengl.GL11;
import terraWorld.terraArts.Common.Inventory.ContainerChest;
import terraWorld.terraArts.Common.Tile.TileEntityTAChest;

@SideOnly(value=Side.CLIENT)
public class GuiTAChest
extends GuiContainer {
    private static final ResourceLocation dispenserGuiTextures = new ResourceLocation("textures/gui/container/dispenser.png");
    private static final ResourceLocation chestGuiTextures = new ResourceLocation("textures/gui/container/generic_54.png");
    public TileEntityTAChest theDispenser;

    public GuiTAChest(InventoryPlayer par1InventoryPlayer, TileEntityTAChest par2TileEntityDispenser) {
        super((Container)new ContainerChest((IInventory)par1InventoryPlayer, par2TileEntityDispenser));
        this.theDispenser = par2TileEntityDispenser;
        if (par2TileEntityDispenser.getSizeInventory() > 9) {
            int rows = Math.max(1, (par2TileEntityDispenser.getSizeInventory() + 8) / 9);
            this.ySize = 114 + rows * 18;
        }
    }

    protected void drawGuiContainerForegroundLayer(int par1, int par2) {
        String s = StatCollector.translateToLocal("container.terraarts.chest");
        this.fontRendererObj.drawString(s, this.xSize / 2 - this.fontRendererObj.getStringWidth(s) / 2, 6, 0x404040);
        this.fontRendererObj.drawString(StatCollector.translateToLocal((String)"container.inventory"), 8, this.ySize - 96 + 2, 0x404040);
    }

    protected void drawGuiContainerBackgroundLayer(float par1, int par2, int par3) {
        GL11.glColor4f((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        int k = (this.width - this.xSize) / 2;
        int l = (this.height - this.ySize) / 2;
        if (this.theDispenser.getSizeInventory() <= 9) {
            this.mc.getTextureManager().bindTexture(dispenserGuiTextures);
            this.drawTexturedModalRect(k, l, 0, 0, this.xSize, this.ySize);
            return;
        }

        int rows = Math.max(1, (this.theDispenser.getSizeInventory() + 8) / 9);
        this.mc.getTextureManager().bindTexture(chestGuiTextures);
        int inventoryHeight = 17 + rows * 18;
        this.drawTexturedModalRect(k, l, 0, 0, this.xSize, inventoryHeight);
        this.drawTexturedModalRect(k, l + inventoryHeight, 0, 126, this.xSize, 96);
    }
}
