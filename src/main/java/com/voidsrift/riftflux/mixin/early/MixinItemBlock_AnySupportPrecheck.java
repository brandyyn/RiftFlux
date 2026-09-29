package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.RFPlantContext;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Scopes the client placement precheck the same way as the actual ItemBlock use. */
@Mixin(ItemBlock.class)
public abstract class MixinItemBlock_AnySupportPrecheck {

    @Redirect(method = "func_150936_a", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/World;canPlaceEntityOnSide(Lnet/minecraft/block/Block;IIIZILnet/minecraft/entity/Entity;Lnet/minecraft/item/ItemStack;)Z"))
    private boolean riftflux$checkPlayerPlacementSupport(World world, Block block,
                                                        int x, int y, int z,
                                                        boolean ignoreCollision, int side,
                                                        Entity entity, ItemStack stack) {
        if (!ModConfig.allowPlantsOnAnyBlock && !ModConfig.allowTorchesOnAnyBlock) {
            return world.canPlaceEntityOnSide(block, x, y, z, ignoreCollision, side, entity, stack);
        }

        // PlayerControllerMP runs this check before onItemUse and before sending
        // the placement packet. It must see the same support rules as onItemUse.
        RFPlantContext.beginItemBlockPlacement();
        try {
            return world.canPlaceEntityOnSide(block, x, y, z, ignoreCollision, side, entity, stack);
        } finally {
            RFPlantContext.endItemBlockPlacement();
        }
    }
}
