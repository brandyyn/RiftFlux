package terraWorld.terraArts.Common.Item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import terraWorld.terraArts.Common.Entity.EntityFallingStar;

public class ItemArtifact_StarVeil extends ItemArtifact {
    @Override
    public float setDamage(ItemStack stack, EntityPlayer player, float amount) {
        player.hurtResistantTime = 60;
        player.hurtTime = 60;
        EntityFallingStar.spawnVolley(player);
        return amount;
    }
}
