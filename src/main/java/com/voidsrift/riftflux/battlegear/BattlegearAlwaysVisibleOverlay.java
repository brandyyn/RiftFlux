package com.voidsrift.riftflux.battlegear;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.baubles.BaublesAlwaysVisibleOverlay;
import com.voidsrift.riftflux.baubles.BaublesInventoryLayout;
import com.voidsrift.riftflux.client.GlTextureStateCompat;
import mods.battlegear2.Battlegear;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

/** Draws Battlegear's canonical weapon slots over other container screens. */
public final class BattlegearAlwaysVisibleOverlay {
    private static final int SLOT_COUNT = 6;

    private BattlegearAlwaysVisibleOverlay() {
    }

    public static boolean shouldDraw(GuiContainer gui) {
        if (!ModConfig.battlegearSlotsInInventoryEnabled
                || !ModConfig.battlegearSlotsAlwaysVisible
                || gui == null
                || gui instanceof GuiInventory
                || BaublesAlwaysVisibleOverlay.isNeiRecipeGuiActive()
                || !BaublesAlwaysVisibleOverlay.showsPlayerInventory(gui)
                || BaublesAlwaysVisibleOverlay.coversOverlayArea(gui)) {
            return false;
        }
        return !hasDisplayedSlotsAtLayout(gui);
    }

    public static void draw(GuiContainer gui) {
        if (!shouldDraw(gui)) {
            return;
        }

        Minecraft minecraft = Minecraft.getMinecraft();
        EntityPlayer player = minecraft == null ? null : minecraft.thePlayer;
        int slotCount = BaublesInventoryLayout.getSlotCount();
        if (player == null || slotCount <= 0) {
            return;
        }

        RenderItem itemRenderer = RenderItem.getInstance();
        TextureManager textureManager = minecraft.getTextureManager();
        float previousItemZ = itemRenderer.zLevel;
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GlTextureStateCompat.clientActiveTexture();
        int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT
                | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_TEXTURE_BIT
                | GL11.GL_DEPTH_BUFFER_BIT);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        try {
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            itemRenderer.zLevel = 300.0F;

            for (int order = 0; order < SLOT_COUNT; order++) {
                int left = BattlegearInventoryLayout.getSlotXOnScreen(
                        gui.width, order, slotCount);
                int top = BattlegearInventoryLayout.getSlotYOnScreen(
                        gui.width, gui.height, order, slotCount);
                BattlegearSlotBackgroundRenderer.drawSlotBackgroundAt(left, top);

                IIcon background = null;
                if (Battlegear.proxy != null) {
                    background = Battlegear.proxy.getSlotIcon(order < 3 ? 0 : 1);
                }
                if (background != null) {
                    textureManager.bindTexture(TextureMap.locationItemsTexture);
                    GL11.glEnable(GL11.GL_TEXTURE_2D);
                    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                    gui.drawTexturedModelRectFromIcon(left, top, background, 16, 16);
                }

                ItemStack stack = player.inventory.getStackInSlot(
                        BattlegearInventoryBridge.getInventoryIndexForOrder(order));
                if (stack != null) {
                    GL11.glEnable(GL11.GL_TEXTURE_2D);
                    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                    RenderHelper.enableGUIStandardItemLighting();
                    itemRenderer.renderItemAndEffectIntoGUI(
                            minecraft.fontRenderer,
                            textureManager,
                            stack,
                            left,
                            top
                    );
                    itemRenderer.renderItemOverlayIntoGUI(
                            minecraft.fontRenderer,
                            textureManager,
                            stack,
                            left,
                            top,
                            null
                    );
                }
            }
        } finally {
            RenderHelper.disableStandardItemLighting();
            itemRenderer.zLevel = previousItemZ;
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousDefaultTexture);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousActiveTextureBinding);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
            GL11.glMatrixMode(previousMatrixMode);
        }
    }

    private static boolean hasDisplayedSlotsAtLayout(GuiContainer gui) {
        if (gui.inventorySlots == null || gui.inventorySlots.inventorySlots == null) {
            return false;
        }
        int slotCount = BaublesInventoryLayout.getSlotCount();
        if (slotCount <= 0) {
            return false;
        }
        int expected = 0;
        for (Object value : gui.inventorySlots.inventorySlots) {
            if (!(value instanceof Slot)) {
                continue;
            }
            Slot displayed = (Slot) value;
            Slot source = displayed;
            if (gui instanceof GuiContainerCreative) {
                source = CreativeBattlegearSlotResolver.resolve(displayed);
            }
            if (!BattlegearSlotHelper.isBattlegearSlot(source)) {
                continue;
            }
            int order = BattlegearSlotHelper.getOrder(source);
            int expectedX = BattlegearInventoryLayout.getSlotXOnScreen(
                    gui.width, order, slotCount);
            int expectedY = BattlegearInventoryLayout.getSlotYOnScreen(
                    gui.width, gui.height, order, slotCount);
            com.voidsrift.riftflux.mixin.accessor.GuiContainerAccessor accessor =
                    (com.voidsrift.riftflux.mixin.accessor.GuiContainerAccessor) (Object) gui;
            if (accessor.getGuiLeft() + displayed.xDisplayPosition == expectedX
                    && accessor.getGuiTop() + displayed.yDisplayPosition == expectedY) {
                expected++;
            }
        }
        return expected == SLOT_COUNT;
    }

}
