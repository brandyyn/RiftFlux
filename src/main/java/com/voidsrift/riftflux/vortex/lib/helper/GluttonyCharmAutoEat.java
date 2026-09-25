package com.voidsrift.riftflux.vortex.lib.helper;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.vortex.item.ItemRucksack;
import com.voidsrift.riftflux.vortex.lib.container.InventoryRucksack;
import java.util.Map;
import java.util.WeakHashMap;
import makamys.satchels.EntityPropertiesSatchels;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;

/**
 * Server-side automatic food use for an equipped Gluttony Charm.
 *
 * The selected stack is moved into the current hotbar slot temporarily so
 * EntityPlayer's normal use lifecycle remains in charge of Spice of Life,
 * AppleCore, containers, use sounds, and return items.
 */
public final class GluttonyCharmAutoEat {
    private static final Map<EntityPlayer, AutoEatState> ACTIVE =
            new WeakHashMap<EntityPlayer, AutoEatState>();

    private GluttonyCharmAutoEat() {
    }

    public static void tick(EntityPlayer player) {
        if (player == null || player.worldObj.isRemote) {
            return;
        }

        AutoEatState active = ACTIVE.get(player);
        if (active != null) {
            if (!player.isUsingItem()) {
                ACTIVE.remove(player);
                restore(player, active);
            }
            return;
        }

        if (!ModConfig.GluttonyCharm
                || player.isUsingItem()
                || !player.getFoodStats().needFood()
                || player.ticksExisted % getCheckIntervalTicks() != 0) {
            return;
        }

        FoodLocation food = findFood(player);
        if (food == null) {
            return;
        }

        begin(player, food);
    }

    /** Cancels an active automatic use and restores the player's inventory. */
    public static void stop(EntityPlayer player) {
        if (player == null) {
            return;
        }
        AutoEatState active = ACTIVE.remove(player);
        if (active == null) {
            return;
        }
        if (player.isUsingItem()) {
            player.clearItemInUse();
        }
        restore(player, active);
    }

    private static FoodLocation findFood(EntityPlayer player) {
        ItemStack[] inventory = player.inventory.mainInventory;
        FoodLocation food = findFood(player.inventory, 0, inventory.length);
        if (food != null) {
            return food;
        }

        ItemStack rucksackStack = ItemRucksack.getEquippedRucksack(player);
        if (rucksackStack != null) {
            InventoryRucksack rucksack = ContainerHelper.getRucksackInventory(rucksackStack);
            food = findFood(rucksack, 0, rucksack.getSizeInventory());
            if (food != null) {
                return food;
            }
        }

        EntityPropertiesSatchels satchels = EntityPropertiesSatchels.fromPlayer(player);
        if (satchels != null) {
            satchels.refreshEquipmentCache();
            food = findFood(satchels.satchel, 0, satchels.getSatchelSlotCount());
            if (food != null) {
                return food;
            }
            food = findFood(satchels.leftPouch, 0, satchels.getLeftPouchSlotCount());
            if (food != null) {
                return food;
            }
            food = findFood(satchels.rightPouch, 0, satchels.getRightPouchSlotCount());
            if (food != null) {
                return food;
            }
        }
        return null;
    }

    private static FoodLocation findFood(IInventory inventory, int firstSlot, int slotLimit) {
        if (inventory == null) {
            return null;
        }
        int limit = Math.min(inventory.getSizeInventory(), slotLimit);
        for (int slot = Math.max(0, firstSlot); slot < limit; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack != null && stack.getItemUseAction() == EnumAction.eat) {
                return new FoodLocation(inventory, slot);
            }
        }
        return null;
    }

    private static void begin(EntityPlayer player, FoodLocation foodLocation) {
        int hotbarSlot = player.inventory.currentItem;
        IInventory sourceInventory = foodLocation.inventory;
        int foodSlot = foodLocation.slot;
        ItemStack food = sourceInventory.getStackInSlot(foodSlot);
        ItemStack held = player.inventory.mainInventory[hotbarSlot];
        boolean swapped = sourceInventory != player.inventory || foodSlot != hotbarSlot;

        if (swapped) {
            sourceInventory.setInventorySlotContents(foodSlot, held);
            player.inventory.mainInventory[hotbarSlot] = food;
        }

        AutoEatState state = new AutoEatState(sourceInventory, foodSlot, hotbarSlot, held, swapped);
        ACTIVE.put(player, state);
        player.inventory.markDirty();
        ItemStack useStack = player.inventory.mainInventory[hotbarSlot];
        ItemStack result = useStack.getItem().onItemRightClick(useStack, player.worldObj, player);
        if (result != useStack) {
            player.inventory.mainInventory[hotbarSlot] = result;
            player.inventory.markDirty();
        }

        // A mod may reject the use from PlayerUseItemEvent.Start. Do not leave
        // the inventory in its temporary swapped state in that case.
        if (!player.isUsingItem()) {
            ACTIVE.remove(player);
            restore(player, state);
        }
    }

    private static void restore(EntityPlayer player, AutoEatState state) {
        if (!state.swapped) {
            player.inventory.markDirty();
            return;
        }

        ItemStack[] inventory = player.inventory.mainInventory;
        ItemStack finishedFood = inventory[state.hotbarSlot];
        if (state.sourceInventory.getStackInSlot(state.foodSlot) == state.heldStack) {
            state.sourceInventory.setInventorySlotContents(state.foodSlot, finishedFood);
            inventory[state.hotbarSlot] = state.heldStack;
        } else {
            // Preserve both stacks if another inventory action changed the source slot.
            returnToPlayer(player, finishedFood);
            returnToPlayer(player, state.heldStack);
        }
        state.sourceInventory.markDirty();
        player.inventory.markDirty();
    }

    private static void returnToPlayer(EntityPlayer player, ItemStack stack) {
        if (stack == null || stack.stackSize <= 0) {
            return;
        }
        player.inventory.addItemStackToInventory(stack);
        if (stack.stackSize > 0) {
            player.entityDropItem(stack, 0.0F);
        }
    }

    private static int getCheckIntervalTicks() {
        long ticks = Math.max(1, ModConfig.gluttonyCharmHungerCheckIntervalSeconds) * 20L;
        return ticks > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) ticks;
    }

    private static final class AutoEatState {
        private final IInventory sourceInventory;
        private final int foodSlot;
        private final int hotbarSlot;
        private final ItemStack heldStack;
        private final boolean swapped;

        private AutoEatState(IInventory sourceInventory, int foodSlot, int hotbarSlot,
                ItemStack heldStack, boolean swapped) {
            this.sourceInventory = sourceInventory;
            this.foodSlot = foodSlot;
            this.hotbarSlot = hotbarSlot;
            this.heldStack = heldStack;
            this.swapped = swapped;
        }
    }

    private static final class FoodLocation {
        private final IInventory inventory;
        private final int slot;

        private FoodLocation(IInventory inventory, int slot) {
            this.inventory = inventory;
            this.slot = slot;
        }
    }
}
