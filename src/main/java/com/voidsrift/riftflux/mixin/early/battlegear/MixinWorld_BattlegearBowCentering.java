package com.voidsrift.riftflux.mixin.early.battlegear;

import com.voidsrift.riftflux.combat.BowCenteringHelper;
import com.voidsrift.riftflux.combat.CenteredArrowState;
import com.voidsrift.riftflux.net.MsgSyncArrowCentering;
import com.voidsrift.riftflux.net.RFNetwork;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Applies bow centering at the final pre-insertion boundary. Forge's
 * EntityJoinWorldEvent runs before Chunk.addEntity and listeners can adjust an
 * entity's position, so center after that event and before the chunk/server
 * tracker captures the projectile's spawn position.
 */
@Mixin(World.class)
public abstract class MixinWorld_BattlegearBowCentering {

    @Inject(
            method = "spawnEntityInWorld(Lnet/minecraft/entity/Entity;)Z",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/chunk/Chunk;addEntity(Lnet/minecraft/entity/Entity;)V",
                    shift = At.Shift.BEFORE
            )
    )
    private void riftflux$centerArrowBeforeChunkInsertion(
            Entity entity,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (!(entity instanceof EntityArrow)) {
            return;
        }

        EntityArrow arrow = (EntityArrow) entity;
        if (!(arrow.shootingEntity instanceof EntityLivingBase)) {
            return;
        }

        EntityLivingBase shooter = (EntityLivingBase) arrow.shootingEntity;
        // During a BG offhand release the active-use stack is the exact
        // selected left-hand slot. Prefer this over a generic release context,
        // which may still describe the ordinary held-item slot.
        ItemStack activelyUsedOffhandBow = BowCenteringHelper.getBattlegearOffhandUseBow(shooter);
        if (activelyUsedOffhandBow != null) {
            BowCenteringHelper.centerArrowIfConfigured(arrow, shooter, activelyUsedOffhandBow);
            return;
        }

        // The arrow constructor can run before the final bow release path and
        // record a fallback from the player's ordinary hand. At insertion,
        // prefer the still-active release context: vanilla ItemBow,
        // Battlegear bows, and the quiver hook push the exact stack around
        // their spawn call. This must precede the per-arrow state check or an
        // early fallback can mask the authoritative bow settings.
        ItemStack releaseBow = BowCenteringHelper.getFiringBow(shooter);
        if (releaseBow != null) {
            BowCenteringHelper.centerArrowIfConfigured(arrow, shooter, releaseBow);
            return;
        }

        // A custom Battlegear left-hand bow can override the release callback,
        // so no exact release context is guaranteed. In that case resolve the
        // selected weapon-set offhand at insertion time, before constructor
        // metadata can preserve a main-hand fallback for this projectile.
        ItemStack battlegearOffhandBow = BowCenteringHelper.getBattlegearOffhandBow(shooter);
        if (battlegearOffhandBow != null) {
            BowCenteringHelper.centerArrowIfConfigured(arrow, shooter, battlegearOffhandBow);
            return;
        }

        if (arrow instanceof CenteredArrowState) {
            CenteredArrowState state = (CenteredArrowState) arrow;
            if (state.riftFlux$hasCenteringConfig()) {
                if (state.riftFlux$isCenteredByConfig()) {
                    BowCenteringHelper.setArrowPositionAtScreenCenter(arrow, shooter);
                }
                return;
            }
        }

        // Some custom bows do not use the known release hooks. Resolve their
        // active source only as a last resort.
        ItemStack firingBow = BowCenteringHelper.getEffectiveBow(shooter);
        BowCenteringHelper.centerArrowIfConfigured(arrow, shooter, firingBow);
    }

    @Inject(
            method = "spawnEntityInWorld(Lnet/minecraft/entity/Entity;)Z",
            at = @At("TAIL")
    )
    private void riftflux$syncArrowCenteringToShooter(
            Entity entity,
            CallbackInfoReturnable<Boolean> cir
    ) {
        World world = (World) (Object) this;
        if (world.isRemote || !cir.getReturnValue()) {
            return;
        }
        if (!(entity instanceof EntityArrow)
                || !(((EntityArrow) entity).shootingEntity instanceof EntityPlayerMP)
                || !(entity instanceof CenteredArrowState)) {
            return;
        }

        CenteredArrowState state = (CenteredArrowState) entity;
        if (!state.riftFlux$hasCenteringConfig()) {
            return;
        }

        EntityArrow arrow = (EntityArrow) entity;
        EntityPlayerMP shooter = (EntityPlayerMP) arrow.shootingEntity;
        RFNetwork.CH.sendTo(
                new MsgSyncArrowCentering(
                        world.provider.dimensionId,
                        arrow.getEntityId(),
                        state.riftFlux$isCenteredByConfig(),
                        state.riftFlux$getCenteredRenderDistance()),
                shooter);
    }
}
