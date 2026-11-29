package com.voidsrift.riftflux.mixin.early;

import java.util.ArrayList;
import java.util.List;

import com.voidsrift.riftflux.compat.HiddenPlayerCompat;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Shared player lookup ({@code OptimizedPlayerQueries}). Every "players in this box" search (getEntitiesWithinAABB,
 * findNearestEntityWithinAABB and selectEntitiesWithinAABB with a player class) is answered from the world's player
 * list instead of scanning every entity in the surrounding chunks. This is the path used by "look at player" and
 * "avoid player" AI on nearly every mob, spawners and despawn checks in many mods, and our own features.
 *
 * <p>Same result as vanilla: players that are in the world's chunk lists, of the requested class, intersecting the
 * box, and accepted by the selector (Et Futurum's spectator filter is already applied to that argument). Cancelling
 * at HEAD skips other mods' injections into this method's body, so their hidden-player rules are applied through
 * {@link HiddenPlayerCompat}.
 */
@Mixin(World.class)
public abstract class MixinWorld_PlayerQueries {
    @Shadow
    public List playerEntities;

    @Inject(method = "selectEntitiesWithinAABB", at = @At("HEAD"), cancellable = true)
    private void riftflux$playersFromList(
            Class type, AxisAlignedBB box, IEntitySelector selector, CallbackInfoReturnable<List> cir) {
        if (!EntityPlayer.class.isAssignableFrom(type)) {
            return;
        }
        List players = this.playerEntities;
        ArrayList result = new ArrayList();
        for (int i = 0; i < players.size(); i++) {
            EntityPlayer player = (EntityPlayer) players.get(i);
            if (player.addedToChunk
                    && type.isAssignableFrom(player.getClass())
                    && player.boundingBox.intersectsWith(box)
                    && (selector == null || selector.isEntityApplicable(player))
                    && !HiddenPlayerCompat.isHidden(player)) {
                result.add(player);
            }
        }
        cir.setReturnValue(result);
    }
}
