package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.tweaks.ladder.FloatingLadderEvents;
import com.voidsrift.riftflux.tweaks.ladder.HangingVineEvents;
import com.voidsrift.riftflux.tweaks.ladder.RiftFluxLadderContent;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLadder;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemBlock.class)
public abstract class MixinItemBlock_NoLadderStackPlacement {
    @Shadow @org.spongepowered.asm.mixin.Final public Block field_150939_a;

    @Inject(method = "func_150936_a", at = @At("HEAD"), cancellable = true)
    private void riftflux$sendExtensionInteraction(World world, int x, int y, int z, int side,
            EntityPlayer player, ItemStack stack, CallbackInfoReturnable<Boolean> result) {
        if (ModConfig.extendLaddersDownward && field_150939_a == RiftFluxLadderContent.extensionBlock()
                && (!ModConfig.floatingLaddersRequireSneak || player.isSneaking())
                && FloatingLadderEvents.isColumnLadder(world.getBlock(x, y, z))) {
            // The client checks item placement before sending the block interaction.
            // The server extension handler validates and places at the column bottom.
            result.setReturnValue(true);
            return;
        }
        if (riftflux$extendsVine(world, x, y, z, player)) result.setReturnValue(true);
    }

    private boolean riftflux$extendsVine(World world, int x, int y, int z, EntityPlayer player) {
        return ModConfig.enableHangingVines && ModConfig.extendVinesDownward
                && (!ModConfig.hangingVinesRequireSneak || player.isSneaking())
                && HangingVineEvents.isMatchingVine(world.getBlock(x, y, z), field_150939_a);
    }

    @Inject(method = "onItemUse", at = @At("HEAD"), cancellable = true)
    private void riftflux$preventDirectLadderStack(ItemStack stack, EntityPlayer player, World world,
            int x, int y, int z, int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> result) {
        if (((field_150939_a == Blocks.ladder && ModConfig.useVanillaHangingLadders)
                || field_150939_a == RiftFluxLadderContent.floatingLadderBlock)
                && world.getBlock(x, y, z) instanceof BlockLadder) {
            result.setReturnValue(false);
        } else if (riftflux$extendsVine(world, x, y, z, player)) {
            // The server extension handler places at the column bottom; do not replace the clicked vine.
            result.setReturnValue(false);
        }
    }
}
