package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.bubblewand.BubbleWandContent;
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

/** Ports Supplementaries' BUBBLE_EAT effect instead of vanilla item-coloured food crumbs. */
@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer_SoapEatParticles {
    @Inject(method = "updateItemUse", at = @At("HEAD"), cancellable = true)
    private void riftflux$useSoapBubbleParticles(ItemStack stack, int iterations, CallbackInfo ci) {
        if (stack == null
                || stack.getItem() != BubbleWandContent.soap
                || stack.getItemUseAction() != EnumAction.eat) {
            return;
        }

        EntityPlayer player = (EntityPlayer)(Object)this;
        Random random = player.getRNG();
        for (int i = 0; i < Math.max(0, iterations); i++) {
            Vec3 velocity = Vec3.createVectorHelper(
                    (random.nextDouble() - 0.5D) * 0.08D,
                    0.04D + random.nextDouble() * 0.08D,
                    0.02D + random.nextDouble() * 0.04D
            );
            velocity.rotateAroundX(-player.rotationPitch * (float)Math.PI / 180.0F);
            velocity.rotateAroundY(-player.rotationYaw * (float)Math.PI / 180.0F);
            Vec3 origin = Vec3.createVectorHelper(
                    (random.nextDouble() - 0.5D) * 0.25D,
                    -0.18D + (random.nextDouble() - 0.5D) * 0.15D,
                    0.48D
            );
            origin.rotateAroundX(-player.rotationPitch * (float)Math.PI / 180.0F);
            origin.rotateAroundY(-player.rotationYaw * (float)Math.PI / 180.0F);
            origin = origin.addVector(player.posX, player.posY + player.getEyeHeight(), player.posZ);
            riftflux.proxy.spawnBubbleWandSuds(
                    player.worldObj,
                    origin.xCoord,
                    origin.yCoord,
                    origin.zCoord,
                    velocity.xCoord,
                    velocity.yCoord,
                    velocity.zCoord
            );
        }
        player.playSound(
                "random.eat",
                0.5F + 0.5F * random.nextInt(2),
                (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F
        );
        ci.cancel();
    }
}
