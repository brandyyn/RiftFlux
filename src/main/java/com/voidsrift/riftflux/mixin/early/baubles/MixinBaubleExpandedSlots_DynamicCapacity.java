package com.voidsrift.riftflux.mixin.early.baubles;

import baubles.api.expanded.BaubleExpandedSlots;
import com.voidsrift.riftflux.baubles.BaubleSlotRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import java.util.ArrayList;

/** Replaces Baubles Expanded's fixed 20-slot registry with Rift Flux's table. */
@Mixin(value = BaubleExpandedSlots.class, remap = false)
public abstract class MixinBaubleExpandedSlots_DynamicCapacity {
    @Overwrite
    public static boolean tryRegisterType(String type) {
        return BaubleSlotRegistry.tryRegisterType(type);
    }

    @Overwrite
    public static boolean tryAssignSlotsUpToMinimum(String type, int minimum) {
        return BaubleSlotRegistry.tryAssignSlotsUpToMinimum(type, minimum);
    }

    @Overwrite
    public static boolean tryUnassignSlotsDownToMaximum(String type, int maximum) {
        return BaubleSlotRegistry.tryUnassignSlotsDownToMaximum(type, maximum);
    }

    @Overwrite
    public static boolean tryAssignSlotOfType(String type) {
        return BaubleSlotRegistry.tryAssignSlotOfType(type);
    }

    @Overwrite
    public static boolean tryUnassignSlotOfType(String type) {
        return BaubleSlotRegistry.tryUnassignSlotOfType(type);
    }

    @Overwrite
    public static int totalCurrentlyAssignedSlotsOfType(String type) {
        return BaubleSlotRegistry.totalCurrentlyAssignedSlotsOfType(type);
    }

    @Overwrite
    public static int[] getIndexesOfAssignedSlotsOfType(String type) {
        return BaubleSlotRegistry.getIndexesOfAssignedSlotsOfType(type);
    }

    @Overwrite
    public static boolean isTypeRegistered(String type) {
        return BaubleSlotRegistry.isTypeRegistered(type);
    }

    @Overwrite
    public static int slotsCurrentlyUsed() {
        return BaubleSlotRegistry.slotsCurrentlyUsed();
    }

    @Overwrite
    public static int slotsCurrentlyUnused() {
        return BaubleSlotRegistry.slotsCurrentlyUnused();
    }

    @Overwrite
    public static String getSlotType(int index) {
        return BaubleSlotRegistry.getSlotType(index);
    }

    @Overwrite
    public static int getIndexOfTypeInRegisteredTypes(String type) {
        return BaubleSlotRegistry.getIndexOfTypeInRegisteredTypes(type);
    }

    @Overwrite
    public static ArrayList<String> getCurrentlyRegisteredTypes() {
        return BaubleSlotRegistry.getCurrentlyRegisteredTypes();
    }

    @Overwrite
    public static String[] getCurrentSlotAssignments() {
        return BaubleSlotRegistry.getCurrentSlotAssignments();
    }

    @Overwrite
    public static void overrideSlots(String[] assignments) {
        BaubleSlotRegistry.overrideSlots(assignments);
    }
}
