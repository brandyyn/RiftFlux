package com.voidsrift.riftflux.mixin.early;

import java.util.Set;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.voidsrift.riftflux.mixin.accessor.EntityTrackerAccessor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityTrackerEntry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S29PacketSoundEffect;
import net.minecraft.world.IWorldAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldManager;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Server entity sounds (idle, hurt, death, steps) were sent by looping over every online player in every dimension.
 * The entity's tracker entry already holds the players near enough to see it, so when the sound's hearing radius
 * (16 blocks, or 16 x volume when louder) fits inside the entity's tracking range, only those players are checked, with
 * vanilla's exact distance test, and an untracked entity's sound sends nothing. Louder sounds, players' own sounds,
 * untracked entity types and other IWorldAccess listeners keep the vanilla path.
 */
@Mixin(World.class)
public abstract class MixinWorld_EntitySounds {
    @WrapOperation(method = "playSoundAtEntity", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/IWorldAccess;playSound(Ljava/lang/String;DDDFF)V"))
    private void riftflux$trackerSound(IWorldAccess access, String name, double x, double y, double z, float volume,
            float pitch, Operation<Void> original, @Local(argsOnly = true) Entity entity) {
        World self = (World) (Object) this;
        if (!(access instanceof WorldManager) || entity instanceof EntityPlayer || !(self instanceof WorldServer)) {
            original.call(access, name, x, y, z, volume, pitch);
            return;
        }
        double range = volume > 1.0F ? (double) (16.0F * volume) : 16.0D;
        EntityTrackerEntry entry = (EntityTrackerEntry) ((EntityTrackerAccessor) ((WorldServer) self).getEntityTracker())
                .riftflux$getTrackedEntityIDs().lookup(entity.getEntityId());
        // Tracking covers a square of blocksDistanceThreshold around the entity's last sent position (within a fraction of
        // a block of its real one; one block of margin covers that), which then contains the hearing sphere.
        if (entry == null || range + 1.0D > entry.blocksDistanceThreshold) {
            original.call(access, name, x, y, z, volume, pitch);
            return;
        }
        @SuppressWarnings("unchecked")
        Set<EntityPlayerMP> players = entry.trackingPlayers;
        if (players.isEmpty()) {
            return;
        }
        double rangeSq = range * range;
        S29PacketSoundEffect packet = null;
        for (EntityPlayerMP player : players) {
            double dx = x - player.posX;
            double dy = y - player.posY;
            double dz = z - player.posZ;
            if (dx * dx + dy * dy + dz * dz < rangeSq) {
                if (packet == null) {
                    packet = new S29PacketSoundEffect(name, x, y, z, volume, pitch);
                }
                player.playerNetServerHandler.sendPacket(packet);
            }
        }
    }
}
