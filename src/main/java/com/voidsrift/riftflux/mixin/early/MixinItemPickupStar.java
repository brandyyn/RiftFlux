package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.client.PickupStarClientTracker;
import com.voidsrift.riftflux.client.PickupStarDraw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Pickup stars on container screens, right after drawScreen's GL11.glPopMatrix() (absolute coordinates, before the
 * tooltip, so the tooltip stays on top; runs even when a subclass overrides the foreground layer).
 * <p>
 * Hover clearing uses vanilla's own hovered slot ({@code theSlot}, computed by drawScreen's slot loop just before this
 * point) instead of a second hit test over every slot. A star clears after a short, deliberate hover with no mouse
 * button held.
 * <p>
 * Cost: while no star exists anywhere, one config read and one counter read per frame. Otherwise one pass over the
 * slots, and GL state work only when a star is actually visible on this screen.
 */
@Mixin(GuiContainer.class)
public abstract class MixinItemPickupStar {

    @Shadow protected int guiLeft;
    @Shadow protected int guiTop;
    @Shadow public Container inventorySlots;
    @Shadow private Slot theSlot;

    @Unique private static final long HOVER_CLEAR_DELAY_MS = 10L;
    @Unique private Slot rf$hoverSlot;
    @Unique private long rf$hoverStartMs;

    @Inject(
            method = "drawScreen(IIF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glPopMatrix()V",
                    shift = At.Shift.AFTER,
                    remap = false
            )
    )
    private void rf$drawStarsAfterPop(int mouseX, int mouseY, float pt, CallbackInfo ci) {
        if (!ModConfig.enableItemPickupStar || !PickupStarClientTracker.hasAnyStar()) {
            rf$hoverSlot = null;
            return;
        }
        if (inventorySlots == null || inventorySlots.inventorySlots == null) return;
        final Minecraft mc = Minecraft.getMinecraft();
        final EntityPlayer player = mc.thePlayer;
        if (player == null) return;

        rf$clearHoveredStar(player);

        @SuppressWarnings("rawtypes")
        final java.util.List slots = inventorySlots.inventorySlots;
        final int slotCount = slots.size();
        // Stars can sit in inventories this screen does not show, so GL state is only touched once a visible star is
        // found; drawing resumes from it, so the slots are walked once.
        int first = 0;
        while (first < slotCount && !PickupStarClientTracker.hasStar((Slot) slots.get(first), player)) {
            first++;
        }
        if (first == slotCount) return;

        PickupStarDraw.begin(mc);
        try {
            for (int i = first; i < slotCount; i++) {
                final Slot s = (Slot) slots.get(i);
                if (i != first && !PickupStarClientTracker.hasStar(s, player)) continue;
                PickupStarDraw.quad(guiLeft + s.xDisplayPosition, guiTop + s.yDisplayPosition);
            }
        } finally {
            PickupStarDraw.end();
        }
    }

    @Unique
    private void rf$clearHoveredStar(EntityPlayer player) {
        final Slot hovered = theSlot;
        if (hovered == null) {
            rf$hoverSlot = null;
            return;
        }
        final long now = Minecraft.getSystemTime();
        if (hovered != rf$hoverSlot) {
            rf$hoverSlot = hovered;
            rf$hoverStartMs = now;
            return;
        }
        if (now - rf$hoverStartMs < HOVER_CLEAR_DELAY_MS || !PickupStarClientTracker.hasStar(hovered, player)) {
            return;
        }
        if (Mouse.isButtonDown(0) || Mouse.isButtonDown(1) || Mouse.isButtonDown(2)) {
            // Clear only after the buttons are released, so drags and shift-clicks do not clear stars.
            rf$hoverStartMs = now;
            return;
        }
        PickupStarClientTracker.clear(hovered, player);
        rf$hoverSlot = null;
    }

    // Clearing on close lives in MixinMinecraft_PickupStarClose: onGuiClosed also fires when an inventory tab mod
    // swaps the opening inventory screen for its own, which wiped the stars on open.
}
