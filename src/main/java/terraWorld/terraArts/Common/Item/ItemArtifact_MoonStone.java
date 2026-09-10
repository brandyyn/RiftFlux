package terraWorld.terraArts.Common.Item;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import terraWorld.terraArts.Common.Item.ItemArtifact;

public class ItemArtifact_MoonStone
extends ItemArtifact {
    @Override
    public float setDamage(ItemStack par1ItemStack, EntityPlayer p, float am) {
        return p.worldObj.isDaytime() ? am : am / 1.5f;
    }
}
