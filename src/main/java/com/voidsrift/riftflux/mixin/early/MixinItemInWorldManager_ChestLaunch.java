package com.voidsrift.riftflux.mixin.early;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.server.ChestLaunch;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.server.management.ItemInWorldManager;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Detects a server block activation that opened a container (vanilla,
 * FML openGui and BetterStorage all assign {@code openContainer}
 * synchronously) and hands the clicked block to {@link ChestLaunch}.
 * Only registered when chest launching is enabled.
 */
@Mixin(ItemInWorldManager.class)
public abstract class MixinItemInWorldManager_ChestLaunch {

    @WrapOperation(method = "activateBlockOrUseItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/block/Block;onBlockActivated(Lnet/minecraft/world/World;IIILnet/minecraft/entity/player/EntityPlayer;IFFF)Z"))
    private boolean riftflux$launchFromOpenedChest(Block block, World world, int x, int y, int z, EntityPlayer player,
                                                   int side, float hitX, float hitY, float hitZ,
                                                   Operation<Boolean> original) {
        final Container before = player.openContainer;
        final boolean result = original.call(block, world, x, y, z, player, side, hitX, hitY, hitZ);
        final Container after = player.openContainer;
        if (after != before && after != player.inventoryContainer && ModConfig.enableChestLaunch) {
            ChestLaunch.onChestOpened(world, x, y, z);
        }
        return result;
    }
}
