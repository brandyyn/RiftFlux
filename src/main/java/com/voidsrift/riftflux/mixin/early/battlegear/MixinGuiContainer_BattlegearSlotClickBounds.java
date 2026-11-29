package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.battlegear.BattlegearInventoryBridge;
import com.voidsrift.riftflux.battlegear.BattlegearInventoryLayout;
import com.voidsrift.riftflux.battlegear.BattlegearAlwaysVisibleOverlay;
import com.voidsrift.riftflux.battlegear.BattlegearSlotHelper;
import com.voidsrift.riftflux.battlegear.CreativeBattlegearSlotResolver;
import com.voidsrift.riftflux.client.CreativeInventoryClickBridge;
import com.voidsrift.riftflux.mixin.accessor.GuiContainerAccessor;
import com.voidsrift.riftflux.baubles.BaublesAlwaysVisibleOverlay;
import com.voidsrift.riftflux.baubles.BaublesInventoryLayout;
import mods.battlegear2.gui.WeaponSlot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/** Makes the side slots clickable even though they sit outside vanilla's panel. */
@Mixin(GuiContainer.class)
public abstract class MixinGuiContainer_BattlegearSlotClickBounds {
    @Shadow
    private Slot theSlot;

    @Unique
    private boolean rf$battlegearClickHandled;
    @Unique
    private Container rf$battlegearAttachedContainer;
    @Unique
    private int rf$battlegearAttachedLayoutVersion = Integer.MIN_VALUE;
    @Unique
    private int rf$battlegearAttachedBaubleLayoutVersion = Integer.MIN_VALUE;

    @Inject(method = "initGui", at = @At("RETURN"))
    private void rf$attachBattlegearSlotsToContainer(CallbackInfo ci) {
        GuiContainer gui = (GuiContainer) (Object) this;
        if (!rf$shouldAttachToGui(gui) || gui.inventorySlots == null) {
            return;
        }
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player != null) {
            BattlegearInventoryBridge.install(gui.inventorySlots, player);
            rf$battlegearAttachedContainer = gui.inventorySlots;
            rf$battlegearAttachedLayoutVersion = BattlegearInventoryLayout.getLayoutVersion();
            rf$battlegearAttachedBaubleLayoutVersion = BaublesInventoryLayout.getSlotLayoutVersion();
            rf$layoutAttachedBattlegearSlots(gui);
        }
    }

    @Inject(method = "drawScreen(IIF)V", at = @At("HEAD"))
    private void rf$refreshAttachedBattlegearSlots(
            int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        GuiContainer gui = (GuiContainer) (Object) this;
        if (!rf$shouldAttachToGui(gui) || gui.inventorySlots == null) {
            return;
        }
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null) {
            return;
        }
        int layoutVersion = BattlegearInventoryLayout.getLayoutVersion();
        int baubleLayoutVersion = BaublesInventoryLayout.getSlotLayoutVersion();
        if (rf$battlegearAttachedContainer != gui.inventorySlots
                || rf$battlegearAttachedLayoutVersion != layoutVersion
                || rf$battlegearAttachedBaubleLayoutVersion != baubleLayoutVersion) {
            BattlegearInventoryBridge.install(gui.inventorySlots, player);
            rf$battlegearAttachedContainer = gui.inventorySlots;
            rf$battlegearAttachedLayoutVersion = layoutVersion;
            rf$battlegearAttachedBaubleLayoutVersion = baubleLayoutVersion;
            rf$layoutAttachedBattlegearSlots(gui);
        }
    }

    @Inject(method = "mouseClicked(III)V", at = @At("HEAD"), cancellable = true)
    private void rf$handleBattlegearClick(int mouseX, int mouseY, int mouseButton, CallbackInfo ci) {
        rf$battlegearClickHandled = false;
        if (!ModConfig.battlegearSlotsInInventoryEnabled) {
            return;
        }

        GuiContainer gui = (GuiContainer) (Object) this;
        Slot displayed = rf$getHoveredSlot(gui, mouseX, mouseY);
        if (displayed == null) {
            return;
        }
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        if (player == null) {
            return;
        }

        // Container.slotClick's mode is the click type (0 normal, 1 shift-transfer),
        // not the mouse button. Right-click belongs in clickedButton below.
        int mode = (Keyboard.isKeyDown(42) || Keyboard.isKeyDown(54)) ? 1 : 0;
        if (gui instanceof GuiContainerCreative) {
            WeaponSlot source = CreativeBattlegearSlotResolver.resolve(displayed);
            if (source == null || player.inventoryContainer == null) {
                return;
            }
            BattlegearInventoryBridge.install(player.inventoryContainer, player);
            source = rf$findSourceSlot(player, source.getSlotIndex());
            if (source == null) {
                return;
            }
            int sourceNumber = player.inventoryContainer.inventorySlots.indexOf(source);
            if (sourceNumber < 0) {
                return;
            }
            source.slotNumber = sourceNumber;
            if (!CreativeInventoryClickBridge.click(
                    player, player.inventoryContainer, sourceNumber, mouseButton, mode)) {
                return;
            }
        } else {
            Container container = gui.inventorySlots;
            int slotNumber = container == null ? -1 : container.inventorySlots.indexOf(displayed);
            if (slotNumber < 0) {
                return;
            }
            displayed.slotNumber = slotNumber;
            ((GuiContainerAccessor) (Object) gui).callHandleMouseClick(
                    displayed, slotNumber, mouseButton, mode);
        }
        rf$battlegearClickHandled = true;
        ci.cancel();
    }

    @Inject(method = "mouseMovedOrUp(III)V", at = @At("HEAD"), cancellable = true)
    private void rf$consumeBattlegearRelease(int mouseX, int mouseY, int mouseButton, CallbackInfo ci) {
        if (rf$battlegearClickHandled && mouseButton >= 0) {
            rf$battlegearClickHandled = false;
            ci.cancel();
        }
    }

    @Inject(method = "drawScreen(IIF)V", at = @At("RETURN"))
    private void rf$drawBattlegearOverlay(int mouseX, int mouseY, float partialTicks,
                                           CallbackInfo ci) {
        if (ModConfig.battlegearSlotsInInventoryEnabled) {
            BattlegearAlwaysVisibleOverlay.draw((GuiContainer) (Object) this);
        }
    }

    /**
     * Keep number-key swaps pointed at the normal nine-slot hotbar when the
     * hovered slot is one of the side Battlegear slots. Vanilla's mode-2
     * click is still used, so stack limits, validation, syncing, and the
     * Battlegear partner rules remain authoritative.
     */
    @Inject(method = "checkHotbarKeys(I)Z", at = @At("HEAD"), cancellable = true)
    private void rf$selectNormalInventoryHotbar(
            int keyCode,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!ModConfig.battlegearSlotsInInventoryEnabled
                || !ModConfig.battlegearNumberKeysSelectInventory
                || this.theSlot == null) {
            return;
        }

        GuiContainer gui = (GuiContainer) (Object) this;
        Minecraft minecraft = Minecraft.getMinecraft();
        EntityPlayer player = minecraft.thePlayer;
        if (player == null || player.inventory.getItemStack() != null) {
            return;
        }

        WeaponSlot source;
        if (gui instanceof GuiContainerCreative) {
            source = CreativeBattlegearSlotResolver.resolve(this.theSlot);
        } else {
            source = this.theSlot instanceof WeaponSlot
                    && BattlegearSlotHelper.isBattlegearSlot(this.theSlot)
                    ? (WeaponSlot) this.theSlot : null;
        }
        if (source == null) {
            return;
        }

        int hotbar = -1;
        for (int index = 0; index < 9; index++) {
            if (minecraft.gameSettings.keyBindsHotbar[index].getKeyCode() == keyCode) {
                hotbar = index;
                break;
            }
        }
        if (hotbar < 0) {
            return;
        }

        if (gui instanceof GuiContainerCreative) {
            if (player.inventoryContainer == null) {
                return;
            }
            BattlegearInventoryBridge.install(player.inventoryContainer, player);
            source = rf$findSourceSlot(player, source.getSlotIndex());
            if (source == null) {
                return;
            }
            int sourceNumber = player.inventoryContainer.inventorySlots.indexOf(source);
            if (sourceNumber < 0) {
                return;
            }
            source.slotNumber = sourceNumber;
            if (!CreativeInventoryClickBridge.click(
                    player, player.inventoryContainer, sourceNumber, hotbar, 2)) {
                return;
            }
        } else {
            Container container = gui.inventorySlots;
            int sourceNumber = container == null ? -1 : container.inventorySlots.indexOf(source);
            if (sourceNumber < 0) {
                return;
            }
            source.slotNumber = sourceNumber;
            ((GuiContainerAccessor) (Object) gui).callHandleMouseClick(
                    source, sourceNumber, hotbar, 2);
        }
        cir.setReturnValue(true);
    }

    @Unique
    private Slot rf$getHoveredSlot(GuiContainer gui, int mouseX, int mouseY) {
        if (gui.inventorySlots == null || gui.inventorySlots.inventorySlots == null) {
            return null;
        }
        GuiContainerAccessor accessor = (GuiContainerAccessor) (Object) gui;
        int guiLeft = accessor.getGuiLeft();
        int guiTop = accessor.getGuiTop();
        List slots = gui.inventorySlots.inventorySlots;
        for (Object value : slots) {
            if (!(value instanceof Slot)) {
                continue;
            }
            Slot displayed = (Slot) value;
            if (gui instanceof GuiContainerCreative) {
                if (CreativeBattlegearSlotResolver.resolve(displayed) == null) {
                    continue;
                }
            } else if (!BattlegearSlotHelper.isBattlegearSlot(displayed)) {
                continue;
            }
            int left = guiLeft + displayed.xDisplayPosition;
            int top = guiTop + displayed.yDisplayPosition;
            if (mouseX >= left - 1 && mouseX < left + 17
                    && mouseY >= top - 1 && mouseY < top + 17) {
                return displayed;
            }
        }
        return null;
    }

    @Unique
    private WeaponSlot rf$findSourceSlot(EntityPlayer player, int inventoryIndex) {
        if (player == null || player.inventoryContainer == null) {
            return null;
        }
        for (Object value : player.inventoryContainer.inventorySlots) {
            if (value instanceof WeaponSlot
                    && ((WeaponSlot) value).getSlotIndex() == inventoryIndex
                    && BattlegearSlotHelper.isBattlegearSlot((Slot) value)) {
                return (WeaponSlot) value;
            }
        }
        return null;
    }

    @Unique
    private void rf$layoutAttachedBattlegearSlots(GuiContainer gui) {
        if (gui == null || gui.inventorySlots == null || gui.inventorySlots.inventorySlots == null) {
            return;
        }
        int baubleCount = BaublesInventoryLayout.getSlotCount();
        if (baubleCount <= 0) {
            return;
        }
        GuiContainerAccessor accessor = (GuiContainerAccessor) (Object) gui;
        for (Object value : gui.inventorySlots.inventorySlots) {
            if (!(value instanceof Slot)) {
                continue;
            }
            Slot slot = (Slot) value;
            int order = BattlegearSlotHelper.getOrder(slot);
            if (order < 0) {
                continue;
            }
            slot.xDisplayPosition = BattlegearInventoryLayout.getSlotXOnScreen(
                    gui.width, order, baubleCount) - accessor.getGuiLeft();
            slot.yDisplayPosition = BattlegearInventoryLayout.getSlotYOnScreen(
                    gui.width, gui.height, order, baubleCount) - accessor.getGuiTop();
        }
    }

    @Unique
    private boolean rf$shouldAttachToGui(GuiContainer gui) {
        return gui != null
                && !(gui instanceof GuiContainerCreative)
                && (gui instanceof GuiInventory || ModConfig.battlegearSlotsAlwaysVisible)
                && BaublesAlwaysVisibleOverlay.fitsBesideGui(gui);
    }
}
