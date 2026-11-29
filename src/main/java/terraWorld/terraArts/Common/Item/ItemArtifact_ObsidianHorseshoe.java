package terraWorld.terraArts.Common.Item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

/** Fire-block and burning immunity is applied through AccessoryLoadout.FIRE_CLEANSE. */
public class ItemArtifact_ObsidianHorseshoe extends ItemArtifact {
    @Override
    public float setFallDistance(ItemStack stack, EntityPlayer player, float distance) {
        return 0.0F;
    }
}
