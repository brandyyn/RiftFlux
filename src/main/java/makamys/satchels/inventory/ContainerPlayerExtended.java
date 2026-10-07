package makamys.satchels.inventory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import invtweaks.api.container.ChestContainer;
import invtweaks.api.container.ContainerSection;
import invtweaks.api.container.ContainerSectionCallback;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerPlayer;
import net.minecraft.inventory.Slot;

@ChestContainer(rowSize = 1)
public abstract class ContainerPlayerExtended extends ContainerPlayer {
    
    // TODO implement false
    protected boolean append = true; 
    
    public ContainerPlayerExtended(InventoryPlayer p_i1819_1_, boolean p_i1819_2_, EntityPlayer p_i1819_3_) {
        super(p_i1819_1_, p_i1819_2_, p_i1819_3_);
    }
    
    @ContainerSectionCallback
    public Map<ContainerSection, List<Slot>> getContainerSectionMap(){
        Map<ContainerSection, List<Slot>> slotRefs = new EnumMap<>(ContainerSection.class);
        
        // Inventory Tweaks retains these sections for deferred auto-refill and
        // across multiple clicks. Extra slots can be added or rebound during
        // those clicks, invalidating every live subList of inventorySlots.
        // Copy the lists while retaining the actual Slot objects, so stack
        // contents and slot numbers remain live without the parent-list link.
        slotRefs.put(ContainerSection.CRAFTING_OUT, new ArrayList<Slot>(inventorySlots.subList(0, 1)));
        slotRefs.put(ContainerSection.CRAFTING_IN, new ArrayList<Slot>(inventorySlots.subList(1, 5)));
        slotRefs.put(ContainerSection.ARMOR, new ArrayList<Slot>(inventorySlots.subList(5, 9)));
        slotRefs.put(ContainerSection.INVENTORY, new ArrayList<Slot>(inventorySlots.subList(9, 45)));
        slotRefs.put(ContainerSection.INVENTORY_NOT_HOTBAR, new ArrayList<Slot>(inventorySlots.subList(9, 36)));
        slotRefs.put(ContainerSection.INVENTORY_HOTBAR, new ArrayList<Slot>(inventorySlots.subList(36, 45)));
        slotRefs.put(ContainerSection.CHEST, getExtraSlots());
        
        return slotRefs;
    }
    
    public List<Slot> getExtraSlots(){
        return Collections.emptyList();
    }
    
}
