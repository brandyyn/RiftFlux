package com.voidsrift.riftflux.bundles.client;

import codechicken.lib.gui.GuiDraw;
import codechicken.nei.guihook.GuiContainerManager;
import codechicken.nei.guihook.IContainerTooltipHandler;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.bundles.BundleContents;
import com.voidsrift.riftflux.bundles.ItemBundle;
import java.awt.Dimension;
import java.util.List;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/** NEI tooltip line drawing a bundle's contents as a slot grid, newest stack highlighted, as in later versions. */
public final class BundleTooltipLines implements IContainerTooltipHandler {
    private static final ResourceLocation TEXTURE = new ResourceLocation("riftflux", "textures/gui/container/bundle.png");
    private static final Grid GRID = new Grid();

    public static void register() {
        GuiContainerManager.addTooltipHandler(new BundleTooltipLines());
    }

    @Override
    public List<String> handleTooltip(GuiContainer gui, int mouseX, int mouseY, List<String> tooltip) {
        return tooltip;
    }

    @Override
    public List<String> handleItemDisplayName(GuiContainer gui, ItemStack stack, List<String> tooltip) {
        return tooltip;
    }

    @Override
    public List<String> handleItemTooltip(GuiContainer gui, ItemStack stack, int mouseX, int mouseY, List<String> tooltip) {
        if (stack != null && stack.getItem() instanceof ItemBundle && !tooltip.isEmpty()) {
            // One shared grid: only one tooltip is drawn at a time, and it reads the bundle's cached contents.
            GRID.set(BundleContents.stacks(stack), BundleContents.occupancy(stack));
            tooltip.add(1, GuiDraw.TOOLTIP_HANDLER + GuiDraw.getTipLineId(GRID));
        }
        return tooltip;
    }

    private static final class Grid implements GuiDraw.ITooltipLineHandler {
        private List<ItemStack> stacks;
        private int occupancy;

        void set(List<ItemStack> stacks, int occupancy) {
            this.stacks = stacks;
            this.occupancy = occupancy;
        }

        private int slotHeight() {
            return ModConfig.bundleCompactTooltip ? 18 : 20;
        }

        private int columns() {
            return Math.max(2, (int) Math.ceil(Math.sqrt(this.stacks.size() + 1.0D)));
        }

        private int rows() {
            return (int) Math.ceil((this.stacks.size() + 1.0D) / this.columns());
        }

        @Override
        public Dimension getSize() {
            return new Dimension(this.columns() * 18 + 2, this.rows() * this.slotHeight() + 2 + 4 + (ModConfig.bundleCompactTooltip ? 1 : 0));
        }

        @Override
        public void draw(int x, int y) {
            int columns = this.columns();
            int rows = this.rows();
            int slotHeight = this.slotHeight();
            boolean full = this.occupancy >= BundleContents.CAPACITY;
            GL11.glEnable(GL12.GL_RESCALE_NORMAL);
            RenderHelper.enableGUIStandardItemLighting();
            GuiContainerManager.enable2DRender();
            int index = 0;
            for (int row = 0; row < rows; ++row) {
                for (int column = 0; column < columns; ++column) {
                    this.drawSlot(x + column * 18 + 1, y + row * slotHeight + 1, index++, full, slotHeight);
                }
            }
            this.drawOutline(x, y, columns, rows, slotHeight);
            GL11.glDisable(GL12.GL_RESCALE_NORMAL);
            RenderHelper.disableStandardItemLighting();
        }

        private void drawSlot(int x, int y, int index, boolean full, int slotHeight) {
            if (index >= this.stacks.size()) {
                sprite(x, y, 0, full ? 40 : 0, 18, slotHeight);
                return;
            }
            sprite(x, y, 0, 0, 18, slotHeight);
            GuiContainerManager.drawItems.zLevel += 250.0F;
            GuiContainerManager.drawItem(x + 1, y + 1, this.stacks.get(index));
            GuiContainerManager.drawItems.zLevel -= 250.0F;
            if (index == 0) {
                GuiDraw.drawRect(x + 1, y + 1, 16, 16, 0x80FFFFFF);
            }
        }

        private void drawOutline(int x, int y, int columns, int rows, int slotHeight) {
            int bottom = y + rows * slotHeight + (ModConfig.bundleCompactTooltip ? 1 : 0);
            int right = x + columns * 18 + 1;
            sprite(x, y, 0, slotHeight, 1, 1);
            sprite(right, y, 0, slotHeight, 1, 1);
            for (int column = 0; column < columns; ++column) {
                sprite(x + 1 + column * 18, y, 0, slotHeight, 18, 1);
                sprite(x + 1 + column * 18, bottom, 0, 60, 18, 1);
            }
            for (int row = 0; row < rows; ++row) {
                sprite(x, y + row * slotHeight + 1, 0, 18, 1, slotHeight);
                sprite(right, y + row * slotHeight + 1, 0, 18, 1, slotHeight);
            }
            sprite(x, bottom, 0, 60, 1, 1);
            sprite(right, bottom, 0, 60, 1, 1);
        }

        private static void sprite(int x, int y, int u, int v, int width, int height) {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GuiDraw.changeTexture(TEXTURE);
            GuiDraw.drawTexturedModalRect(x, y, u, v, width, height);
        }
    }
}
