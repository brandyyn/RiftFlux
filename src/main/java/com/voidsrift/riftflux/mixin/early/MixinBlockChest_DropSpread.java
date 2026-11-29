package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.optimization.ItemDropSpreadController;
import net.minecraft.block.BlockChest;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockFurnace;
import net.minecraft.block.BlockHopper;
import net.minecraft.block.BlockBrewingStand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.world.World;
import java.util.Random;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Compresses chest and machine-inventory ejection positions. Priority must exceed BugTorch's
 * priority-1000 breakBlock overwrite so Mixin permits these redirects into its replacement body.
 */
@Mixin(value = {BlockChest.class, BlockDispenser.class, BlockHopper.class, BlockFurnace.class, BlockBrewingStand.class},
        priority = 2000)
public abstract class MixinBlockChest_DropSpread {
    @Redirect(
            method = "breakBlock(Lnet/minecraft/world/World;IIILnet/minecraft/block/Block;I)V",
            at = @At(value = "INVOKE", target = "Ljava/util/Random;nextFloat()F", ordinal = 0))
    private float riftflux$compressChestDropX(Random random) {
        return ItemDropSpreadController.compressHorizontalRandom(random.nextFloat());
    }

    @Redirect(
            method = "breakBlock(Lnet/minecraft/world/World;IIILnet/minecraft/block/Block;I)V",
            at = @At(value = "INVOKE", target = "Ljava/util/Random;nextFloat()F", ordinal = 1))
    private float riftflux$compressChestDropY(Random random) {
        return ItemDropSpreadController.compressVerticalRandom(random.nextFloat());
    }

    @Redirect(
            method = "breakBlock(Lnet/minecraft/world/World;IIILnet/minecraft/block/Block;I)V",
            at = @At(value = "INVOKE", target = "Ljava/util/Random;nextFloat()F", ordinal = 2))
    private float riftflux$compressChestDropZ(Random random) {
        return ItemDropSpreadController.compressHorizontalRandom(random.nextFloat());
    }

    @Redirect(
            method = "breakBlock(Lnet/minecraft/world/World;IIILnet/minecraft/block/Block;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;spawnEntityInWorld(Lnet/minecraft/entity/Entity;)Z"))
    private boolean riftflux$applyContainerDropMotion(World world, Entity entity) {
        if (entity instanceof EntityItem) {
            ItemDropSpreadController.applyBlockDropMotion((EntityItem) entity);
        }
        return world.spawnEntityInWorld(entity);
    }
}
