package com.voidsrift.riftflux.baubles;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.mixin.accessor.GuiContainerAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import org.lwjgl.opengl.GL11;

import java.util.List;

/** Draws the optional color wash behind the Baubles slots shown in player inventory screens. */
public final class BaublesSlotBackgroundRenderer {
    private BaublesSlotBackgroundRenderer() {
    }

    public static void draw(GuiContainer gui) {
        if (!ModConfig.baublesSlotsBackgroundEnabled
                || gui == null
                || gui.inventorySlots == null
                || gui.inventorySlots.inventorySlots == null) {
            return;
        }

        int color = getBackgroundColor();
        GuiContainerAccessor accessor = (GuiContainerAccessor) (Object) gui;
        if (gui instanceof GuiContainerCreative) {
            drawCreativeBackgrounds(gui, accessor, color);
        } else {
            drawVisibleBackgrounds(gui.inventorySlots.inventorySlots, accessor, color);
        }
    }

    private static void drawVisibleBackgrounds(List slots, GuiContainerAccessor accessor, int color) {
        for (Object value : slots) {
            if (!(value instanceof RiftFluxBaubleSlot)) {
                continue;
            }
            drawSlotBackground((Slot) value, accessor, color);
        }
    }

    private static void drawCreativeBackgrounds(
            GuiContainer gui,
            GuiContainerAccessor accessor,
            int color
    ) {
        Minecraft minecraft = Minecraft.getMinecraft();
        EntityPlayer player = minecraft.thePlayer;
        if (player == null) {
            return;
        }

        List creativeSlots = gui.inventorySlots.inventorySlots;
        for (int displayedIndex = 0; displayedIndex < creativeSlots.size(); displayedIndex++) {
            Object value = creativeSlots.get(displayedIndex);
            if (!(value instanceof Slot)) {
                continue;
            }
            Slot displayed = (Slot) value;
            if (displayed instanceof RiftFluxBaubleSlot) {
                drawSlotBackground(displayed, accessor, color);
                continue;
            }
            if (displayedIndex >= player.inventoryContainer.inventorySlots.size()) {
                continue;
            }
            Object source = player.inventoryContainer.inventorySlots.get(displayedIndex);
            if (source instanceof RiftFluxBaubleSlot) {
                drawSlotBackground(displayed, accessor, color);
            }
        }
    }

    private static void drawSlotBackground(Slot slot, GuiContainerAccessor accessor, int color) {
        int left = accessor.getGuiLeft() + slot.xDisplayPosition;
        int top = accessor.getGuiTop() + slot.yDisplayPosition;
        drawSlotBackgroundAt(left, top, color);
    }

    /** Draws one centered 18x18 footprint for an overlay slot at screen coordinates. */
    public static void drawSlotBackgroundAt(int left, int top) {
        if (!ModConfig.baublesSlotsBackgroundEnabled) {
            return;
        }
        drawSlotBackgroundAt(left, top, getBackgroundColor());
    }

    private static void drawSlotBackgroundAt(int left, int top, int color) {
        // Slot icons are 16x16, while Baubles' slot footprint is 18x18.
        // Expand one pixel on every side so the background stays centered on
        // the icon and exactly fills the 18-pixel slot pitch.
        Gui.drawRect(left - 1, top - 1, left + 17, top + 17, color);
        // Gui.drawRect leaves the requested tint in GL's current color. Reset
        // it before item/slot textures render, otherwise the next icon inherits
        // the translucent turquoise background color (especially in containers
        // where the overlay is drawn after the normal GUI pass).
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public static int getBackgroundColor() {
        int alpha = Math.round(clamp(ModConfig.baublesSlotsBackgroundOpacity, 0, 100) * 255.0F / 100.0F);
        int red = clamp(ModConfig.baublesSlotsBackgroundRed, 0, 255);
        int green = clamp(ModConfig.baublesSlotsBackgroundGreen, 0, 255);
        int blue = clamp(ModConfig.baublesSlotsBackgroundBlue, 0, 255);
        return alpha << 24 | red << 16 | green << 8 | blue;
    }

    private static int clamp(int value, int minimum, int maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}
