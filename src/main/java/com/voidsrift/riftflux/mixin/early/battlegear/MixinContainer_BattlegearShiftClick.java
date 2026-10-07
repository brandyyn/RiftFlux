package com.voidsrift.riftflux.mixin.early.battlegear;

import mods.battlegear2.gui.WeaponSlot;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;

/** Keeps automatic inventory transfers out of the appended weapon-slot range. */
@Mixin(Container.class)
public abstract class MixinContainer_BattlegearShiftClick {
    @Shadow public List inventorySlots;

    @ModifyVariable(method = "mergeItemStack", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private int rf$excludeWeaponDestinations(int end, ItemStack stack, int start, int originalEnd,
            boolean reverse) {
        // Both ContainerBattle and our inventory bridge append their weapon
        // slots after ordinary storage. Trim only that tail from the transfer
        // range; manual slot clicks and transfers out are unaffected.
        while (end > start && (Slot) inventorySlots.get(end - 1) instanceof WeaponSlot) {
            --end;
        }
        return end;
    }
}
