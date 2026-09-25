package com.attributestudios.wolfarmor.common.inventory;

import com.attributestudios.wolfarmor.entity.passive.WolfArmorCarrier;
import com.voidsrift.riftflux.wolfarmor.WolfStorageItemMatcher;
import makamys.satchels.item.ItemPouch;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Models a container for a wolf's inventory.
 */
public class ContainerWolfInventory extends Container {
    //region Fields

    private IInventory wolfInventory;
    private EntityWolf theWolf;
    private static final int EQUIPMENT_SLOT_COUNT = 3;
    private static final int PLAYER_SLOT_START = 9;
    private static final int FIRST_POUCH_SLOT = 1;
    private static final int FIRST_STORAGE_SLOT = EQUIPMENT_SLOT_COUNT;
    private final WolfPouchInventory[] pouchInventories = new WolfPouchInventory[2];

    //endregion Fields

    //region Constructors

    /**
     * Creates a new wolf inventory container.
     * @param playerInventory The player's  inventory
     * @param wolfInventory The wolf's inventory
     * @param theWolf The wolf
     */
    public ContainerWolfInventory(@Nonnull IInventory playerInventory,
                                  @Nonnull final IInventory wolfInventory,
                                  @Nonnull final EntityWolf theWolf) {
        this.wolfInventory = wolfInventory;
        this.theWolf = theWolf;
        this.wolfInventory.openInventory();

        this.addSlotToContainer(new Slot(wolfInventory, 0, 8, 18) {
            /**
             * Returns whether or not an item is valid
             * @param stack The item stack
             * @return True if the item is valid in a slot and if the item is a wolf armor item
             */
            @Override
            public boolean isItemValid(@Nullable ItemStack stack) {
                return stack == null || (super.isItemValid(stack) && WolfArmorCarrier.isValidArmor(stack.getItem()));
            }
        });

        this.addSlotToContainer(new PouchSlot(wolfInventory, 1, 8, 36));
        this.addSlotToContainer(new PouchSlot(wolfInventory, 2, 8, 54));

        pouchInventories[0] = new WolfPouchInventory(wolfInventory, 1);
        pouchInventories[1] = new WolfPouchInventory(wolfInventory, 2);

        int x;
        int y;
        for(y = 0; y < 2; y++) {
            for(x = 0; x < 3; x++) {
                this.addSlotToContainer(new StorageSlot(
                        pouchInventories[y],
                        x,
                        98 + x * 18,
                        18 + y * 18,
                        y
                ));
            }
        }

        for(y = 0; y < 3; y++) {
            for(x = 0; x < 9; x++) {
                this.addSlotToContainer(new Slot(playerInventory, x + y * 9 + 9, 8 + x * 18, 84 + y * 18));
            }
        }

        for(x = 0; x < 9; x++) {
            this.addSlotToContainer(new Slot(playerInventory, x, 8 + x * 18, 142));
        }
    }

    //endregion Constructors

    //region Public / Protected Methods

    /**
     * Transfers an item stack.
     * @param player The player entity.
     * @param slot The slot the player is interacting with.
     * @return The item stack
     */
    @Override
    @Nullable
    public ItemStack transferStackInSlot(@Nonnull EntityPlayer player, int slot) {
        ItemStack stack = null;
        Slot inventorySlot = (Slot)this.inventorySlots.get(slot);

        if(inventorySlot != null && inventorySlot.getHasStack() && inventorySlot.canTakeStack(player)) {
            ItemStack stackInSlot = inventorySlot.getStack();

            if(stackInSlot != null) {
                stack = stackInSlot.copy();

                if (slot < PLAYER_SLOT_START) {
                    if (!this.mergeItemStack(stackInSlot, PLAYER_SLOT_START, this.inventorySlots.size(), true)) {
                        return null;
                    }
                } else if (this.getSlot(0).isItemValid(stackInSlot) && !this.getSlot(0).getHasStack()) {
                    if (!this.mergeItemStack(stackInSlot, 0, 1, false)) {
                        return null;
                    }
                } else if (WolfStorageItemMatcher.isAllowed(stackInSlot)) {
                    if (!this.mergeItemStack(stackInSlot, FIRST_POUCH_SLOT, FIRST_STORAGE_SLOT, false)) {
                        return null;
                    }
                } else if (!this.mergeItemStack(stackInSlot, FIRST_STORAGE_SLOT, PLAYER_SLOT_START, false)) {
                    return null;
                }

                if (stackInSlot.stackSize == 0) {
                    inventorySlot.putStack(null);
                } else {
                    inventorySlot.onSlotChanged();
                }
            }
        }

        return stack;
    }

    /**
     * Gets whether or not the container can be interacted with/
     * @param player The player attempting to interact with this container
     * @return <tt>true</tt> if the interaction can be initiated, <tt>false</tt> if not
     */
    @Override
    public boolean canInteractWith(@Nonnull EntityPlayer player) {
        return this.wolfInventory.isUseableByPlayer(player) &&
            !this.theWolf.isDead &&
            this.theWolf.getDistanceToEntity(player) < 8;
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        super.onContainerClosed(player);
        pouchInventories[0].closeInventory();
        pouchInventories[1].closeInventory();
        this.wolfInventory.closeInventory();
    }

    private boolean isStorageRowEnabled(int row) {
        return WolfStorageItemMatcher.isAllowed(wolfInventory.getStackInSlot(FIRST_POUCH_SLOT + row));
    }

    private final class PouchSlot extends Slot {
        private PouchSlot(IInventory inventory, int index, int x, int y) {
            super(inventory, index, x, y);
            setBackgroundIcon(ItemPouch.emptyIcon);
        }

        @Override
        public boolean isItemValid(ItemStack stack) {
            return WolfStorageItemMatcher.isAllowed(stack);
        }

        @Override
        public int getSlotStackLimit() {
            return 1;
        }
    }

    private final class StorageSlot extends Slot {
        private final int row;

        private StorageSlot(IInventory inventory, int index, int x, int y, int row) {
            super(inventory, index, x, y);
            this.row = row;
        }

        @Override
        public boolean isItemValid(ItemStack stack) {
            return isStorageRowEnabled(row) && super.isItemValid(stack);
        }

        @Override
        public boolean canTakeStack(EntityPlayer player) {
            return isStorageRowEnabled(row) || getHasStack();
        }
    }

    //endregion Public / Protected Methods
}
