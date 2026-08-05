package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.combat.volley.VolleyArrow;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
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
import zairus.worldexplorer.archery.items.LongBow;

@Mixin(EntityArrow.class)
public class MixinEntityArrow_NoRandomSpread implements VolleyArrow {
    @Unique
    private boolean riftFlux$volleyArrow;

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

    @Inject(
            method = "<init>(Lnet/minecraft/world/World;Lnet/minecraft/entity/EntityLivingBase;F)V",
            at = @At("RETURN")
    )
    private void riftflux$centerBowArrow(World world, EntityLivingBase shooter, float power, CallbackInfo ci) {
        ItemStack held = shooter.getHeldItem();
        boolean fromLongbow = held != null && held.getItem() instanceof LongBow;
        boolean center = fromLongbow
                ? ModConfig.riftExplorerLongbowArrowsFromScreenCenter
                : ModConfig.bowArrowsFromScreenCenter;
        if (center) {
            ((EntityArrow)(Object)this).setPosition(
                    shooter.posX,
                    shooter.posY + (double)shooter.getEyeHeight(),
                    shooter.posZ
            );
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
        if (!(this.shootingEntity instanceof EntityLivingBase)) {
            return ModConfig.bowArrowsFromScreenCenter;
        }
        ItemStack held = ((EntityLivingBase)this.shootingEntity).getHeldItem();
        return held != null && held.getItem() instanceof LongBow
                ? ModConfig.riftExplorerLongbowArrowsFromScreenCenter
                : ModConfig.bowArrowsFromScreenCenter;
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
