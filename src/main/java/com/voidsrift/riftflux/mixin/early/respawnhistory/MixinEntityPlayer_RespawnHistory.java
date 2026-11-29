package com.voidsrift.riftflux.mixin.early.respawnhistory;

import com.voidsrift.riftflux.respawnhistory.RespawnHistory;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChunkCoordinates;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Records every spawn point a player sets; loaded only while Respawn History is enabled. */
@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer_RespawnHistory {
    /** Outside the Overworld the two-argument form delegates to the dimension form, which records it. */
    @Inject(method = "setSpawnChunk(Lnet/minecraft/util/ChunkCoordinates;Z)V", at = @At("HEAD"))
    private void riftflux$recordSpawn(ChunkCoordinates coordinates, boolean forced, CallbackInfo ci) {
        EntityPlayer player = (EntityPlayer) (Object) this;
        if (player.dimension == 0) {
            RespawnHistory.onSpawnSet(player, coordinates, forced, 0);
        }
    }

    @Inject(method = "setSpawnChunk(Lnet/minecraft/util/ChunkCoordinates;ZI)V", at = @At("HEAD"), remap = false)
    private void riftflux$recordSpawnInDimension(ChunkCoordinates coordinates, boolean forced, int dimension,
            CallbackInfo ci) {
        RespawnHistory.onSpawnSet((EntityPlayer) (Object) this, coordinates, forced, dimension);
    }
}
