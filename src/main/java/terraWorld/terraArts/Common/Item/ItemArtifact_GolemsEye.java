package terraWorld.terraArts.Common.Item;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.WorldServer;

public class ItemArtifact_GolemsEye extends ItemArtifact {
    @Override
    public float setDamageOnAttack(ItemStack stack, EntityPlayer player, EntityLivingBase target, float amount) {
        if (player.worldObj.rand.nextFloat() >= 0.3F) return amount;
        // This runs on the server, where World#spawnParticle does nothing.
        // One particle packet carries the whole 20-particle burst to clients.
        if (target.worldObj instanceof WorldServer) {
            ((WorldServer) target.worldObj).func_147487_a("magicCrit",
                    target.posX, target.posY + 1.0D, target.posZ, 20, 0.25D, 0.25D, 0.25D, 0.0D);
        }
        return amount * 2.0F;
    }
}
