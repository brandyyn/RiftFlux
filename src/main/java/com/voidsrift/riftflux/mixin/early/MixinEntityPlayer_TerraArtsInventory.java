package com.voidsrift.riftflux.mixin.early;

import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import terraWorld.terraArts.Common.Inventory.IArtifactInventoryHolder;
import terraWorld.terraArts.Common.Inventory.InventoryArtifacts;

/** Per-player slot for the server-side TerraArts accessory cache. */
@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer_TerraArtsInventory implements IArtifactInventoryHolder {
    @Unique
    private InventoryArtifacts riftflux$artifactInventory;

    @Override
    public InventoryArtifacts riftflux$getArtifactInventory() {
        return riftflux$artifactInventory;
    }

    @Override
    public void riftflux$setArtifactInventory(InventoryArtifacts inventory) {
        riftflux$artifactInventory = inventory;
    }
}
