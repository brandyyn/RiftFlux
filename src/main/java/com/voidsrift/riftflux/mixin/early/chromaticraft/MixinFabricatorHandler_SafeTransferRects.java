package com.voidsrift.riftflux.mixin.early.chromaticraft;

import Reika.ChromatiCraft.ModInterface.NEI.FabricatorHandler;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.inventory.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.objectweb.asm.Opcodes;

/**
 * ChromatiCraft constructs this NEI handler from NEIChromaConfig's static
 * initializer. TemplateRecipeHandler invokes loadTransferRects from its
 * constructor, before Minecraft has a client player, but FabricatorHandler
 * assumes the player is already present.
 */
@Mixin(value = FabricatorHandler.class, remap = false)
public abstract class MixinFabricatorHandler_SafeTransferRects {

    @Redirect(
            method = "loadTransferRects",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/entity/EntityClientPlayerMP;openContainer:Lnet/minecraft/inventory/Container;",
                    opcode = Opcodes.GETFIELD,
                    remap = false
            ),
            remap = false
    )
    private static Container riftflux$readOpenContainerOrNull(EntityClientPlayerMP player) {
        // During the handler constructor there is no client player yet. Treat
        // that as no active Fabricator GUI so the original method can still
        // register its transfer rectangle instead of dereferencing null.
        return player == null ? null : player.openContainer;
    }
}
