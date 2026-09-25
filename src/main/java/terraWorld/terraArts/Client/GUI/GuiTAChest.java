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
import net.minecraft.block.Block;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import org.lwjgl.opengl.GL11;
import com.voidsrift.riftflux.terramine.BlockTerraMineChest;
import com.voidsrift.riftflux.terramine.TerraMineChestColor;
import com.voidsrift.riftflux.terramine.TerraMineChestLockInfo;
import com.voidsrift.riftflux.terramine.TileEntityTerraMineChest;
import terraWorld.terraArts.Common.Inventory.ContainerChest;
import terraWorld.terraArts.Common.Tile.TileEntityTAChest;

@SideOnly(value=Side.CLIENT)
public class GuiTAChest
extends GuiContainer {
    /** The generic_54 texture is gray, so one normal tint pass looks muddy. */
    private static final float GOLD_GUI_BRIGHTNESS_PASS_ALPHA = 0.33F;
    private static final ResourceLocation dispenserGuiTextures = new ResourceLocation("textures/gui/container/dispenser.png");
    private static final ResourceLocation chestGuiTextures = new ResourceLocation("textures/gui/container/generic_54.png");
    public TileEntityTAChest theDispenser;

    public GuiTAChest(InventoryPlayer par1InventoryPlayer, TileEntityTAChest par2TileEntityDispenser) {
        super((Container)new ContainerChest((IInventory)par1InventoryPlayer, par2TileEntityDispenser));
        this.theDispenser = par2TileEntityDispenser;
        if (!usesDispenserLayout()) {
            int rows = Math.max(1, (par2TileEntityDispenser.getSizeInventory() + 8) / 9);
            this.ySize = 114 + rows * 18;
        }
    }

    protected void drawGuiContainerForegroundLayer(int par1, int par2) {
        String s = getChestTitle();
        this.fontRendererObj.drawString(s, 8, 6, TerraMineChestLockInfo.getTierRgb(getLockTier()));
        this.fontRendererObj.drawString(StatCollector.translateToLocal((String)"container.inventory"), 8, this.ySize - 96 + 2, 0x404040);
    }

    protected void drawGuiContainerBackgroundLayer(float par1, int par2, int par3) {
        applyChestTint(getVisualTier(), getRuneTint());
        try {
            int k = (this.width - this.xSize) / 2;
            int l = (this.height - this.ySize) / 2;
            if (usesDispenserLayout()) {
                this.mc.getTextureManager().bindTexture(dispenserGuiTextures);
                this.drawTexturedModalRect(k, l, 0, 0, this.xSize, this.ySize);
                return;
            }

            int rows = Math.max(1, (this.theDispenser.getSizeInventory() + 8) / 9);
            this.mc.getTextureManager().bindTexture(chestGuiTextures);
            int inventoryHeight = 17 + rows * 18;
            this.drawTexturedModalRect(k, l, 0, 0, this.xSize, inventoryHeight);
            this.drawTexturedModalRect(k, l + inventoryHeight, 0, 126, this.xSize, 96);
            brightenGoldGui(getVisualTier(), getRuneTint(), k, l, inventoryHeight);
        } finally {
            GL11.glColor4f((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        }
    }

    /**
     * Lift only the gold variant after the normal tint pass. Additive blending
     * brightens the gray GUI fill without washing out its black borders.
     */
    private void brightenGoldGui(int visualTier, int runeTint, int left, int top, int inventoryHeight) {
        if (visualTier != 1) {
            return;
        }
        int color = TerraMineChestColor.getGuiTintRgb(visualTier, runeTint);
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT);
        try {
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
            GL11.glColor4f(
                    ((color >> 16) & 255) / 255.0F,
                    ((color >> 8) & 255) / 255.0F,
                    (color & 255) / 255.0F,
                    GOLD_GUI_BRIGHTNESS_PASS_ALPHA);
            this.drawTexturedModalRect(left, top, 0, 0, this.xSize, inventoryHeight);
            this.drawTexturedModalRect(left, top + inventoryHeight, 0, 126, this.xSize, 96);
        } finally {
            GL11.glPopAttrib();
        }
    }

    private String getChestTitle() {
        Block block = this.theDispenser == null ? null : this.theDispenser.getBlockType();
        if (block instanceof BlockTerraMineChest) {
            String key = block.getUnlocalizedName() + ".name";
            String translated = StatCollector.translateToLocal(key);
            if (!key.equals(translated)) {
                return translated;
            }
        }
        return StatCollector.translateToLocal("container.terraarts.chest");
    }

    private int getVisualTier() {
        Block block = this.theDispenser == null ? null : this.theDispenser.getBlockType();
        return block instanceof BlockTerraMineChest
                ? ((BlockTerraMineChest) block).getDefaultLockTier()
                : 0;
    }

    private int getLockTier() {
        if (this.theDispenser != null
                && this.theDispenser.rarity >= 0
                && this.theDispenser.rarity <= 4) {
            return this.theDispenser.rarity;
        }
        return getVisualTier();
    }

    private static void applyChestTint(int visualTier, int runeTint) {
        int color = TerraMineChestColor.getGuiTintRgb(visualTier, runeTint);
        GL11.glColor4f(
                ((color >> 16) & 255) / 255.0F,
                ((color >> 8) & 255) / 255.0F,
                (color & 255) / 255.0F,
                1.0F);
    }

    private int getRuneTint() {
        return this.theDispenser instanceof TileEntityTerraMineChest
                ? ((TileEntityTerraMineChest) this.theDispenser).getGlintRuneTint()
                : TerraMineChestColor.NO_TINT;
    }

    private boolean usesDispenserLayout() {
        return !(this.theDispenser instanceof TileEntityTerraMineChest)
                && this.theDispenser.getSizeInventory() <= 9;
    }
}
