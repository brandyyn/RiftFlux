package com.voidsrift.riftflux.mixin.early.respawnhistory;

import com.voidsrift.riftflux.respawnhistory.RespawnHistory;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.management.ServerConfigurationManager;
import net.minecraft.util.ChunkCoordinates;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Death respawns pick the newest working point from the player's history; loaded only while Respawn History is
 * enabled. Covers every caller of {@code respawnPlayer}, including RiftFlux's hardcore respawn packet. Returning from
 * the End ({@code conqueredEnd}) keeps vanilla behaviour.
 */
@Mixin(ServerConfigurationManager.class)
public abstract class MixinServerConfigurationManager_RespawnHistory {
    /** The re-entered call for a different dimension must not resolve again. */
    @Unique
    private static boolean riftflux$resolving;

    @Inject(method = "respawnPlayer", at = @At("HEAD"), cancellable = true)
    private void riftflux$chooseRespawnPoint(EntityPlayerMP player, int dimension, boolean conqueredEnd,
            CallbackInfoReturnable<EntityPlayerMP> cir) {
        if (conqueredEnd || riftflux$resolving) {
            return;
        }
        int chosen = RespawnHistory.resolve(player, dimension);
        if (chosen == dimension) {
            return;
        }
        riftflux$resolving = true;
        try {
            cir.setReturnValue(((ServerConfigurationManager) (Object) this).respawnPlayer(player, chosen, false));
        } finally {
            riftflux$resolving = false;
        }
    }

    /** Vanilla re-applies the spawn point to the new player entity; that is not a newly set point. */
    @Redirect(method = "respawnPlayer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/entity/player/EntityPlayerMP;setSpawnChunk(Lnet/minecraft/util/ChunkCoordinates;Z)V"))
    private void riftflux$reapplySpawnQuietly(EntityPlayerMP player, ChunkCoordinates coordinates, boolean forced) {
        RespawnHistory.setSpawnQuietly(player, coordinates, forced, player.dimension);
    }
}
