package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.mixinhooks.PetKnockdownPoseAccess;
import com.voidsrift.riftflux.pets.PetKnockdown;
import com.voidsrift.riftflux.pets.PetKnockdownCarry;
import com.voidsrift.riftflux.pets.PetKnockdownRotationAccess;
import it.unimi.dsi.fastutil.booleans.BooleanArrayList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RendererLivingEntity.class)
public abstract class MixinRendererLivingEntity_PetKnockdown implements PetKnockdownPoseAccess {
    @Unique
    private static final int riftflux$NOT_KNOCKED_DOWN = Integer.MIN_VALUE;
    @Unique
    private static final Object riftflux$NO_MOUNT = new Object();

    @Shadow
    protected abstract float getDeathMaxRotation(EntityLivingBase entity);

    @Unique
    private final IntArrayList riftflux$petDeathTimes = new IntArrayList();
    @Unique
    private final Deque<Object> riftflux$petRenderMounts = new ArrayDeque<Object>();
    @Unique
    private final BooleanArrayList riftflux$knockdownRenderStates = new BooleanArrayList();

    @Inject(
            method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V",
            at = @At("HEAD")
    )
    private void riftflux$startKnockdownTint(
            EntityLivingBase entity,
            double x,
            double y,
            double z,
            float yaw,
            float partialTicks,
            CallbackInfo ci
    ) {
        boolean knockedDown = PetKnockdown.isKnockedDown(entity);
        this.riftflux$knockdownRenderStates.add(knockedDown);
        // Every rendered mob passes here each frame: ordinary mobs push only the boolean above.
        if (!knockedDown) {
            return;
        }
        Entity mount = entity.ridingEntity;
        this.riftflux$petRenderMounts.push(mount == null ? riftflux$NO_MOUNT : mount);
        entity.ridingEntity = null;

        if (!ModConfig.showPetKnockdownRedTint) {
            this.riftflux$petDeathTimes.add(riftflux$NOT_KNOCKED_DOWN);
            return;
        }
        this.riftflux$petDeathTimes.add(entity.deathTime);
        entity.deathTime = 1;
    }

    @Inject(
            method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V",
            at = @At("RETURN")
    )
    private void riftflux$finishKnockdownTint(
            EntityLivingBase entity,
            double x,
            double y,
            double z,
            float yaw,
            float partialTicks,
            CallbackInfo ci
    ) {
        if (this.riftflux$knockdownRenderStates.isEmpty()
                || !this.riftflux$knockdownRenderStates.removeBoolean(this.riftflux$knockdownRenderStates.size() - 1)) {
            return;
        }
        if (!this.riftflux$petRenderMounts.isEmpty()) {
            Object previousMount = this.riftflux$petRenderMounts.pop();
            entity.ridingEntity = previousMount == riftflux$NO_MOUNT ? null : (Entity) previousMount;
        }

        if (this.riftflux$petDeathTimes.isEmpty()) {
            return;
        }
        int previousDeathTime = this.riftflux$petDeathTimes.removeInt(this.riftflux$petDeathTimes.size() - 1);
        if (previousDeathTime != riftflux$NOT_KNOCKED_DOWN) {
            entity.deathTime = previousDeathTime;
        }
    }

    // Head yaw (index 4) and pitch (index 5). One @ModifyArg per argument: @ModifyArgs boxed all seven
    // arguments into an Args object for every mob on every frame.
    @ModifyArg(
            method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/RendererLivingEntity;renderModel(Lnet/minecraft/entity/EntityLivingBase;FFFFFF)V"
            ),
            index = 4
    )
    private float riftflux$freezeKnockedDownMainModelYaw(float value) {
        return riftflux$isRenderingKnockedDownPet() ? 0.0F : value;
    }

    @ModifyArg(
            method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/RendererLivingEntity;renderModel(Lnet/minecraft/entity/EntityLivingBase;FFFFFF)V"
            ),
            index = 5
    )
    private float riftflux$freezeKnockedDownMainModelPitch(float value) {
        return riftflux$isRenderingKnockedDownPet() ? 0.0F : value;
    }

    @ModifyArg(
            method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/model/ModelBase;render(Lnet/minecraft/entity/Entity;FFFFFF)V"
            ),
            index = 4
    )
    private float riftflux$freezeKnockedDownRenderPassYaw(float value) {
        return riftflux$isRenderingKnockedDownPet() ? 0.0F : value;
    }

    @ModifyArg(
            method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/model/ModelBase;render(Lnet/minecraft/entity/Entity;FFFFFF)V"
            ),
            index = 5
    )
    private float riftflux$freezeKnockedDownRenderPassPitch(float value) {
        return riftflux$isRenderingKnockedDownPet() ? 0.0F : value;
    }

    @Unique
    private boolean riftflux$isRenderingKnockedDownPet() {
        return !this.riftflux$knockdownRenderStates.isEmpty()
                && this.riftflux$knockdownRenderStates.getBoolean(this.riftflux$knockdownRenderStates.size() - 1);
    }

    @Inject(
            method = "rotateCorpse(Lnet/minecraft/entity/EntityLivingBase;FFF)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void riftflux$renderKnockedDownPose(
            EntityLivingBase entity,
            float age,
            float bodyYaw,
            float partialTicks,
            CallbackInfo ci
    ) {
        if (!PetKnockdown.isKnockedDown(entity)) {
            return;
        }
        this.riftflux$applyKnockdownPose(entity, bodyYaw, partialTicks);
        ci.cancel();
    }

    @Override
    public void riftflux$applyKnockdownPose(EntityLivingBase entity, float bodyYaw, float partialTicks) {
        float deathRotation = this.getDeathMaxRotation(entity);
        double corpseCenterDistance =
                Math.sin(Math.toRadians((double) deathRotation)) * (double) entity.height * 0.5D;
        double hitboxCenterOffsetX =
                (entity.boundingBox.minX + entity.boundingBox.maxX) * 0.5D - entity.posX;
        double hitboxCenterOffsetZ =
                (entity.boundingBox.minZ + entity.boundingBox.maxZ) * 0.5D - entity.posZ;
        GL11.glTranslated(hitboxCenterOffsetX, 0.0D, hitboxCenterOffsetZ);
        // The real mount: doRender clears ridingEntity while it draws a knocked-down pet (to avoid the riding pose), so
        // reading it here saw every carried pet as unmounted, spun it, and marked it thrown on the client.
        Object renderMount = this.riftflux$petRenderMounts.isEmpty() ? null : this.riftflux$petRenderMounts.peek();
        boolean mounted = renderMount != null ? renderMount != riftflux$NO_MOUNT : entity.ridingEntity != null;
        float thrownSpin = ModConfig.spinThrownKnockedDownPets
                && !mounted
                && PetKnockdownCarry.isThrown(entity)
                && !entity.onGround
                && !entity.isCollidedVertically
                ? ((float) entity.ticksExisted + partialTicks)
                        * ModConfig.thrownKnockedDownPetSpinSpeed
                : 0.0F;
        float lockedBodyYaw = entity instanceof PetKnockdownRotationAccess
                ? ((PetKnockdownRotationAccess) entity).riftflux$getKnockdownBodyYaw()
                : bodyYaw;
        GL11.glRotatef(180.0F - lockedBodyYaw + thrownSpin, 0.0F, 1.0F, 0.0F);
        GL11.glTranslated(corpseCenterDistance, 0.0D, 0.0D);
        GL11.glRotatef(deathRotation, 0.0F, 0.0F, 1.0F);
    }
}
