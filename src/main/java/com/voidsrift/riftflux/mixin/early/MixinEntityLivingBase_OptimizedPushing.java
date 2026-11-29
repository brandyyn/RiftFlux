package com.voidsrift.riftflux.mixin.early;

import java.util.List;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.entity.EntityCollisionOptimizer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * One pushing pass per living entity, replacing vanilla's pass and RiftFlux's former second player pass.
 *
 * <ul>
 * <li>The query only returns entities that pushing acts on, instead of every nearby entity.</li>
 * <li>A non-player that has not moved or resized since its last pass, and touched nothing then, skips the query.
 * Pushing is mutual, so any new contact is found by whichever entity moved or spawned into it. The only difference
 * from vanilla is that the first tick of such a contact applies one push instead of two.</li>
 * <li>Players also apply RestoreEntityPushingPlayer's extra push from living neighbours in the same pass, with the
 * same number of applications as the former separate mixin.</li>
 * </ul>
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_OptimizedPushing extends Entity {
    @Unique private double riftflux$pushX = Double.NaN;
    @Unique private double riftflux$pushY;
    @Unique private double riftflux$pushZ;
    @Unique private float riftflux$pushWidth;
    @Unique private float riftflux$pushHeight;
    @Unique private boolean riftflux$pushContact;

    private MixinEntityLivingBase_OptimizedPushing() {
        super(null);
    }

    @Shadow
    protected abstract void collideWithEntity(Entity entity);

    @Shadow
    public abstract boolean isClientWorld();

    @Inject(method = "collideWithNearbyEntities", at = @At("HEAD"), cancellable = true)
    private void riftflux$optimizedPushing(CallbackInfo ci) {
        ci.cancel();
        // On a client, only the locally controlled player's movement is client-authoritative; pushes applied to
        // other entities there are overwritten by server position updates. isClientWorld() is vanilla's
        // "this side controls me" check (true only for the local player on a client).
        if (ModConfig.clientPushingLocalPlayerOnly && this.worldObj.isRemote && !this.isClientWorld()) {
            return;
        }
        boolean player = (Object) this instanceof EntityPlayer;
        if (!player
                && !this.riftflux$pushContact
                && this.posX == this.riftflux$pushX
                && this.posY == this.riftflux$pushY
                && this.posZ == this.riftflux$pushZ
                && this.width == this.riftflux$pushWidth
                && this.height == this.riftflux$pushHeight) {
            return;
        }
        this.riftflux$pushX = this.posX;
        this.riftflux$pushY = this.posY;
        this.riftflux$pushZ = this.posZ;
        this.riftflux$pushWidth = this.width;
        this.riftflux$pushHeight = this.height;

        boolean restorePlayerPushing = player && ModConfig.restoreEntityPushingPlayer && !this.isDead;
        @SuppressWarnings("unchecked")
        List<Entity> nearby = this.worldObj.getEntitiesWithinAABBExcludingEntity(
                this,
                this.boundingBox.expand(0.20000000298023224D, 0.0D, 0.20000000298023224D),
                restorePlayerPushing ? EntityCollisionOptimizer.PUSHABLE_OR_LIVING : EntityCollisionOptimizer.PUSHABLE);
        this.riftflux$pushContact = !nearby.isEmpty();
        for (int i = 0; i < nearby.size(); i++) {
            Entity other = nearby.get(i);
            if (other.canBePushed()) {
                this.collideWithEntity(other);
            }
            if (restorePlayerPushing && other instanceof EntityLivingBase && !other.isDead) {
                // RestoreEntityPushingPlayer: the nearby entity pushes the player, as PushShove did.
                other.applyEntityCollision(this);
            }
        }
    }
}
