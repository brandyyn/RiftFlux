package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.riftflux;
import java.util.Random;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tk.nukeduck.hearts.HeartColorData;
import tk.nukeduck.hearts.item.ItemHeartCrystal;

/** Replaces vanilla red icon-crack crumbs with icon-crack particles coloured from the eaten crystal. */
@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer_HeartEatParticles {
    @Inject(method = "updateItemUse", at = @At("HEAD"), cancellable = true)
    private void riftflux$useColoredHeartItemParticles(ItemStack stack, int iterations, CallbackInfo ci) {
        if (stack == null
                || !(stack.getItem() instanceof ItemHeartCrystal)
                || stack.getItemUseAction() != EnumAction.eat) {
            return;
        }

        EntityPlayer player = (EntityPlayer)(Object)this;
        if (!player.worldObj.isRemote) {
            // Let the server keep vanilla particle broadcasting for other clients.
            return;
        }
        Random random = player.getRNG();
        int color = HeartColorData.getParticleColor(HeartColorData.getColor(stack));
        for (int i = 0; i < Math.max(0, iterations); ++i) {
            Vec3 velocity = Vec3.createVectorHelper(
                    ((double)random.nextFloat() - 0.5D) * 0.1D,
                    random.nextDouble() * 0.1D + 0.1D,
                    0.0D
            );
            velocity.rotateAroundX(-player.rotationPitch * (float)Math.PI / 180.0F);
            velocity.rotateAroundY(-player.rotationYaw * (float)Math.PI / 180.0F);
            Vec3 origin = Vec3.createVectorHelper(
                    ((double)random.nextFloat() - 0.5D) * 0.3D,
                    (double)(-random.nextFloat()) * 0.6D - 0.3D,
                    0.6D
            );
            origin.rotateAroundX(-player.rotationPitch * (float)Math.PI / 180.0F);
            origin.rotateAroundY(-player.rotationYaw * (float)Math.PI / 180.0F);
            origin = origin.addVector(player.posX, player.posY + player.getEyeHeight(), player.posZ);
            riftflux.proxy.spawnColoredHeartItemParticle(
                    player.worldObj,
                    origin.xCoord,
                    origin.yCoord,
                    origin.zCoord,
                    velocity.xCoord,
                    velocity.yCoord + 0.05D,
                    velocity.zCoord,
                    stack.getItem(),
                    stack.getItemDamage(),
                    color
            );
        }
        player.playSound(
                "random.eat",
                0.5F + 0.5F * (float)random.nextInt(2),
                (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F
        );
        ci.cancel();
    }
}
