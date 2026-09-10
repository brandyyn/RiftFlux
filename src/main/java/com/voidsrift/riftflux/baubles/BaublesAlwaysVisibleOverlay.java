package com.voidsrift.riftflux.baubles;

import baubles.api.expanded.BaubleExpandedSlots;
import baubles.common.Baubles;
import baubles.common.ItemDebugger;
import baubles.common.container.InventoryBaubles;
import baubles.common.lib.PlayerHandler;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.mixin.accessor.GuiScreenAccessor;
import cpw.mods.fml.common.Loader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

/** Draws the canonical Baubles slots over non-inventory container screens. */
public final class BaublesAlwaysVisibleOverlay {
    private static final String NEI_RECIPE_GUI = "codechicken.nei.recipe.GuiRecipe";
    private static Class<?> neiRecipeGuiClass;
    private static boolean initialized;

    private BaublesAlwaysVisibleOverlay() {
    }

    /** Resolves optional NEI class once, avoiding a hard runtime dependency. */
    public static void bootstrap() {
        if (initialized) {
            return;
        }
        initialized = true;
        if (!Loader.isModLoaded("NotEnoughItems")) {
            return;
        }
        try {
            neiRecipeGuiClass = Class.forName(NEI_RECIPE_GUI);
        } catch (ClassNotFoundException ignored) {
            // NEI can be present without its recipe GUI in a stripped client.
        }
    }

    public static boolean shouldDraw(GuiContainer gui) {
        if (!ModConfig.baublesSlotsInInventoryEnabled
                || !ModConfig.baublesSlotsAlwaysVisible
                || gui == null
                || gui instanceof GuiInventory
                || gui instanceof GuiContainerCreative) {
            return false;
        }
        // NEI recipe screens render their previous GUI underneath the recipe
        // panel.  Suppress this overlay while that screen is active, or the
        // inventory's Baubles slots remain visible behind usage/recipe views.
        Minecraft minecraft = Minecraft.getMinecraft();
        bootstrap();
        if (isNeiRecipeGuiActive(minecraft)) {
            return false;
        }
        if (gui.inventorySlots != null && gui.inventorySlots.inventorySlots != null) {
            for (Object value : gui.inventorySlots.inventorySlots) {
                if (value instanceof RiftFluxBaubleSlot) {
                    return false;
                }
            }
        }
        return neiRecipeGuiClass == null || !neiRecipeGuiClass.isAssignableFrom(gui.getClass());
    }

    /** True while NEI is rendering a usage/recipe screen over another GUI. */
    public static boolean isNeiRecipeGuiActive() {
        return isNeiRecipeGuiActive(Minecraft.getMinecraft());
    }

    private static boolean isNeiRecipeGuiActive(Minecraft minecraft) {
        bootstrap();
        return minecraft != null && isNeiRecipeGui(minecraft.currentScreen);
    }

    private static boolean isNeiRecipeGui(GuiScreen screen) {
        return screen != null
                && neiRecipeGuiClass != null
                && neiRecipeGuiClass.isAssignableFrom(screen.getClass());
    }

    public static void draw(GuiContainer gui) {
        if (!shouldDraw(gui)) {
            return;
        }

        Minecraft minecraft = Minecraft.getMinecraft();
        EntityPlayer player = minecraft.thePlayer;
        if (player == null) {
            return;
        }
        InventoryBaubles baubles = PlayerHandler.getPlayerBaubles(player);
        int slotCount = BaublesInventoryLayout.getSlotCount();
        if (baubles == null || slotCount <= 0) {
            return;
        }

        int gridTop = BaublesInventoryLayout.getGridTopOnScreen(gui.height, slotCount);
        int rowOffset = BaublesInventoryLayout.getRowOffset(slotCount);
        int centerOffset = (gui.width - 176) / 2;
        RenderItem itemRenderer = RenderItem.getInstance();
        TextureManager textureManager = minecraft.getTextureManager();
        float previousItemZ = itemRenderer.zLevel;
        GL11.glPushMatrix();
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT
                | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_TEXTURE_BIT
                | GL11.GL_DEPTH_BUFFER_BIT);
        try {
            // Gui.drawRect (used by the slot wash) deliberately disables
            // textures and leaves its colour in GL state.  A chest GUI also
            // leaves its own texture bound here, so the Baubles empty-slot
            // icon would otherwise be invisible or tinted by the chest.
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glEnable(GL11.GL_TEXTURE_2D);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            itemRenderer.zLevel = 300.0F;
            for (int order = 0; order < slotCount; ++order) {
                int baubleIndex = BaublesInventoryLayout.getSlotIndexAtOrder(order);
                String slotType = BaubleExpandedSlots.getSlotType(baubleIndex);
                if (slotType == null || slotType.isEmpty()) {
                    continue;
                }

                int left = centerOffset + BaublesInventoryLayout.getSlotX(order, slotCount);
                int top = gridTop
                        + (rowOffset + order / BaublesInventoryLayout.getColumns(slotCount)) * 18;
                BaublesSlotBackgroundRenderer.drawSlotBackgroundAt(left, top);

                IIcon background = getBackgroundIcon(slotType);
                if (background != null) {
                    textureManager.bindTexture(TextureMap.locationItemsTexture);
                    GL11.glEnable(GL11.GL_TEXTURE_2D);
                    GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                    gui.drawTexturedModelRectFromIcon(left, top, background, 16, 16);
                }

                ItemStack stack = baubles.getStackInSlot(baubleIndex);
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
            GL11.glPopAttrib();
            GL11.glPopMatrix();
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static boolean drawTooltip(GuiContainer gui, int mouseX, int mouseY) {
        if (!shouldDraw(gui)) {
            return false;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        EntityPlayer player = minecraft.thePlayer;
        if (player == null) {
            return false;
        }
        InventoryBaubles baubles = PlayerHandler.getPlayerBaubles(player);
        if (baubles == null) {
            return false;
        }

        int slotCount = BaublesInventoryLayout.getSlotCount();
        int gridTop = BaublesInventoryLayout.getGridTopOnScreen(gui.height, slotCount);
        int rowOffset = BaublesInventoryLayout.getRowOffset(slotCount);
        int centerOffset = (gui.width - 176) / 2;
        for (int order = 0; order < slotCount; ++order) {
            int left = centerOffset + BaublesInventoryLayout.getSlotX(order, slotCount);
            int top = gridTop
                    + (rowOffset + order / BaublesInventoryLayout.getColumns(slotCount)) * 18;
            if (mouseX < left - 1 || mouseX >= left + 17
                    || mouseY < top - 1 || mouseY >= top + 17) {
                continue;
            }

            int baubleIndex = BaublesInventoryLayout.getSlotIndexAtOrder(order);
            ItemStack equipped = baubles.getStackInSlot(baubleIndex);
            if (equipped != null && equipped.stackSize > 0) {
                return false;
            }

            String slotType = BaubleExpandedSlots.getSlotType(baubleIndex);
            if (slotType == null || slotType.isEmpty()) {
                return false;
            }
            List<String> lines = new ArrayList<String>(1);
            lines.add(BaubleSlotDisplayNames.getLocalizedName(slotType));
            ((GuiScreenAccessor) (Object) gui).callDrawHoveringText(lines, mouseX, mouseY);
            return true;
        }
        return false;
    }

    private static IIcon getBackgroundIcon(String slotType) {
        if (!(Baubles.itemDebugger instanceof ItemDebugger)) {
            return null;
        }
        return ((ItemDebugger) Baubles.itemDebugger).getBackgroundIconForSlotType(slotType);
    }
}
