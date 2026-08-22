package terraWorld.terraArts.Common.Item;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
public class ItemArtifact_SandstormInABaloon extends ItemArtifact {
    @Override public float setFallDistance(ItemStack stack, EntityPlayer player, float distance) { return Math.max(0.0F, distance - 2.0F); }
}
