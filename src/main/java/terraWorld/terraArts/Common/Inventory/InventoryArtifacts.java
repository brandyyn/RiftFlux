package terraWorld.terraArts.Common.Inventory;

import baubles.api.BaublesApi;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import terraWorld.terraArts.Utils.TAUtils;

/**
 * Cached view of the player's TerraArts-only Baubles Expanded slots.
 *
 * The Baubles inventory owns storage, persistence, syncing, and slot
 * validation. This class only caches the derived effect flags so TerraArts
 * systems do not rescan every slot for every effect check.
 */
public final class InventoryArtifacts {
    private final EntityPlayer player;
    private final AccessoryLoadout loadout = new AccessoryLoadout();
    private final TAPlayerState state = new TAPlayerState();
    private boolean dirty = true;

    public InventoryArtifacts(EntityPlayer player) {
        this.player = player;
    }

    public boolean belongsTo(EntityPlayer other) {
        return player == other && player != null && other != null && player.worldObj == other.worldObj;
    }

    public AccessoryLoadout getLoadout() {
        if (dirty) {
            IInventory baubles = player == null ? null : BaublesApi.getBaubles(player);
            loadout.rebuild(baubles);
            dirty = false;
            if (player != null && player.worldObj != null) {
                TAUtils.onInventoryChanged(player, this);
            }
        }
        return loadout;
    }

    public TAPlayerState state() {
        return state;
    }

    public void invalidate() {
        dirty = true;
        loadout.clear();
    }
}
