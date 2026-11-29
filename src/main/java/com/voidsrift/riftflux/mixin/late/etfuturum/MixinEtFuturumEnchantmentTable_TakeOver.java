package com.voidsrift.riftflux.mixin.late.etfuturum;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityEnchantmentTable;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * TakeOverEnchantingTable with Et Futurum: its table block (enableNewEnchantingTable, which also replaces placed vanilla
 * tables) opens its own menu through its GUI handler, bypassing the vanilla displayGUIEnchantment path that RiftFlux
 * replaces. The block extends the vanilla table and keeps the vanilla tile entity, so activation is sent down the vanilla
 * path, which opens the RiftFlux container and menu. The handler is a vanilla override, named by MCP in development and
 * SRG in production, so both names are listed. Registered only when the take-over is on and Et Futurum is loaded.
 */
@Pseudo
@Mixin(targets = "ganymedes01.etfuturum.blocks.BlockNewEnchantmentTable", remap = false)
public abstract class MixinEtFuturumEnchantmentTable_TakeOver {
    @Inject(method = {"onBlockActivated", "func_149727_a"}, at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$openRiftFluxEnchanting(World world, int x, int y, int z, EntityPlayer player, int side,
            float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> cir) {
        if (!world.isRemote) {
            TileEntity tile = world.getTileEntity(x, y, z);
            // func_145921_b = has custom name, func_145919_a = custom name (no MCP names), as in the vanilla block.
            String name = tile instanceof TileEntityEnchantmentTable
                    && ((TileEntityEnchantmentTable) tile).func_145921_b()
                    ? ((TileEntityEnchantmentTable) tile).func_145919_a() : null;
            player.displayGUIEnchantment(x, y, z, name);
        }
        cir.setReturnValue(true);
    }
}
