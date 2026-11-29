package terraWorld.terraArts.Common.Inventory;

/**
 * Implemented on EntityPlayer by MixinEntityPlayer_TerraArtsInventory so the
 * server reaches a player's cached accessory inventory with a field read
 * instead of a UUID-keyed map lookup.  The field belongs to the player
 * object, so respawn and dimension clones start empty automatically.
 */
public interface IArtifactInventoryHolder {
    InventoryArtifacts riftflux$getArtifactInventory();

    void riftflux$setArtifactInventory(InventoryArtifacts inventory);
}
