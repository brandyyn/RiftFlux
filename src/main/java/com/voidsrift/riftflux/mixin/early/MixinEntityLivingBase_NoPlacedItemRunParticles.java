package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.placeditem.BlockPlacedItem;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import tk.nukeduck.hearts.block.BlockHeartCrystal;

@Mixin(Entity.class)
public abstract class MixinEntityLivingBase_NoPlacedItemRunParticles {

    @Redirect(
            method = "onEntityUpdate()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;spawnParticle(Ljava/lang/String;DDDDDD)V"
            )
    )
    private void rf$redirectRunningParticle(
            World world,
            String name,
            double x, double y, double z,
            double motionX, double motionY, double motionZ
    ) {
        // Particles only exist on the client; on the server this call does nothing, so skip the block lookup too.
        if (!world.isRemote) {
            return;
        }
        Entity self = (Entity) (Object) this;
        int blockX = MathHelper.floor_double(self.posX);
        int blockY = MathHelper.floor_double(self.posY - 0.2D - self.yOffset);
        int blockZ = MathHelper.floor_double(self.posZ);
        Block block = world.getBlock(blockX, blockY, blockZ);
        // Placed items make no running particles (a placed heart crystal shows its coloured one); heart crystal
        // blocks use their colour. Forge 1.7.10 has no block hook for this, hence the redirect.
        if (block instanceof BlockPlacedItem) {
            ((BlockPlacedItem) block).addRunningEffects(world, blockX, blockY, blockZ, self);
            return;
        }
        if (block instanceof BlockHeartCrystal
                && ((BlockHeartCrystal) block).addRunningEffects(world, blockX, blockY, blockZ, self)) {
            return;
        }
        world.spawnParticle(name, x, y, z, motionX, motionY, motionZ);
    }

}
