package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.enchanting.RFContainerEnchantment;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ContainerEnchantment;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The enchanting table menu opens RiftFlux's 1.8-style container (TakeOverEnchantingTable). */
@Mixin(EntityPlayerMP.class)
public abstract class MixinEntityPlayerMP_EnchantTable {
    @Redirect(method = "displayGUIEnchantment", at = @At(value = "NEW",
            target = "(Lnet/minecraft/entity/player/InventoryPlayer;Lnet/minecraft/world/World;III)Lnet/minecraft/inventory/ContainerEnchantment;"),
            require = 1)
    private ContainerEnchantment riftflux$openRiftFluxEnchanting(InventoryPlayer inventory, World world, int x, int y, int z) {
        return new RFContainerEnchantment(inventory, world, x, y, z);
    }
}
