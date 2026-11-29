package makamys.satchels.inventory;

import static makamys.satchels.gui.GuiSatchelsInventory.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;

import com.google.common.collect.Iterables;
import com.google.common.collect.Sets;

import com.voidsrift.riftflux.vortex.item.ModItems;
import com.voidsrift.riftflux.vortex.lib.container.InventoryRucksack;
import com.voidsrift.riftflux.vortex.lib.helper.ContainerHelper;
import makamys.satchels.EntityPropertiesSatchels;
import makamys.satchels.Satchels;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public class ContainerSatchels extends ContainerPlayerExtended {
    public static final int GUI_SIDE_PADDING = 16;
    
    private static final int BACKHAND_SATCHEL_Y_OFFSET = 0;

    public List<Slot> leftPouchSlots = new ArrayList<>();
    public List<Slot> rightPouchSlots = new ArrayList<>();
    public List<Slot> satchelSlots = new ArrayList<>();
    public List<Slot> rucksackSlots = new ArrayList<>();
    public InventoryRucksack inventoryRucksack;
    
    public boolean dirty;
    
    private EntityPlayer player;
    
    private final Object2LongOpenHashMap<Slot> originalSlotPositions = new Object2LongOpenHashMap<>();
    
    private boolean enableExtra;

    private boolean lastRucksackPresent;
    private int lastRucksackId = Integer.MIN_VALUE;
    private ItemStack lastRucksackStack;
    private int slotLayoutVersion;
    
    public ContainerSatchels(EntityPlayer player) {
        super(player.inventory, !player.worldObj.isRemote, player);
        
        this.player = player;
        
        redoSlots(false);
    }
    
    public void redoSlots() {
        Satchels.LOGGER.debug("redoSlots " + enableExtra);
        removeAllExtraSlots();
        
        EntityPropertiesSatchels satchelProps = getSatchelProps();
        
        if(enableExtra) {
            List<Slot> moddedSlots = new ArrayList<>();
            List<ItemStack> moddedSlotStacks = new ArrayList<>();
            for (int i = inventorySlots.size() - 1; i >= 45; i--) {
                moddedSlots.add(0, (Slot) inventorySlots.remove(i));
                moddedSlotStacks.add(0, i < inventoryItemStacks.size()
                        ? (ItemStack) inventoryItemStacks.remove(i) : null);
            }
            // we move modded slots (e.g. TrashSlot) after ours, to keep our slot number always the same
            
            int bottomY = 138-18;
            
            for(int row = 0; row < EntityPropertiesSatchels.POUCH_MAX_SLOTS; row++) {
                Slot slot = new SlotCustom(satchelProps.leftPouch, row, -16+2+4, bottomY - row * 18);
                leftPouchSlots.add(slot);
                addSlotToContainer(slot);
                setEnabled(leftPouchSlots, row, row < satchelProps.getLeftPouchSlotCount());
            }
            for(int row = 0; row < EntityPropertiesSatchels.POUCH_MAX_SLOTS; row++) {
                Slot slot = new SlotCustom(satchelProps.rightPouch, row, 8 + 9 * 18 + 6-2-4, bottomY - row * 18);
                rightPouchSlots.add(slot);
                addSlotToContainer(slot);
                setEnabled(rightPouchSlots, row, row < satchelProps.getRightPouchSlotCount());
            }
            
            IInventory satchelInv = satchelProps.satchel;
            for(int i = 0; i < EntityPropertiesSatchels.SATCHEL_MAX_SLOTS; i++) {
                Slot slot = new SlotCustom(satchelInv, i, 8 + i * 18, 66);
                satchelSlots.add(slot);
                addSlotToContainer(slot);
                setEnabled(satchelSlots, i, satchelProps.hasSatchel());
            }

            ItemStack rucksackStack = getEquippedRucksack();
            if(rucksackStack != null) {
                inventoryRucksack = ContainerHelper.getRucksackInventory(rucksackStack);
                if(inventoryRucksack != null) {
                    for(int row = 0; row < 3; ++row) {
                        for(int col = 0; col < 9; ++col) {
                            final int slotIdx = col + row * 9;
                            Slot slot = new Slot(inventoryRucksack, slotIdx, 8 + col * 18, 166 + row * 18) {
                                @Override
                                public boolean isItemValid(ItemStack itemStack) {
                                    return itemStack != null && itemStack.getItem() != ModItems.rucksack;
                                }
                            };
                            rucksackSlots.add(slot);
                            addSlotToContainer(slot);
                        }
                    }
                }
            } else {
                inventoryRucksack = null;
            }
            
            inventorySlots.addAll(moddedSlots);
            inventoryItemStacks.addAll(moddedSlotStacks);
        }
        
        for(Object slotObj : this.inventorySlots) {
            Slot slot = (Slot)slotObj;
            if(!(slot instanceof SlotDisabled)) {
                long originalPosition;
                if (!originalSlotPositions.containsKey(slot)) {
                    // Store both signed 32-bit GUI coordinates without tuple or Integer allocation.
                    originalPosition = ((long) slot.xDisplayPosition << 32) | (slot.yDisplayPosition & 0xFFFFFFFFL);
                    originalSlotPositions.put(slot, originalPosition);
                } else {
                    originalPosition = originalSlotPositions.getLong(slot);
                }
                slot.xDisplayPosition = (int) (originalPosition >> 32) + GUI_SIDE_PADDING;
                int y = (int) originalPosition;
                if(satchelProps.hasSatchel()) {
                    if(isBackhandSlot(slot)) {
                        y -= BACKHAND_SATCHEL_Y_OFFSET;
                    } else if(slot.slotNumber >= 9) {
                        y += 18;
                    }
                }
                slot.yDisplayPosition = y;
                
                if(slot.slotNumber >= 5 && slot.slotNumber < 9){
                    slot.xDisplayPosition += getArmorXOffset();
                }
            }
        }
        fixSlotNumbers();
        slotLayoutVersion++;
    }

    public int getSlotLayoutVersion() {
        return slotLayoutVersion;
    }
    
    public void redoSlots(boolean enableExtra) {
        this.enableExtra = enableExtra;
        redoSlots();
    }
    
    public void setEnabled(List<Slot> list, int index, boolean enabled) {
        Slot slot = list.get(index);
        
        Slot newSlot = null;
        if(!(slot instanceof SlotDisabled) && !enabled) {
            if(slot.getHasStack()) {
                if(!player.worldObj.isRemote) {
                    player.func_146097_a(slot.getStack(), true, false);
                }
                slot.putStack(null);
            }
            
            newSlot = new SlotDisabled(slot);
        } else if((slot instanceof SlotDisabled) && enabled) {
            newSlot = ((SlotDisabled)slot).original;
        }
        
        if(newSlot != null) {
            list.set(index, newSlot);
            inventorySlots.set(slot.slotNumber, newSlot);
        }
    }
    
    /** MUST be followed by a call to fixSlotNumbers() */
    private void removeAllExtraSlots() {
        Set<Slot> extraSlots = Sets.newHashSet(Iterables.concat(leftPouchSlots, rightPouchSlots, satchelSlots, rucksackSlots));
        for(int i = 0; i < inventorySlots.size(); i++) {
            Slot slot = (Slot)inventorySlots.get(i);
            if(extraSlots.contains(slot)) {
                inventorySlots.remove(i);
                inventoryItemStacks.remove(i);
                originalSlotPositions.removeLong(slot);
                i--;
            }
        }
        leftPouchSlots.clear();
        rightPouchSlots.clear();
        satchelSlots.clear();
        rucksackSlots.clear();
    }
    
    private void fixSlotNumbers() {
        for(int i = 0; i < inventorySlots.size(); i++) {
            ((Slot)inventorySlots.get(i)).slotNumber = i;
        }
    }
    
    public List<Slot> getEnabledLeftPouchSlots() {
        return leftPouchSlots.subList(0, getSatchelProps().getLeftPouchSlotCount());
    }
    
    
    public List<Slot> getEnabledRightPouchSlots() {
        return rightPouchSlots.subList(0, getSatchelProps().getRightPouchSlotCount());
    }
    
    public int getArmorXOffset() {
        return 0;
    }
    
    public List<Slot> getExtraSlots(){
        List<Slot> slots = new ArrayList<>(satchelSlots.size() + leftPouchSlots.size()
                + rightPouchSlots.size() + rucksackSlots.size());
        appendEnabledSlots(slots, satchelSlots);
        appendEnabledSlots(slots, leftPouchSlots);
        appendEnabledSlots(slots, rightPouchSlots);
        appendEnabledSlots(slots, rucksackSlots);
        return slots;
    }

    private static void appendEnabledSlots(List<Slot> destination, List<Slot> source) {
        for (int i = 0; i < source.size(); i++) {
            Slot slot = source.get(i);
            if (!(slot instanceof SlotDisabled)) destination.add(slot);
        }
    }

    public List<Slot> getRucksackSlots() {
        return rucksackSlots;
    }

    public boolean hasRucksack() {
        return inventoryRucksack != null && !rucksackSlots.isEmpty();
    }

    public boolean refreshRucksack() {
        if (player == null || player.worldObj == null) {
            return false;
        }
        ItemStack rucksackStack = getEquippedRucksack();
        boolean hasRucksack = rucksackStack != null;
        int id = getRucksackGuiId(rucksackStack);
        if (hasRucksack != lastRucksackPresent || id != lastRucksackId || rucksackStack != lastRucksackStack) {
            lastRucksackPresent = hasRucksack;
            lastRucksackId = id;
            lastRucksackStack = rucksackStack;
            return true;
        }
        return false;
    }

    private ItemStack getEquippedRucksack() {
        if (player == null) {
            return null;
        }
        ItemStack stack = com.voidsrift.riftflux.vortex.item.ItemRucksack.getEquippedRucksack(player);
        if (stack == null || stack.getItem() != ModItems.rucksack) {
            return null;
        }
        return stack;
    }

    private int getRucksackGuiId(ItemStack stack) {
        if (stack == null) return Integer.MIN_VALUE;
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null || !tag.hasKey("rucksackGuiId", 3)) return 0;
        return tag.getInteger("rucksackGuiId");
    }
    
    public EntityPropertiesSatchels getSatchelProps() {
        return EntityPropertiesSatchels.fromPlayer(player);
    }

    private static boolean isBackhandSlot(Slot slot) {
        return slot != null && "xonin.backhand.api.core.BackhandSlot".equals(slot.getClass().getName());
    }

}
