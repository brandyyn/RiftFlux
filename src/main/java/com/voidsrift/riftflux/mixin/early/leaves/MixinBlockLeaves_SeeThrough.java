package com.voidsrift.riftflux.mixin.early.leaves;

import net.minecraft.block.BlockLeaves;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Tree Climbing's leaf graphics patch: the graphics setting still picks the leaf texture, but the fancy face-culling flag
 * stays on so canopies are see-through from inside. Registered only when the module and SeeThroughLeaves are enabled.
 */
@Mixin(BlockLeaves.class)
public abstract class MixinBlockLeaves_SeeThrough {
    @Redirect(
            method = "setGraphicsLevel",
            at = @At(value = "FIELD", target = "Lnet/minecraft/block/BlockLeaves;field_150121_P:Z", opcode = org.objectweb.asm.Opcodes.PUTFIELD)
    )
    private void riftflux$keepSeeThrough(BlockLeaves self, boolean fancy) {
        ((com.voidsrift.riftflux.mixin.accessor.BlockLeavesBaseAccessor) self).riftflux$setSeeThrough(true);
    }
}
