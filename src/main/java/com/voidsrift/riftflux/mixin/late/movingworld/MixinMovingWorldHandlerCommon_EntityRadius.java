package com.voidsrift.riftflux.mixin.late.movingworld;

import com.voidsrift.riftflux.compat.MovingWorldShips;
import com.voidsrift.riftflux.optimization.LargeEntityIndex;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * {@code IndexLargeEntities}: MovingWorld sets {@code World.MAX_ENTITY_RADIUS} to its ship size plus 2 and never lowers
 * it, which widens every entity box search in every world. Keep the radius and index the ship instead; box searches
 * add indexed entities that their chunk scan missed (see {@link LargeEntityIndex}).
 */
@Pseudo
@Mixin(targets = "darkevilmac.movingworld.common.entity.MovingWorldHandlerCommon", remap = false)
public abstract class MixinMovingWorldHandlerCommon_EntityRadius {
    @Redirect(
            method = "onChunkUpdate",
            at = @At(value = "FIELD", target = "Lnet/minecraft/world/World;MAX_ENTITY_RADIUS:D",
                    opcode = Opcodes.PUTSTATIC, remap = false),
            remap = false, require = 1, allow = 1)
    private void riftflux$indexShipInsteadOfRadius(double radius) {
        LargeEntityIndex.markLarge(MovingWorldShips.ship(this));
    }
}
