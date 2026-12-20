package com.voidsrift.riftflux.mixin.early.leaves;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.voidsrift.riftflux.leaves.SolidLeaves;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemShears;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.ArrayList;

/**
 * Shearing a Magic Powder solid leaf drops it marked as infused, so placing it again keeps it solid. Shears drop
 * leaves through IShearable.onSheared rather than HarvestDropsEvent, so the drop list is marked here. Registered only
 * when MagicPowderSolidLeaves is enabled.
 */
@Mixin(ItemShears.class)
public abstract class MixinItemShears_SolidLeaves {
    @ModifyExpressionValue(method = "onBlockStartBreak", remap = false, at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/common/IShearable;onSheared(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/IBlockAccess;IIII)Ljava/util/ArrayList;",
            remap = false))
    private ArrayList<ItemStack> riftflux$markSolidLeaves(ArrayList<ItemStack> drops,
            @Local(argsOnly = true, ordinal = 0) int x, @Local(argsOnly = true, ordinal = 1) int y,
            @Local(argsOnly = true, ordinal = 2) int z, @Local(argsOnly = true) EntityPlayer player) {
        if (SolidLeaves.consumeBrokenSolid(player.worldObj, x, y, z)) {
            for (int i = 0; i < drops.size(); i++) SolidLeaves.markInfused(drops.get(i));
        }
        return drops;
    }
}
