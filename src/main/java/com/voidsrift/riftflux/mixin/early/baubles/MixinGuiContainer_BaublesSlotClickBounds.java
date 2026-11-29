package com.voidsrift.riftflux.mixin.early.baubles;

import baubles.common.container.SlotBauble;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.baubles.BaublesSlotBackgroundRenderer;
import baubles.common.container.InventoryBaubles;
import com.voidsrift.riftflux.baubles.BaubleDuplicateRule;
import com.voidsrift.riftflux.baubles.BaublesAlwaysVisibleOverlay;
import com.voidsrift.riftflux.baubles.BaublesInventoryBridge;
import com.voidsrift.riftflux.baubles.BaublesInventoryLayout;
import com.voidsrift.riftflux.baubles.BaubleSlotDisplayNames;
import com.voidsrift.riftflux.baubles.CreativeBaubleSlotResolver;
import com.voidsrift.riftflux.baubles.RiftFluxBaubleSlot;
import com.voidsrift.riftflux.client.CreativeInventoryClickBridge;
import com.voidsrift.riftflux.client.GlTextureStateCompat;
import com.voidsrift.riftflux.mixin.accessor.GuiContainerAccessor;
import com.voidsrift.riftflux.mixin.accessor.GuiScreenAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

import java.util.ArrayList;
import java.util.List;

/** Keeps vanilla GuiContainer from treating the below-panel Baubles slots as outside clicks. */
@Mixin(GuiContainer.class)
public abstract class MixinGuiContainer_BaublesSlotClickBounds {
    @Unique
    private boolean rf$baublePointer;
    @Unique
    private int rf$baubleMouseButton;
    @Unique
    private boolean rf$baubleClickHandled;
    @Unique
    private Container rf$baubleAttachedContainer;
    @Unique
    private int rf$baubleAttachedLayoutVersion = Integer.MIN_VALUE;
    @Unique
    private boolean rf$slotRenderStatePushed;
    @Unique
    private int rf$slotActiveTexture;
    @Unique
    private int rf$slotClientActiveTexture;
    @Unique
    private int rf$slotTextureBinding;

    @Inject(method = "initGui", at = @At("RETURN"))
    private void rf$attachBaubleSlotsToContainer(CallbackInfo ci) {
        GuiContainer gui = (GuiContainer) (Object) this;
        if (gui instanceof GuiContainerCreative || gui.inventorySlots == null
                || !BaublesAlwaysVisibleOverlay.fitsBesideGui(gui)) {
            return;
        }
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player != null) {
            BaublesInventoryBridge.install(gui.inventorySlots, player);
            rf$baubleAttachedContainer = gui.inventorySlots;
            rf$baubleAttachedLayoutVersion = BaublesInventoryLayout.getSlotLayoutVersion();
            rf$layoutAttachedBaubleSlots(gui);
        }
    }

    @Inject(method = "drawScreen(IIF)V", at = @At("HEAD"))
    private void rf$layoutAttachedBaubleSlotsBeforeDraw(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        GuiContainer gui = (GuiContainer) (Object) this;
        if (!(gui instanceof GuiContainerCreative)) {
            EntityPlayer player = Minecraft.getMinecraft().thePlayer;
            if (player != null && gui.inventorySlots != null) {
                int layoutVersion = BaublesInventoryLayout.getSlotLayoutVersion();
                if ((rf$baubleAttachedContainer != gui.inventorySlots
                        || rf$baubleAttachedLayoutVersion != layoutVersion)
                        && BaublesAlwaysVisibleOverlay.fitsBesideGui(gui)) {
                    BaublesInventoryBridge.install(gui.inventorySlots, player);
                    rf$baubleAttachedContainer = gui.inventorySlots;
                    rf$baubleAttachedLayoutVersion = layoutVersion;
                    rf$layoutAttachedBaubleSlots(gui);
                }
            }
        }
    }

    /**
     * Item renderers are mod-provided code and some leave a tint, texture, or
     * blend state behind. Vanilla draws every slot in sequence, so isolate each
     * slot or one equipped Bauble can tint all following empty-slot icons.
     */
    @Inject(method = "func_146977_a", at = @At("HEAD"), cancellable = true)
    private void rf$beginSlotRender(Slot slot, CallbackInfo ci) {
        rf$slotRenderStatePushed = false;
        boolean baubleSlot = slot instanceof RiftFluxBaubleSlot
                || CreativeBaubleSlotResolver.resolve(slot) != null;
        if (!baubleSlot) {
            // Vanilla and NEI slots must retain their normal render path.  In
            // particular, do not wrap every inventory slot in a GL attribute
            // stack: third-party item renderers and NEI keep texture-manager
            // state for the following slots.
            return;
        }
        if (BaublesAlwaysVisibleOverlay.isNeiRecipeGuiActive()) {
            // NEI draws the previous inventory underneath its recipe window.
            // Skip Baubles slots in that nested draw, without suppressing the
            // inventory background itself.
            ci.cancel();
            return;
        }
        rf$slotActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        rf$slotClientActiveTexture = GlTextureStateCompat.clientActiveTexture();
        rf$slotTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT
                | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_TEXTURE_BIT
                | GL11.GL_DEPTH_BUFFER_BIT
                | GL11.GL_CURRENT_BIT);
        rf$slotRenderStatePushed = true;
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    @Inject(method = "func_146977_a", at = @At("RETURN"))
    private void rf$endSlotRender(Slot slot, CallbackInfo ci) {
        if (!rf$slotRenderStatePushed) {
            return;
        }
        rf$slotRenderStatePushed = false;
        GL11.glPopAttrib();
        GlTextureStateCompat.activate(rf$slotActiveTexture);
        GlTextureStateCompat.restore(rf$slotTextureBinding);
        GlTextureStateCompat.activateClient(rf$slotClientActiveTexture);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    @Inject(
            method = "drawScreen(IIF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/inventory/GuiContainer;drawGuiContainerBackgroundLayer(FII)V",
                    shift = At.Shift.AFTER
            )
    )
    private void rf$drawBaubleSlotBackground(
            int mouseX,
            int mouseY,
            float partialTicks,
            CallbackInfo ci
    ) {
        if (BaublesAlwaysVisibleOverlay.isNeiRecipeGuiActive()) {
            return;
        }
        BaublesSlotBackgroundRenderer.draw((GuiContainer) (Object) this);
    }

    @Inject(method = "drawScreen(IIF)V", at = @At("RETURN"))
    private void rf$drawBaubleSlotTooltip(
            int mouseX,
            int mouseY,
            float partialTicks,
            CallbackInfo ci
    ) {
        if (!ModConfig.baublesSlotsInInventoryEnabled) {
            return;
        }
        if (BaublesAlwaysVisibleOverlay.isNeiRecipeGuiActive()) {
            return;
        }

        GuiContainer gui = (GuiContainer) (Object) this;
        BaublesAlwaysVisibleOverlay.draw(gui);
        if (BaublesAlwaysVisibleOverlay.drawTooltip(gui, mouseX, mouseY)) {
            return;
        }
        RiftFluxBaubleSlot slot = rf$getDisplayedBaubleSlot(gui, mouseX, mouseY);
        if (slot == null) {
            return;
        }

        ItemStack equipped = slot.getStack();
        if (equipped != null && equipped.stackSize > 0) {
            return;
        }

        String slotType = slot.getRiftFluxSlotType();
        if (slotType == null || slotType.isEmpty()) {
            return;
        }

        List<String> lines = new ArrayList<String>(2);
        lines.add(BaubleSlotDisplayNames.getLocalizedName(slotType));

        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player != null) {
            ItemStack cursorStack = player.inventory.getItemStack();
            if (cursorStack != null && cursorStack.stackSize > 0) {
                if (BaubleDuplicateRule.isBlocked(
                        (InventoryBaubles) slot.inventory, slot.getBaubleIndex(), cursorStack)) {
                    lines.add(EnumChatFormatting.RED
                            + StatCollector.translateToLocal("tooltip.riftflux.baubles.alreadyEquipped")
                            + EnumChatFormatting.RESET);
                } else {
                    boolean fits = slot.isItemValid(cursorStack);
                    lines.add(StatCollector.translateToLocal(
                            fits ? "tooltip.fitsInSlot" : "tooltip.doesNotFitInSlot"));
                }
            }
        }

        ((GuiScreenAccessor) (Object) gui).callDrawHoveringText(lines, mouseX, mouseY);
    }

    @Inject(method = "mouseClicked(III)V", at = @At("HEAD"), cancellable = true)
    private void rf$rememberBaubleClick(int mouseX, int mouseY, int mouseButton, CallbackInfo ci) {
        rf$baubleClickHandled = false;
        rf$baublePointer = rf$isBaubleAt(mouseX, mouseY);
        rf$baubleMouseButton = mouseButton;
        if (!rf$baublePointer || !ModConfig.baublesSlotsInInventoryEnabled) {
            return;
        }
        GuiContainer gui = (GuiContainer) (Object) this;
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        RiftFluxBaubleSlot slot = rf$getDisplayedBaubleSlot(gui, mouseX, mouseY);
        if (player == null || slot == null || Minecraft.getMinecraft().playerController == null) {
            return;
        }
        int mode = (Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54))
                ? 1 : (mouseButton == 1 ? 1 : 0);
        if (gui instanceof GuiContainerCreative) {
            // Creative draws a separate ContainerCreative.  Its vanilla
            // handler indexes that fake container in most tabs and the
            // player's real container in the inventory tab.  Neither path
            // can safely use the displayed copy after Rift Flux appends its
            // slots.  Send one normal click against the canonical player
            // container instead; Baubles sync then updates every mirror.
            if (!rf$clickCreativeBauble(player, slot, mouseButton, mode)) {
                rf$baublePointer = false;
                return;
            }
        } else {
            Container target = gui.inventorySlots;
            if (target == null) {
                return;
            }
            int slotNumber = target.inventorySlots.indexOf(slot);
            if (slotNumber < 0) {
                return;
            }
            // A container can be rebuilt by another inventory integration.
            // Keep Slot's container index in sync before invoking vanilla's
            // click handler, rather than relying on stale index.
            slot.slotNumber = slotNumber;
            ((GuiContainerAccessor) (Object) gui).callHandleMouseClick(
                    slot, slotNumber, mouseButton, mode);
        }
        rf$baubleClickHandled = true;
        rf$baublePointer = false;
        ci.cancel();
    }

    @Inject(method = "mouseClicked(III)V", at = @At("RETURN"))
    private void rf$clearBaubleClick(CallbackInfo ci) {
        rf$baublePointer = false;
    }

    @Inject(method = "mouseMovedOrUp(III)V", at = @At("HEAD"), cancellable = true)
    private void rf$rememberBaubleRelease(int mouseX, int mouseY, int mouseButton, CallbackInfo ci) {
        if (rf$baubleClickHandled && mouseButton >= 0) {
            // The click was already sent from mouseClicked. Do not let the
            // release/drag state submit a second click and put the stack back.
            rf$baubleClickHandled = false;
            rf$baublePointer = false;
            ci.cancel();
            return;
        }
        rf$baublePointer = rf$isBaubleAt(mouseX, mouseY);
        if (mouseButton >= 0) {
            rf$baubleMouseButton = mouseButton;
        }
    }

    @Inject(method = "mouseMovedOrUp(III)V", at = @At("RETURN"))
    private void rf$clearBaubleRelease(CallbackInfo ci) {
        rf$baublePointer = false;
        rf$baubleClickHandled = false;
    }

    @ModifyVariable(
            method = "handleMouseClick",
            at = @At("HEAD"),
            argsOnly = true,
            index = 4
    )
    private int rf$useBaubleClickMode(int mode) {
        if (mode == 4 && rf$baublePointer) {
            return (rf$baubleMouseButton == 1
                    || Keyboard.isKeyDown(42)
                    || Keyboard.isKeyDown(54)) ? 1 : 0;
        }
        return mode;
    }

    @Unique
    private RiftFluxBaubleSlot rf$getHoveredBaubleSlot(GuiContainer gui, int mouseX, int mouseY) {
        GuiContainerAccessor accessor = (GuiContainerAccessor) (Object) gui;
        int guiLeft = accessor.getGuiLeft();
        int guiTop = accessor.getGuiTop();

        if (!(gui instanceof GuiContainerCreative)) {
            if (gui.inventorySlots == null || gui.inventorySlots.inventorySlots == null) {
                return null;
            }
            for (Object value : gui.inventorySlots.inventorySlots) {
                if (!(value instanceof RiftFluxBaubleSlot)) {
                    continue;
                }
                RiftFluxBaubleSlot slot = (RiftFluxBaubleSlot) value;
                if (rf$isInsideSlot(slot, guiLeft, guiTop, mouseX, mouseY)) {
                    return slot;
                }
            }
            return null;
        }

        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null || player.inventoryContainer == null
                || gui.inventorySlots == null || gui.inventorySlots.inventorySlots == null) {
            return null;
        }

        List creativeSlots = gui.inventorySlots.inventorySlots;
        for (int displayedIndex = 0; displayedIndex < creativeSlots.size(); displayedIndex++) {
            Object value = creativeSlots.get(displayedIndex);
            if (!(value instanceof Slot)) {
                continue;
            }
            Slot creativeSlot = (Slot) value;
            RiftFluxBaubleSlot sourceSlot = CreativeBaubleSlotResolver.resolve(creativeSlot);
            if (sourceSlot == null) {
                continue;
            }
            if (rf$isInsideSlot(creativeSlot, guiLeft, guiTop, mouseX, mouseY)) {
                return sourceSlot;
            }
        }
        return null;
    }

    /** Slot owned by displayed GUI container; Creative must not use source slot. */
    @Unique
    private RiftFluxBaubleSlot rf$getDisplayedBaubleSlot(GuiContainer gui, int mouseX, int mouseY) {
        GuiContainerAccessor accessor = (GuiContainerAccessor) (Object) gui;
        int guiLeft = accessor.getGuiLeft();
        int guiTop = accessor.getGuiTop();
        if (gui.inventorySlots == null || gui.inventorySlots.inventorySlots == null) {
            return null;
        }
        if (gui instanceof GuiContainerCreative) {
            List displayedSlots = gui.inventorySlots.inventorySlots;
            for (int displayedIndex = 0; displayedIndex < displayedSlots.size(); displayedIndex++) {
                Object value = displayedSlots.get(displayedIndex);
                if (!(value instanceof Slot)) {
                    continue;
                }
                Slot displayed = (Slot) value;
                RiftFluxBaubleSlot source = CreativeBaubleSlotResolver.resolve(displayed);
                if (source != null && rf$isInsideSlot(displayed, guiLeft, guiTop, mouseX, mouseY)) {
                    return source;
                }
            }
            return null;
        }
        for (Object value : gui.inventorySlots.inventorySlots) {
            if (!(value instanceof RiftFluxBaubleSlot)) {
                continue;
            }
            RiftFluxBaubleSlot slot = (RiftFluxBaubleSlot) value;
            if (rf$isInsideSlot(slot, guiLeft, guiTop, mouseX, mouseY)) {
                return slot;
            }
        }
        return null;
    }

    @Unique
    private boolean rf$isInsideSlot(Slot slot, int guiLeft, int guiTop, int mouseX, int mouseY) {
        int left = guiLeft + slot.xDisplayPosition;
        int top = guiTop + slot.yDisplayPosition;
        return mouseX >= left && mouseX < left + 16
                && mouseY >= top && mouseY < top + 16;
    }

    @Unique
    private boolean rf$isBaubleAt(int mouseX, int mouseY) {
        if (!ModConfig.baublesSlotsInInventoryEnabled) {
            return false;
        }
        GuiContainer gui = (GuiContainer) (Object) this;
        if (gui.inventorySlots == null || gui.inventorySlots.inventorySlots == null) {
            return false;
        }
        GuiContainerAccessor accessor = (GuiContainerAccessor) (Object) gui;
        int guiLeft = accessor.getGuiLeft();
        int guiTop = accessor.getGuiTop();
        for (Object value : gui.inventorySlots.inventorySlots) {
            if (!(value instanceof SlotBauble)) {
                continue;
            }
            Slot slot = (Slot) value;
            int left = guiLeft + slot.xDisplayPosition;
            int top = guiTop + slot.yDisplayPosition;
            if (mouseX >= left - 1 && mouseX < left + 17
                    && mouseY >= top - 1 && mouseY < top + 17) {
                return true;
            }
        }
        if (gui instanceof GuiContainerCreative) {
            return rf$isCreativeBaubleAt(gui, guiLeft, guiTop, mouseX, mouseY);
        }
        return false;
    }

    @Unique
    private boolean rf$isCreativeBaubleAt(GuiContainer gui, int guiLeft, int guiTop, int mouseX, int mouseY) {
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null || player.inventoryContainer == null) {
            return false;
        }
        List creativeSlots = gui.inventorySlots.inventorySlots;
        for (int displayedIndex = 0; displayedIndex < creativeSlots.size(); displayedIndex++) {
            Object value = creativeSlots.get(displayedIndex);
            if (!(value instanceof Slot)) {
                continue;
            }
            Slot creativeSlot = (Slot) value;
            if (CreativeBaubleSlotResolver.resolve(creativeSlot) == null) {
                continue;
            }
            int left = guiLeft + creativeSlot.xDisplayPosition;
            int top = guiTop + creativeSlot.yDisplayPosition;
            if (mouseX >= left - 1 && mouseX < left + 17
                    && mouseY >= top - 1 && mouseY < top + 17) {
                return true;
            }
        }
        return false;
    }

    @Unique
    private RiftFluxBaubleSlot rf$findSourceBaubleSlot(EntityPlayer player, int baubleIndex) {
        if (player == null || player.inventoryContainer == null) {
            return null;
        }
        for (Object value : player.inventoryContainer.inventorySlots) {
            if (value instanceof RiftFluxBaubleSlot
                    && ((RiftFluxBaubleSlot) value).getBaubleIndex() == baubleIndex) {
                return (RiftFluxBaubleSlot) value;
            }
        }
        return null;
    }

    @Unique
    private boolean rf$clickCreativeBauble(EntityPlayer player, RiftFluxBaubleSlot displayed,
                                            int mouseButton, int mode) {
        Container source = player.inventoryContainer;
        if (source == null || Minecraft.getMinecraft().playerController == null) {
            return false;
        }
        BaublesInventoryBridge.install(source, player);
        RiftFluxBaubleSlot sourceSlot = rf$findSourceBaubleSlot(player, displayed.getBaubleIndex());
        if (sourceSlot == null) {
            return false;
        }
        int sourceSlotNumber = source.inventorySlots.indexOf(sourceSlot);
        if (sourceSlotNumber < 0) {
            return false;
        }

        sourceSlot.slotNumber = sourceSlotNumber;
        return CreativeInventoryClickBridge.click(
                player, source, sourceSlotNumber, mouseButton, mode);
    }

    @Unique
    private void rf$layoutAttachedBaubleSlots(GuiContainer gui) {
        // GuiInventory is included: this runs right after a rebind in the same
        // draw, after GuiInventory's own HEAD relayout has already happened,
        // so new slots must not render a frame at container defaults.
        if (gui instanceof GuiContainerCreative
                || gui.inventorySlots == null || gui.inventorySlots.inventorySlots == null) {
            return;
        }
        int slotCount = BaublesInventoryLayout.getSlotCount();
        if (slotCount <= 0) {
            return;
        }
        GuiContainerAccessor accessor = (GuiContainerAccessor) (Object) gui;
        int order = 0;
        for (Object value : gui.inventorySlots.inventorySlots) {
            if (!(value instanceof RiftFluxBaubleSlot)) {
                continue;
            }
            RiftFluxBaubleSlot slot = (RiftFluxBaubleSlot) value;
            int left = BaublesInventoryLayout.getSlotXOnScreen(gui.width, order, slotCount);
            int top = BaublesInventoryLayout.getSlotYOnScreen(
                    gui.width, gui.height, order, slotCount);
            slot.xDisplayPosition = left - accessor.getGuiLeft();
            slot.yDisplayPosition = top - accessor.getGuiTop();
            if (++order >= slotCount) {
                break;
            }
        }
    }
}
