package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.RFPlantContext;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemSeeds;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemSeeds.class)
public abstract class MixinItemSeeds_AnySupport {

    @Shadow private Block field_150925_a;
    @Shadow private Block soilBlockID;

    @Inject(method = "onItemUse", at = @At("HEAD"), cancellable = true)
    private void riftflux$plantOnAnySupport(ItemStack stack, EntityPlayer player, World world,
                                           int x, int y, int z, int side,
                                           float hitX, float hitY, float hitZ,
                                           CallbackInfoReturnable<Boolean> cir) {
        if (!ModConfig.allowPlantsOnAnyBlock || side != 1 || player == null || world == null
                || !(this.field_150925_a instanceof BlockBush)) {
            return;
        }

        Block support = world.getBlock(x, y, z);
        if (support == null || support == Blocks.air || support == this.soilBlockID) {
            return;
        }

        int plantY = y + 1;
        if (!player.canPlayerEdit(x, plantY, z, side, stack)
                || !world.isAirBlock(x, plantY, z)) {
            return;
        }

        RFPlantContext.beginItemBlockPlacement();
        try {
            if (!this.field_150925_a.canPlaceBlockAt(world, x, plantY, z)
                    || !world.setBlock(x, plantY, z, this.field_150925_a, 0, 3)) {
                cir.setReturnValue(false);
                return;
            }
            RFPlantContext.markPlayerPlaced(world, x, plantY, z);
        } finally {
            RFPlantContext.endItemBlockPlacement();
        }

        if (!player.capabilities.isCreativeMode) {
            --stack.stackSize;
        }
        cir.setReturnValue(true);
    }
}
