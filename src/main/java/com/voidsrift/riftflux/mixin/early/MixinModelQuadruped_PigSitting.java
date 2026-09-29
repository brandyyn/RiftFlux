package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.pigs.PigSitting;
import net.minecraft.client.model.ModelPig;
import net.minecraft.client.model.ModelQuadruped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityPig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Pigs module: a sitting pet pig loafs, like a resting axolotl or ferret: the body lies flat on the ground with the
 * legs splayed flat on the diagonals, and the head dropped with the body. Vanilla only sets rotations each frame, so the moved pivots
 * are reset for standing pigs here too.
 */
@Mixin(ModelQuadruped.class)
public abstract class MixinModelQuadruped_PigSitting {
    /** ModelPig pivots (ModelQuadruped with leg height 6). */
    @Unique
    private static final float HEAD_Y = 12.0F;
    @Unique
    private static final float BODY_Y = 11.0F;
    @Unique
    private static final float LEG_Y = 18.0F;
    /** How far the loaf drops the body and head: the leg height, so the belly rests on the ground. */
    @Unique
    private static final float LOAF_DROP = 6.0F;
    /** Tucked legs lie flat, 2 px thick around this height, inside the lowered body. */
    @Unique
    private static final float TUCKED_LEG_Y = 22.0F;

    @Shadow public ModelRenderer head;
    @Shadow public ModelRenderer body;
    @Shadow public ModelRenderer leg1;
    @Shadow public ModelRenderer leg2;
    @Shadow public ModelRenderer leg3;
    @Shadow public ModelRenderer leg4;

    @Inject(method = "setRotationAngles", at = @At("RETURN"))
    private void riftflux$pigSittingPose(float limbSwing, float limbSwingAmount, float age, float headYaw,
                                         float headPitch, float scale, Entity entity, CallbackInfo ci) {
        if (!((Object) this instanceof ModelPig)) {
            return;
        }
        boolean sitting = entity instanceof EntityPig && PigSitting.isSitting((EntityPig) entity);
        float drop = sitting ? LOAF_DROP : 0.0F;
        this.head.rotationPointY = HEAD_Y + drop;
        this.body.rotationPointY = BODY_Y + drop;
        float legY = sitting ? TUCKED_LEG_Y : LEG_Y;
        this.leg1.rotationPointY = legY;
        this.leg2.rotationPointY = legY;
        this.leg3.rotationPointY = legY;
        this.leg4.rotationPointY = legY;
        // Vanilla never sets leg yaw, so the loaf's splay must be undone here once the pig stands.
        this.leg1.rotateAngleY = 0.0F;
        this.leg2.rotateAngleY = 0.0F;
        this.leg3.rotateAngleY = 0.0F;
        this.leg4.rotateAngleY = 0.0F;
        if (!sitting) {
            return;
        }
        // All four legs lie flat and splay out on the diagonals, front legs forward and out, back legs backward and
        // out. ModelRenderer applies the pitch first (flattening the leg forward or backward), then the yaw.
        float flat = (float) Math.PI / 2.0F;
        float splay = (float) Math.PI / 4.0F;
        // leg1 / leg2: back right / back left (x -3 / +3), pointing backward.
        this.leg1.rotateAngleX = flat;
        this.leg1.rotateAngleY = -splay;
        this.leg2.rotateAngleX = flat;
        this.leg2.rotateAngleY = splay;
        // leg3 / leg4: front right / front left, pointing forward.
        this.leg3.rotateAngleX = -flat;
        this.leg3.rotateAngleY = splay;
        this.leg4.rotateAngleX = -flat;
        this.leg4.rotateAngleY = -splay;
    }
}
