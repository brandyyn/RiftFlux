package com.voidsrift.riftflux.mixin.early;

import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityTracker;
import net.minecraft.entity.EntityTrackerEntry;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.IntHashMap;
import net.minecraft.world.chunk.Chunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Every chunk sent to a player made vanilla scan every tracked entity in the dimension to find the ones standing in
 * that chunk. The chunk already lists its entities, so look those up by ID instead: the cost per chunk goes from
 * "all tracked entities" to "entities in this chunk". On servers this runs for every chunk a moving player loads.
 */
@Mixin(EntityTracker.class)
public abstract class MixinEntityTracker_ChunkWatch {
    @Shadow
    private IntHashMap trackedEntityIDs;

    @Inject(method = "func_85172_a", at = @At("HEAD"), cancellable = true)
    private void riftflux$watchChunkEntities(EntityPlayerMP player, Chunk chunk, CallbackInfo ci) {
        ci.cancel();
        List[] lists = chunk.entityLists;
        for (int section = 0; section < lists.length; section++) {
            List list = lists[section];
            // Index loop re-reads size: start-tracking event handlers may add entities.
            for (int i = 0; i < list.size(); i++) {
                Entity entity = (Entity) list.get(i);
                if (entity == player
                        || entity.chunkCoordX != chunk.xPosition
                        || entity.chunkCoordZ != chunk.zPosition) {
                    continue;
                }
                EntityTrackerEntry entry = (EntityTrackerEntry) this.trackedEntityIDs.lookup(entity.getEntityId());
                if (entry != null && entry.myEntity == entity) {
                    entry.tryStartWachingThis(player);
                }
            }
        }
    }
}
