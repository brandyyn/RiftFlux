package com.voidsrift.riftflux.mixin.early;

import java.util.Set;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.optimization.RestingAccess;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityTrackerEntry;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S14PacketEntity;
import net.minecraft.network.play.server.S19PacketEntityHeadLook;
import net.minecraft.util.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Cheaper per-entity tracker updates.
 * <ul>
 * <li>{@code SkipUnwatchedEntityPackets}: with no watching player, the movement, look, head and velocity packets
 * vanilla builds are discarded unsent, so they are not built (null is never sent: the send loop has no players).
 * Tracking state (last sent position, rotation, motion) still updates exactly as vanilla. Teleport packets are left
 * alone for ArchaicFix's teleport position fix. Chromatifixes already returns null from the same constructor.</li>
 * <li>{@code RestingEntitiesQuietTracking}: vanilla forces a position packet every 60 ticks even when nothing moved.
 * A resting entity whose last sent position is still exact skips it.</li>
 * </ul>
 */
@Mixin(EntityTrackerEntry.class)
public abstract class MixinEntityTrackerEntry_QuietUpdates {
    @Shadow public Entity myEntity;
    @Shadow public Set trackingPlayers;
    @Shadow public int lastScaledXPosition;
    @Shadow public int lastScaledYPosition;
    @Shadow public int lastScaledZPosition;

    /** First boolean local in sendLocationToAllClients: "position moved enough, or the 60-tick resend". */
    @ModifyVariable(method = "sendLocationToAllClients", at = @At("STORE"), ordinal = 0)
    private boolean riftflux$skipRestingResend(boolean positionUpdate) {
        if (!positionUpdate
                || !ModConfig.restingEntitiesQuietTracking
                || !(this.myEntity instanceof RestingAccess)
                || !((RestingAccess) this.myEntity).riftflux$restingStill()) {
            return positionUpdate;
        }
        Entity entity = this.myEntity;
        return entity.myEntitySize.multiplyBy32AndRound(entity.posX) != this.lastScaledXPosition
                || MathHelper.floor_double(entity.posY * 32.0D) != this.lastScaledYPosition
                || entity.myEntitySize.multiplyBy32AndRound(entity.posZ) != this.lastScaledZPosition;
    }

    private boolean riftflux$unwatched() {
        return ModConfig.skipUnwatchedEntityPackets
                && this.trackingPlayers.isEmpty()
                && !(this.myEntity instanceof EntityPlayerMP);
    }

    @WrapOperation(method = "sendLocationToAllClients", at = @At(value = "NEW",
            target = "net/minecraft/network/play/server/S14PacketEntity$S17PacketEntityLookMove"))
    private S14PacketEntity.S17PacketEntityLookMove riftflux$lookMove(
            int id, byte x, byte y, byte z, byte yaw, byte pitch, Operation<S14PacketEntity.S17PacketEntityLookMove> original) {
        return this.riftflux$unwatched() ? null : original.call(id, x, y, z, yaw, pitch);
    }

    @WrapOperation(method = "sendLocationToAllClients", at = @At(value = "NEW",
            target = "net/minecraft/network/play/server/S14PacketEntity$S15PacketEntityRelMove"))
    private S14PacketEntity.S15PacketEntityRelMove riftflux$relMove(
            int id, byte x, byte y, byte z, Operation<S14PacketEntity.S15PacketEntityRelMove> original) {
        return this.riftflux$unwatched() ? null : original.call(id, x, y, z);
    }

    @WrapOperation(method = "sendLocationToAllClients", at = @At(value = "NEW",
            target = "net/minecraft/network/play/server/S14PacketEntity$S16PacketEntityLook"))
    private S14PacketEntity.S16PacketEntityLook riftflux$look(
            int id, byte yaw, byte pitch, Operation<S14PacketEntity.S16PacketEntityLook> original) {
        return this.riftflux$unwatched() ? null : original.call(id, yaw, pitch);
    }

    @WrapOperation(method = "sendLocationToAllClients", at = @At(value = "NEW",
            target = "(Lnet/minecraft/entity/Entity;B)Lnet/minecraft/network/play/server/S19PacketEntityHeadLook;"))
    private S19PacketEntityHeadLook riftflux$headLook(
            Entity entity, byte yaw, Operation<S19PacketEntityHeadLook> original) {
        return this.riftflux$unwatched() ? null : original.call(entity, yaw);
    }

    @WrapOperation(method = "sendLocationToAllClients", at = @At(value = "NEW",
            target = "(IDDD)Lnet/minecraft/network/play/server/S12PacketEntityVelocity;"))
    private S12PacketEntityVelocity riftflux$velocity(
            int id, double x, double y, double z, Operation<S12PacketEntityVelocity> original) {
        return this.riftflux$unwatched() ? null : original.call(id, x, y, z);
    }
}
