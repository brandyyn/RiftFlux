package com.voidsrift.riftflux.battlegear;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.baubles.BaublesAlwaysVisibleOverlay;
import com.voidsrift.riftflux.mixin.accessor.GuiContainerAccessor;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.inventory.Slot;
import org.lwjgl.opengl.GL11;

import java.util.List;

/** Draws the configurable light-red wash behind Battlegear's side slots. */
public final class BattlegearSlotBackgroundRenderer {
    private BattlegearSlotBackgroundRenderer() {
    }

    public static void draw(GuiContainer gui) {
        if (!ModConfig.battlegearSlotsBackgroundEnabled
                || BaublesAlwaysVisibleOverlay.isNeiRecipeGuiActive()
                || gui == null
                || (!(gui instanceof GuiInventory)
                && !(gui instanceof GuiContainerCreative)
                && !ModConfig.battlegearSlotsAlwaysVisible)
                || gui.inventorySlots == null
                || gui.inventorySlots.inventorySlots == null) {
            return;
        }

        GuiContainerAccessor accessor = (GuiContainerAccessor) (Object) gui;
        int color = getBackgroundColor();
        List slots = gui.inventorySlots.inventorySlots;
        for (Object value : slots) {
            if (!(value instanceof Slot)) {
                continue;
            }
            Slot displayed = (Slot) value;
            boolean visible = BattlegearSlotHelper.isBattlegearSlot(displayed);
            if (gui instanceof GuiContainerCreative) {
                visible = CreativeBattlegearSlotResolver.resolve(displayed) != null;
            }
            if (!visible) {
                continue;
            }
            int left = accessor.getGuiLeft() + displayed.xDisplayPosition;
            int top = accessor.getGuiTop() + displayed.yDisplayPosition;
            drawSlotBackgroundAt(left, top, color);
        }
    }

    public static void drawSlotBackgroundAt(int left, int top) {
        if (ModConfig.battlegearSlotsBackgroundEnabled) {
            drawSlotBackgroundAt(left, top, getBackgroundColor());
        }
    }

    private static void drawSlotBackgroundAt(int left, int top, int color) {
        Gui.drawRect(left - 1, top - 1, left + 17, top + 17, color);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static int getBackgroundColor() {
        int alpha = Math.round(clamp(ModConfig.battlegearSlotsBackgroundOpacity, 0, 100)
                * 255.0F / 100.0F);
        int red = clamp(ModConfig.battlegearSlotsBackgroundRed, 0, 255);
        int green = clamp(ModConfig.battlegearSlotsBackgroundGreen, 0, 255);
        int blue = clamp(ModConfig.battlegearSlotsBackgroundBlue, 0, 255);
        return alpha << 24 | red << 16 | green << 8 | blue;
    }

    private static int clamp(int value, int minimum, int maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
