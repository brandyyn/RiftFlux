package com.voidsrift.riftflux.mixin.early;

import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFire;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.IdentityHashMap;

@Mixin(BlockFire.class)
public abstract class MixinBlockFire_CompactFireData {
    @Shadow(remap = false)
    private IdentityHashMap<Block, ?> blockInfo;

    // MixinExtras runs this after EndlessIDs' constant modifier. Both arrays
    // are redundant once all reads use Forge's block-identity map.
    @ModifyExpressionValue(method = "<init>()V", at = @At(value = "CONSTANT", args = "intValue=4096"),
            require = 2, allow = 2)
    private static int riftflux$skipFireTableAllocation(int size) {
        return 0;
    }

    @Expression("?[?] = ?")
    @WrapOperation(method = "setFireInfo", at = @At("MIXINEXTRAS:EXPRESSION"),
            remap = false, require = 2, allow = 2)
    private void riftflux$skipFireTableWrite(int[] table, int id, int value, Operation<Void> original) {
        // Keep Forge's existing validation and the write to blockInfo.
    }

    @Inject(method = "rebuildFireInfo", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void riftflux$skipFireTableRebuild(CallbackInfo ci) {
        // The map is keyed by block identity, so numeric ID changes need no rebuild.
        ci.cancel();
    }

    @Inject(method = "getEncouragement", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void riftflux$readEncouragement(Block block, CallbackInfoReturnable<Integer> cir) {
        BlockFireInfoAccessor info = (BlockFireInfoAccessor) blockInfo.get(block);
        cir.setReturnValue(info == null ? 0 : info.riftflux$getEncouragement());
    }

    @Inject(method = "getFlammability", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void riftflux$readFlammability(Block block, CallbackInfoReturnable<Integer> cir) {
        BlockFireInfoAccessor info = (BlockFireInfoAccessor) blockInfo.get(block);
        cir.setReturnValue(info == null ? 0 : info.riftflux$getFlammability());
    }
}
