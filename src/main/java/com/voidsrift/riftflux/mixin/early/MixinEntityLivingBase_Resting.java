package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.optimization.ChunkBlockRevision;
import com.voidsrift.riftflux.optimization.RestingAccess;
import com.voidsrift.riftflux.optimization.RestingEntities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Resting entities: a settled living entity skips its movement physics until something changes. See
 * {@link RestingEntities} for the wake conditions. Players never rest. Subclasses that replace
 * moveEntityWithHeading without calling super (flying and swimming mobs) are unaffected.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_Resting extends Entity implements RestingAccess {
    @Unique private boolean riftflux$resting;
    @Unique private int riftflux$retryTick;
    @Unique private double riftflux$restX;
    @Unique private double riftflux$restY;
    @Unique private double riftflux$restZ;
    @Unique private float riftflux$restWidth;
    @Unique private float riftflux$restHeight;
    /** Chunks covering the entity plus one block around it (at most 2x2), and their revisions when it settled. */
    @Unique private Chunk riftflux$chunk0;
    @Unique private Chunk riftflux$chunk1;
    @Unique private Chunk riftflux$chunk2;
    @Unique private Chunk riftflux$chunk3;
    @Unique private int riftflux$revision0;
    @Unique private int riftflux$revision1;
    @Unique private int riftflux$revision2;
    @Unique private int riftflux$revision3;

    @Shadow public float moveStrafing;
    @Shadow public float moveForward;
    @Shadow public float limbSwingAmount;
    @Shadow public float prevLimbSwingAmount;
    @Shadow public float limbSwing;

    @Shadow
    public abstract boolean isOnLadder();

    private MixinEntityLivingBase_Resting() {
        super(null);
    }

    @Inject(method = "moveEntityWithHeading", at = @At("HEAD"), cancellable = true)
    private void riftflux$skipWhileResting(float strafe, float forward, CallbackInfo ci) {
        if (!this.riftflux$resting) {
            return;
        }
        if (strafe != 0.0F || forward != 0.0F || !this.riftflux$restingStill()) {
            this.riftflux$resting = false;
            return;
        }
        // The only vanilla state that still changes at rest: the walk animation winding down (position delta is 0).
        this.prevLimbSwingAmount = this.limbSwingAmount;
        this.limbSwingAmount += (0.0F - this.limbSwingAmount) * 0.4F;
        this.limbSwing += this.limbSwingAmount;
        ci.cancel();
    }

    @Inject(method = "moveEntityWithHeading", at = @At("TAIL"))
    private void riftflux$trySettle(float strafe, float forward, CallbackInfo ci) {
        // Cheapest decisive checks first; the block scans only run for entities that are already stopped.
        if (this.riftflux$resting
                || !this.onGround
                || strafe != 0.0F
                || forward != 0.0F
                || this.motionY != RestingEntities.REST_MOTION_Y
                || Math.abs(this.motionX) >= RestingEntities.SETTLE_MOTION
                || Math.abs(this.motionZ) >= RestingEntities.SETTLE_MOTION
                || Math.abs(this.posX - this.prevPosX) >= RestingEntities.SETTLE_MOTION
                || Math.abs(this.posZ - this.prevPosZ) >= RestingEntities.SETTLE_MOTION
                || this.posY != this.prevPosY
                || this.ticksExisted < this.riftflux$retryTick
                || this.inWater
                || this.noClip
                || this.ridingEntity != null
                || this.riddenByEntity != null
                || (Object) this instanceof EntityPlayer
                || RestingEntities.isExcluded(this)) {
            return;
        }
        if (this.handleLavaMovement()
                || this.isOnLadder()
                || RestingEntities.touchesReactiveBlock(
                        this.worldObj,
                        MathHelper.floor_double(this.boundingBox.minX + 0.001D),
                        MathHelper.floor_double(this.boundingBox.minY + 0.001D),
                        MathHelper.floor_double(this.boundingBox.minZ + 0.001D),
                        MathHelper.floor_double(this.boundingBox.maxX - 0.001D),
                        MathHelper.floor_double(this.boundingBox.maxY - 0.001D),
                        MathHelper.floor_double(this.boundingBox.maxZ - 0.001D))
                || !this.riftflux$captureChunks()) {
            // Failed settle attempts (reactive block, ladder, lava, unloaded neighbour) wait before scanning again.
            this.riftflux$retryTick = this.ticksExisted + ModConfig.restingEntitiesRetryTicks;
            return;
        }
        this.motionX = 0.0D;
        this.motionZ = 0.0D;
        this.riftflux$restX = this.posX;
        this.riftflux$restY = this.posY;
        this.riftflux$restZ = this.posZ;
        this.riftflux$restWidth = this.width;
        this.riftflux$restHeight = this.height;
        this.riftflux$resting = true;
    }

    @Override
    public boolean riftflux$restingStill() {
        return this.riftflux$resting
                && this.posX == this.riftflux$restX
                && this.posY == this.riftflux$restY
                && this.posZ == this.riftflux$restZ
                && this.motionX == 0.0D
                && this.motionZ == 0.0D
                && this.motionY == RestingEntities.REST_MOTION_Y
                && this.moveForward == 0.0F
                && this.moveStrafing == 0.0F
                && this.onGround
                && !this.isDead
                && this.width == this.riftflux$restWidth
                && this.height == this.riftflux$restHeight
                && this.ridingEntity == null
                && this.riddenByEntity == null
                && revisionMatches(this.riftflux$chunk0, this.riftflux$revision0)
                && revisionMatches(this.riftflux$chunk1, this.riftflux$revision1)
                && revisionMatches(this.riftflux$chunk2, this.riftflux$revision2)
                && revisionMatches(this.riftflux$chunk3, this.riftflux$revision3);
    }

    @Unique
    private static boolean revisionMatches(Chunk chunk, int revision) {
        return chunk == null || ((ChunkBlockRevision) chunk).riftflux$getBlockRevision() == revision;
    }

    /** Records the loaded chunks around the entity; never loads one. False if any is not loaded. */
    @Unique
    private boolean riftflux$captureChunks() {
        int minCX = (MathHelper.floor_double(this.boundingBox.minX) - 1) >> 4;
        int maxCX = (MathHelper.floor_double(this.boundingBox.maxX) + 1) >> 4;
        int minCZ = (MathHelper.floor_double(this.boundingBox.minZ) - 1) >> 4;
        int maxCZ = (MathHelper.floor_double(this.boundingBox.maxZ) + 1) >> 4;
        if (maxCX - minCX > 1 || maxCZ - minCZ > 1) {
            return false; // Larger than a chunk; not worth tracking.
        }
        IChunkProvider provider = this.worldObj.getChunkProvider();
        this.riftflux$chunk0 = null;
        this.riftflux$chunk1 = null;
        this.riftflux$chunk2 = null;
        this.riftflux$chunk3 = null;
        int slot = 0;
        for (int cx = minCX; cx <= maxCX; cx++) {
            for (int cz = minCZ; cz <= maxCZ; cz++) {
                if (!provider.chunkExists(cx, cz)) {
                    return false;
                }
                Chunk chunk = provider.provideChunk(cx, cz);
                int revision = ((ChunkBlockRevision) chunk).riftflux$getBlockRevision();
                switch (slot++) {
                    case 0: this.riftflux$chunk0 = chunk; this.riftflux$revision0 = revision; break;
                    case 1: this.riftflux$chunk1 = chunk; this.riftflux$revision1 = revision; break;
                    case 2: this.riftflux$chunk2 = chunk; this.riftflux$revision2 = revision; break;
                    default: this.riftflux$chunk3 = chunk; this.riftflux$revision3 = revision; break;
                }
            }
        }
        return true;
    }
}
