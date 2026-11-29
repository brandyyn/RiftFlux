package com.voidsrift.riftflux.baubles;

import baubles.api.expanded.BaubleExpandedSlots;
import baubles.common.Baubles;
import baubles.common.ItemDebugger;
import baubles.common.container.InventoryBaubles;
import baubles.common.lib.PlayerHandler;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.client.GlTextureStateCompat;
import com.voidsrift.riftflux.mixin.accessor.GuiContainerAccessor;
import com.voidsrift.riftflux.mixin.accessor.GuiScreenAccessor;
import cpw.mods.fml.common.Loader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

import java.lang.ref.WeakReference;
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
        if (!com.voidsrift.riftflux.util.ModPresence.isLoaded("NotEnoughItems")) {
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
        // Only containers that expose the player's own inventory get the
        // overlay, and never ones that already host real Baubles slots.
        refreshSlotScan(gui);
        if (scanHasBaubleSlot || !scanShowsPlayerInventory || coversOverlayArea(gui)) {
            return false;
        }
        return neiRecipeGuiClass == null || !neiRecipeGuiClass.isAssignableFrom(gui.getClass());
    }

    /**
     * True when the container exposes slots of the player's own inventory.
     * Always-visible equipment overlays belong beside the player inventory
     * only, not on map/terminal screens that merely extend GuiContainer.
     */
    public static boolean showsPlayerInventory(GuiContainer gui) {
        refreshSlotScan(gui);
        return scanShowsPlayerInventory;
    }

    /**
     * Whether equipment slots (real or overlay) belong on this screen: the
     * player inventory screen always, other containers only when they show
     * the player's inventory and leave the screen-anchored slot row free.
     * Also gates the real-slot installs in the GuiContainer mixins, so
     * full-window screens such as Matter Overdrive's starmap get neither.
     */
    public static boolean fitsBesideGui(GuiContainer gui) {
        return gui instanceof GuiInventory
                || (showsPlayerInventory(gui) && !coversOverlayArea(gui));
    }

    // Slot-scan results for the screen being drawn. Overlays query them
    // several times per frame; they only change when the screen, its slot
    // list, or the Baubles slot layout changes. Weak so a closed screen is
    // never retained.
    private static WeakReference<GuiContainer> scanGui = new WeakReference<GuiContainer>(null);
    private static int scanSlotListSize = -1;
    private static int scanLayoutVersion = -1;
    private static boolean scanHasBaubleSlot;
    private static boolean scanShowsPlayerInventory;

    private static void refreshSlotScan(GuiContainer gui) {
        List slots = gui.inventorySlots == null ? null : gui.inventorySlots.inventorySlots;
        int size = slots == null ? -1 : slots.size();
        int layoutVersion = BaublesInventoryLayout.getSlotLayoutVersion();
        if (scanGui.get() == gui && scanSlotListSize == size
                && scanLayoutVersion == layoutVersion) {
            return;
        }
        boolean hasBaubleSlot = false;
        boolean showsPlayerInventory = false;
        if (slots != null) {
            for (Object value : slots) {
                if (value instanceof RiftFluxBaubleSlot) {
                    hasBaubleSlot = true;
                    break;
                }
                if (!showsPlayerInventory && value instanceof Slot
                        && ((Slot) value).inventory instanceof InventoryPlayer) {
                    showsPlayerInventory = true;
                }
            }
        }
        scanGui = new WeakReference<GuiContainer>(gui);
        scanSlotListSize = size;
        scanLayoutVersion = layoutVersion;
        scanHasBaubleSlot = hasBaubleSlot;
        scanShowsPlayerInventory = showsPlayerInventory;
    }

    /**
     * True when the GUI's own panel extends into the screen-anchored overlay
     * row. Full-window screens (Matter Overdrive's starmap sets xSize/ySize
     * to the screen size) still contain player slots, but have no free space
     * below the panel, so the overlay would draw on top of their content.
     */
    public static boolean coversOverlayArea(GuiContainer gui) {
        int slotCount = BaublesInventoryLayout.getSlotCount();
        if (slotCount <= 0) {
            return false;
        }
        GuiContainerAccessor accessor = (GuiContainerAccessor) (Object) gui;
        int overlayTop = BaublesInventoryLayout.getSlotYOnScreen(gui.width, gui.height, 0, slotCount);
        return accessor.getGuiTop() + accessor.getYSize() > overlayTop;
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

                int left = BaublesInventoryLayout.getSlotXOnScreen(gui.width, order, slotCount);
                int top = BaublesInventoryLayout.getSlotYOnScreen(
                        gui.width, gui.height, order, slotCount);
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
        for (int order = 0; order < slotCount; ++order) {
            int left = BaublesInventoryLayout.getSlotXOnScreen(gui.width, order, slotCount);
            int top = BaublesInventoryLayout.getSlotYOnScreen(
                    gui.width, gui.height, order, slotCount);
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
