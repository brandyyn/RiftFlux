package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.loot.InventoryPetsDungeonLootEntry;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.WeightedRandomChestContent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

@Mixin(WeightedRandomChestContent.class)
public abstract class MixinWeightedRandomChestContent_InventoryPets {
    @Inject(method = "generateChestContents", at = @At("RETURN"))
    private static void riftflux$generateInventoryPet(
            Random random,
            WeightedRandomChestContent[] contents,
            IInventory inventory,
            int count,
            CallbackInfo ci) {
        if (InventoryPetsDungeonLootEntry.isPresent(contents)) {
            InventoryPetsDungeonLootEntry.tryGenerate(random, inventory);
        }
    }
}
