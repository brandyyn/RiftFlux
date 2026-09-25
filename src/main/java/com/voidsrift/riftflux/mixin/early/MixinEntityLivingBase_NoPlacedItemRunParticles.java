package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.placeditem.BlockPlacedItem;
import com.voidsrift.riftflux.placeditem.TilePlacedItem;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import tk.nukeduck.hearts.block.BlockHeartCrystal;
import tk.nukeduck.hearts.item.ItemHeartCrystal;
import com.voidsrift.riftflux.riftflux;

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
        Entity self = (Entity) (Object) this;
        int blockX = MathHelper.floor_double(self.posX);
        int blockY = MathHelper.floor_double(self.posY - 0.2D - self.yOffset);
        int blockZ = MathHelper.floor_double(self.posZ);
        Block block = world.getBlock(blockX, blockY, blockZ);

        if (block instanceof BlockHeartCrystal && world.isRemote) {
            ItemStack stack = ((BlockHeartCrystal) block).getColoredStack(world, blockX, blockY, blockZ);
            if (stack != null) {
                riftflux.proxy.spawnColoredHeartBlockParticle(
                        world, x, y, z, motionX, motionY, motionZ, stack
                );
                return;
            }
        }

        if (block instanceof BlockPlacedItem) {
            ItemStack stack = getPlacedStack(world, blockX, blockY, blockZ);
            if (world.isRemote && stack != null && stack.getItem() instanceof ItemHeartCrystal) {
                riftflux.proxy.spawnColoredHeartBlockParticle(
                        world, x, y, z, motionX, motionY, motionZ, stack
                );
            }
            return;
        }

        world.spawnParticle(name, x, y, z, motionX, motionY, motionZ);
    }

    private static ItemStack getPlacedStack(World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TilePlacedItem) {
            return ((TilePlacedItem) te).getStack();
        }
        return null;
    }
}
