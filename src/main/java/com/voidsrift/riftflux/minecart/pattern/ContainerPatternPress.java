package com.voidsrift.riftflux.minecart.pattern;

import com.voidsrift.riftflux.minecart.MinecartConfig;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.InventoryCraftResult;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * Pattern Press screen: paper in, a sticker of the chosen pattern out. Optional dyes set the pattern's colour (grey
 * without one, as the press previews it) and a paint colour the sticker gives the cart (without one the cart keeps its
 * paint). Like a crafting table it keeps nothing: the inputs go
 * back to the player when the screen closes, so the press needs no tile entity and never ticks.
 */
public class ContainerPatternPress extends Container {
    private static final int MAX_PATTERN_LENGTH = 64;
    public static final int DYE_SLOT = 36;
    public static final int PAINT_SLOT = 37;
    public static final int PAPER_SLOT = 38;

    private final World world;
    private final int x;
    private final int y;
    private final int z;
    /** Slot 0 pattern dye, slot 1 paper, slot 2 paint dye. */
    private final IInventory inputs = new InventoryBasic("inputs", false, 3) {
        @Override
        public void markDirty() {
            super.markDirty();
            onCraftMatrixChanged(this);
        }
    };
    private final IInventory output = new InventoryCraftResult();
    private String pattern = "";

    public ContainerPatternPress(EntityPlayer player, World world, int x, int y, int z) {
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;

        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                addSlotToContainer(new Slot(player.inventory, col + (row + 1) * 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; ++col) {
            addSlotToContainer(new Slot(player.inventory, col, 8 + col * 18, 142));
        }
        addSlotToContainer(new Slot(inputs, 0, 88, 40) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return PatternColors.dyeIndex(stack) >= 0;
            }
        });
        addSlotToContainer(new Slot(inputs, 2, 88, 22) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return PatternColors.dyeIndex(stack) >= 0;
            }
        });
        addSlotToContainer(new Slot(inputs, 1, 106, 31) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return stack != null && stack.getItem() == Items.paper;
            }
        });
        addSlotToContainer(new Slot(output, 0, 144, 31) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return false;
            }

            @Override
            public void onPickupFromSlot(EntityPlayer taker, ItemStack stack) {
                super.onPickupFromSlot(taker, stack);
                inputs.decrStackSize(1, 1);
                if (inputs.getStackInSlot(0) != null) {
                    inputs.decrStackSize(0, 1);
                }
                if (inputs.getStackInSlot(2) != null) {
                    inputs.decrStackSize(2, 1);
                }
                if (MinecartConfig.patternSounds) {
                    taker.playSound("riftflux:minecart.sticker_cut", 1.0F, 1.0F);
                }
            }
        });
    }

    /** Returns a pattern name that is safe to keep, or null if the client sent something unusable. */
    public static String sanitizePattern(String pattern) {
        if (pattern == null || pattern.length() > MAX_PATTERN_LENGTH) {
            return null;
        }
        for (int i = 0; i < pattern.length(); i++) {
            char c = pattern.charAt(i);
            if (!(c >= 'a' && c <= 'z' || c >= '0' && c <= '9' || c == '_' || c == '-' || c == '.')) {
                return null;
            }
        }
        return pattern;
    }

    public void setPattern(String pattern) {
        this.pattern = pattern == null ? "" : pattern;
        onCraftMatrixChanged(inputs);
    }

    /** Colour the cut pattern will have on a cart: the dye in the press, or the default grey. */
    public int patternColor() {
        int dye = PatternColors.dyeIndex(inputs.getStackInSlot(0));
        return dye >= 0 ? dye : ItemPatternSticker.DEFAULT_PATTERN_COLOR;
    }

    /** Paint the cut sticker gives a cart: the paint dye in the press, or -1 to keep the cart's own. */
    public int paintColor() {
        return PatternColors.dyeIndex(inputs.getStackInSlot(2));
    }

    @Override
    public void onCraftMatrixChanged(IInventory inventory) {
        if (inputs.getStackInSlot(1) == null || pattern.isEmpty()) {
            output.setInventorySlotContents(0, null);
        } else {
            int paint = paintColor();
            output.setInventorySlotContents(0, ItemPatternSticker.create(PatternContent.sticker, pattern,
                    paint >= 0 ? paint : ItemPatternSticker.KEEP_PAINT, PatternColors.dyeIndex(inputs.getStackInSlot(0))));
        }
    }

    @Override
    public void onContainerClosed(EntityPlayer closer) {
        super.onContainerClosed(closer);
        if (!closer.worldObj.isRemote) {
            for (int i = 0; i < inputs.getSizeInventory(); i++) {
                ItemStack left = inputs.getStackInSlotOnClosing(i);
                if (left != null) {
                    closer.dropPlayerItemWithRandomChoice(left, false);
                }
            }
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer user) {
        return world.getBlock(x, y, z) == PatternContent.press
                && user.getDistanceSq(x + 0.5D, y + 0.5D, z + 0.5D) <= 64.0D;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer user, int index) {
        Slot slot = (Slot) inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) {
            return null;
        }
        ItemStack stack = slot.getStack();
        ItemStack original = stack.copy();
        if (index >= DYE_SLOT) {
            if (!mergeItemStack(stack, 0, DYE_SLOT, true)) {
                return null;
            }
        } else if (stack.getItem() == Items.paper) {
            if (!mergeItemStack(stack, PAPER_SLOT, PAPER_SLOT + 1, false)) {
                return null;
            }
        } else if (PatternColors.dyeIndex(stack) >= 0) {
            // The pattern dye slot first, then the paint slot.
            if (!mergeItemStack(stack, DYE_SLOT, PAINT_SLOT + 1, false)) {
                return null;
            }
        } else {
            return null;
        }
        if (stack.stackSize == 0) {
            slot.putStack(null);
        } else {
            slot.onSlotChanged();
        }
        if (stack.stackSize == original.stackSize) {
            return null;
        }
        slot.onPickupFromSlot(user, stack);
        return original;
    }
}
