package terraWorld.terraArts.Common.Item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import terraWorld.terraArts.Common.Entity.EntityFallingStar;
import terraWorld.terraArts.Common.Inventory.AccessoryLoadout;
import terraWorld.terraArts.Utils.TAUtils;

public class ItemArtifact_StarCloak extends ItemArtifact {
    @Override
    public float setDamage(ItemStack stack, EntityPlayer player, float amount) {
        // Star Veil already drops the volley; do not double it.
        if (!TAUtils.getInventory(player).getLoadout().has(AccessoryLoadout.STAR_VEIL)) {
            EntityFallingStar.spawnVolley(player);
        }
        return amount;
    }
}
