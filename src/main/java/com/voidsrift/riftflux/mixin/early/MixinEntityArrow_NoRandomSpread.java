package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.combat.BowCenteringHelper;
import com.voidsrift.riftflux.combat.CenteredArrowState;
import com.voidsrift.riftflux.combat.volley.VolleyArrow;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityArrow.class)
public class MixinEntityArrow_NoRandomSpread implements VolleyArrow, CenteredArrowState {
    @Unique
    private boolean riftFlux$volleyArrow;

    @Unique
    private boolean riftFlux$centeredAtSpawn;

    @Unique
    private boolean riftFlux$hasCenteringConfig;

    @Unique
    private boolean riftFlux$centeredByConfig;

    @Unique
    private double riftFlux$centeredRenderDistance;

    @Shadow
    private int ticksInAir;

    @Shadow
    public Entity shootingEntity;

    @ModifyVariable(
            method = "setThrowableHeading(DDDFF)V",
            at = @At("HEAD"),
            ordinal = 1,
            argsOnly = true
    )
    private float riftflux$removeInaccuracy(float inaccuracy) {
        return ModConfig.vanillaArrowInaccuracy;
    }

    /**
     * Battlegear's bow subclasses and quiver implementations do not all use
     * the vanilla three-argument constructor signature.  All of them set the
     * shooter before calling setThrowableHeading, so that method is the shared
     * point where the final projectile origin can be corrected without
     * depending on a particular bow entry point or constructor overload.
     */
    @Inject(
            method = "setThrowableHeading(DDDFF)V",
            at = @At("HEAD")
    )
    private void riftflux$centerBowArrow(
            double motionX,
            double motionY,
            double motionZ,
            float velocity,
            float inaccuracy,
            CallbackInfo ci
    ) {
        if (this.shootingEntity instanceof EntityLivingBase
                && !this.riftFlux$centeredAtSpawn
                && BowCenteringHelper.shouldCenterArrow(
                        (EntityLivingBase) this.shootingEntity,
                        BowCenteringHelper.getEffectiveBow((EntityLivingBase) this.shootingEntity))) {
            EntityLivingBase shooter = (EntityLivingBase) this.shootingEntity;
            net.minecraft.item.ItemStack bow = BowCenteringHelper.getEffectiveBow(shooter);
            BowCenteringHelper.setArrowPositionAtScreenCenter((EntityArrow) (Object) this, shooter);
            BowCenteringHelper.rememberCentering(
                    (EntityArrow) (Object) this,
                    shooter,
                    bow);
            this.riftFlux$centeredAtSpawn = true;
        }
    }

    /**
     * Some Battlegear bow implementations call the shared heading method
     * before their constructor finishes initializing the projectile.  Their
     * remaining constructor code can then restore vanilla's hand-side offset.
     * Re-apply the configured origin at the end of every EntityArrow
     * constructor so dedicated-slot bows use the same origin as normal bows.
     */
    @Inject(method = "<init>", at = @At("RETURN"))
    private void riftflux$finalizeCenteredBowOrigin(CallbackInfo ci) {
        if (this.shootingEntity instanceof EntityLivingBase
                && BowCenteringHelper.shouldCenterArrow(
                        (EntityLivingBase) this.shootingEntity,
                        BowCenteringHelper.getEffectiveBow((EntityLivingBase) this.shootingEntity))) {
            EntityLivingBase shooter = (EntityLivingBase) this.shootingEntity;
            net.minecraft.item.ItemStack bow = BowCenteringHelper.getEffectiveBow(shooter);
            BowCenteringHelper.setArrowPositionAtScreenCenter((EntityArrow) (Object) this, shooter);
            BowCenteringHelper.rememberCentering((EntityArrow) (Object) this, shooter, bow);
            this.riftFlux$centeredAtSpawn = true;
        }
    }

    @Override
    public boolean riftFlux$isVolleyArrow() {
        return this.riftFlux$volleyArrow;
    }

    @Override
    public void riftFlux$setVolleyArrow(boolean volleyArrow) {
        this.riftFlux$volleyArrow = volleyArrow;
    }

    @Override
    public boolean riftFlux$hasCenteringConfig() {
        return this.riftFlux$hasCenteringConfig;
    }

    @Override
    public boolean riftFlux$isCenteredByConfig() {
        return this.riftFlux$centeredByConfig;
    }

    @Override
    public void riftFlux$setCenteredByConfig(boolean centered, double renderDistance) {
        this.riftFlux$hasCenteringConfig = true;
        this.riftFlux$centeredByConfig = centered;
        this.riftFlux$centeredRenderDistance = renderDistance;
    }

    @Override
    public double riftFlux$getCenteredRenderDistance() {
        return this.riftFlux$centeredRenderDistance;
    }

    @Inject(method = "writeEntityToNBT", at = @At("TAIL"))
    private void riftflux$writeVolleyArrow(NBTTagCompound tag, CallbackInfo ci) {
        if (this.riftFlux$volleyArrow) {
            tag.setBoolean("RiftFluxVolleyArrow", true);
        }
    }

    @Inject(method = "readEntityFromNBT", at = @At("TAIL"))
    private void riftflux$readVolleyArrow(NBTTagCompound tag, CallbackInfo ci) {
        this.riftFlux$volleyArrow = tag.getBoolean("RiftFluxVolleyArrow");
    }

    @Redirect(
            method = "onUpdate",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/World;spawnParticle(Ljava/lang/String;DDDDDD)V"
            )
    )
    private void riftflux$delayCenteredArrowParticles(
            World world,
            String particle,
            double x,
            double y,
            double z,
            double motionX,
            double motionY,
            double motionZ
    ) {
        if ("crit".equals(particle) && this.riftflux$isCenteredArrow()) {
            double distanceSq = this.riftflux$getDistanceSqFromShooterEyes(x, y, z);
            if (distanceSq < 1.5625D) {
                return;
            }
            if (distanceSq < 64.0D) {
                motionX = 0.0D;
                motionY = 0.0D;
                motionZ = 0.0D;
            }
        }
        world.spawnParticle(particle, x, y, z, motionX, motionY, motionZ);
    }

    private boolean riftflux$isCenteredArrow() {
        if (this.riftFlux$hasCenteringConfig) {
            return this.riftFlux$centeredByConfig;
        }
        if (!(this.shootingEntity instanceof EntityLivingBase)) {
            return ModConfig.bowArrowsFromScreenCenter;
        }
        return BowCenteringHelper.shouldCenterArrow((EntityLivingBase)this.shootingEntity);
    }

    private double riftflux$getDistanceSqFromShooterEyes(double x, double y, double z) {
        if (!(this.shootingEntity instanceof EntityLivingBase)) {
            return this.ticksInAir > 1 ? 64.0D : 0.0D;
        }
        EntityLivingBase shooter = (EntityLivingBase)this.shootingEntity;
        double dx = x - shooter.posX;
        double dy = y - (shooter.posY + (double)shooter.getEyeHeight());
        double dz = z - shooter.posZ;
        return dx * dx + dy * dy + dz * dz;
    }
}
