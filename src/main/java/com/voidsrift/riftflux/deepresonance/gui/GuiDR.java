package com.voidsrift.riftflux.deepresonance.gui;

import com.voidsrift.riftflux.deepresonance.DeepResonanceConfig;
import com.voidsrift.riftflux.deepresonance.LaserCatalysts;
import com.voidsrift.riftflux.deepresonance.tile.TileCrystalizer;
import com.voidsrift.riftflux.deepresonance.tile.TileDRInventory;
import com.voidsrift.riftflux.deepresonance.tile.TileLaser;
import com.voidsrift.riftflux.deepresonance.tile.TilePedestal;
import com.voidsrift.riftflux.deepresonance.tile.TilePurifier;
import com.voidsrift.riftflux.deepresonance.tile.TileSmelter;
import com.voidsrift.riftflux.deepresonance.tile.TileValve;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import org.lwjgl.opengl.GL11;

/** Machine GUI on the original 180x152 backgrounds: RF bar, progress, laser liquid/bonuses, valve thresholds. */
public class GuiDR extends GuiContainer {
    private static final String[] VALVE_KEYS = {"purity", "strength", "efficiency", "max_mb"};
    private final ContainerDR container;
    private final ResourceLocation background;

    public GuiDR(InventoryPlayer playerInv, TileDRInventory tile) {
        super(new ContainerDR(playerInv, tile));
        this.container = (ContainerDR) inventorySlots;
        this.xSize = 180;
        this.ySize = 152;
        this.background = new ResourceLocation("riftflux", "textures/gui/deepresonance/" + textureName(tile) + ".png");
    }

    private static String textureName(TileDRInventory tile) {
        if (tile instanceof TileSmelter) {
            return "smelter";
        }
        if (tile instanceof TilePurifier) {
            return "purifier";
        }
        if (tile instanceof TileCrystalizer) {
            return "crystalizer";
        }
        if (tile instanceof TileLaser) {
            return "laser";
        }
        if (tile instanceof TilePedestal) {
            return "pedestal";
        }
        return "valve";
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        super.initGui();
        if (container.tile instanceof TileValve) {
            String[] labels = {"--", "-", "+", "++"};
            for (int row = 0; row < 4; row++) {
                for (int b = 0; b < 4; b++) {
                    buttonList.add(new GuiButton(row * 4 + b, guiLeft + 82 + b * 22, guiTop + 5 + row * 12, 20, 12, labels[b]));
                }
            }
            buttonList.add(new GuiButton(16, guiLeft + 82, guiTop + 54, 86, 12,
                    StatCollector.translateToLocal("riftflux.deepresonance.valve.cycle")));
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        mc.playerController.sendEnchantPacket(container.windowId, button.id);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager().bindTexture(background);
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
        int capacity = container.tile.getEnergyCapacity();
        if (capacity > 0) {
            int h = container.tile instanceof TileLaser ? 59 : 54;
            int filled = (int) ((long) container.energy * h / capacity);
            drawRect(guiLeft + 10, guiTop + 7 + h - filled, guiLeft + 18, guiTop + 7 + h, 0xFFDD2222);
        }
        if (container.tile instanceof TileLaser && container.values.length > 0) {
            int filled = (int) ((long) container.values[0] * 38 / Math.max(1, DeepResonanceConfig.laserLiquidMaximum));
            drawRect(guiLeft + 153, guiTop + 7 + 38 - filled, guiLeft + 172, guiTop + 45, 0xFF8844CC);
        }
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        TileDRInventory tile = container.tile;
        if (tile instanceof TileSmelter || tile instanceof TileCrystalizer) {
            fontRendererObj.drawString(container.values[0] + "%", 58, 47, 0x404040);
        } else if (tile instanceof TileValve) {
            for (int i = 0; i < 4; i++) {
                String name = StatCollector.translateToLocal("riftflux.deepresonance.valve." + VALVE_KEYS[i]);
                fontRendererObj.drawString(name + ": " + container.values[i], 8, 7 + i * 12, 0x404040);
            }
            fontRendererObj.drawString(StatCollector.translateToLocal("riftflux.deepresonance.valve.redstone." + container.values[4]),
                    8, 56, 0x404040);
        } else if (tile instanceof TileLaser) {
            LaserCatalysts.Bonus bonus = LaserCatalysts.get(tile.getStackInSlot(TileLaser.SLOT_CATALYST));
            if (bonus != null) {
                fontRendererObj.drawString(bonusLine("purity", bonus.purity), 42, 12, 0x404040);
                fontRendererObj.drawString(bonusLine("strength", bonus.strength), 42, 30, 0x404040);
                fontRendererObj.drawString(bonusLine("efficiency", bonus.efficiency), 42, 48, 0x404040);
            }
        }
    }

    private static String bonusLine(String key, LaserCatalysts.Modifier modifier) {
        return StatCollector.translateToLocalFormatted("riftflux.deepresonance.laser." + key,
                (modifier.bonus > 0 ? "+" : "") + (int) modifier.bonus, (int) modifier.limit);
    }
}
