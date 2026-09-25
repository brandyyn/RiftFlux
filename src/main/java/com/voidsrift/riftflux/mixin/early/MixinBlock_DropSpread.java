package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.optimization.ItemDropSpreadController;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.world.World;
import java.util.Random;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Compresses vanilla Block.dropBlockAsItem's random spawn position. */
@Mixin(Block.class)
public abstract class MixinBlock_DropSpread {
    @Redirect(
            method = "dropBlockAsItem(Lnet/minecraft/world/World;IIILnet/minecraft/item/ItemStack;)V",
            at = @At(value = "INVOKE", target = "Ljava/util/Random;nextFloat()F", ordinal = 0))
    private float riftflux$compressBlockDropX(Random random) {
        return ItemDropSpreadController.compressHorizontalRandom(random.nextFloat());
    }

    @Redirect(
            method = "dropBlockAsItem(Lnet/minecraft/world/World;IIILnet/minecraft/item/ItemStack;)V",
            at = @At(value = "INVOKE", target = "Ljava/util/Random;nextFloat()F", ordinal = 1))
    private float riftflux$compressBlockDropY(Random random) {
        return ItemDropSpreadController.compressVerticalRandom(random.nextFloat());
    }

    @Redirect(
            method = "dropBlockAsItem(Lnet/minecraft/world/World;IIILnet/minecraft/item/ItemStack;)V",
            at = @At(value = "INVOKE", target = "Ljava/util/Random;nextFloat()F", ordinal = 2))
    private float riftflux$compressBlockDropZ(Random random) {
        return ItemDropSpreadController.compressHorizontalRandom(random.nextFloat());
    }

    @Redirect(
            method = "dropBlockAsItem(Lnet/minecraft/world/World;IIILnet/minecraft/item/ItemStack;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnEntityInWorld(Lnet/minecraft/entity/Entity;)Z"))
    private boolean riftflux$applyBlockDropMotion(World world, Entity entity) {
        if (entity instanceof EntityItem) {
            ItemDropSpreadController.applyBlockDropMotion((EntityItem) entity);
        }
        return world.spawnEntityInWorld(entity);
    }
}
