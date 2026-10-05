package com.voidsrift.riftflux.compat.hats;

import com.voidsrift.riftflux.avatar.appa.EntityBison;
import com.voidsrift.riftflux.avatar.appa.ModelSkyBison;
import com.voidsrift.riftflux.axolotl.EntityAxolotl;
import com.voidsrift.riftflux.ferrets.EntityFerret;
import com.voidsrift.riftflux.wam.entity.EntityBlackWidow;
import hats.api.RenderOnEntityHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

/**
 * Hats render transforms for RiftFlux pets whose models are not known to Hats.
 *
 * <p>Hats deliberately refuses to render when {@code HatHandler} cannot find a
 * helper for the exact entity class.  Appa and ferrets use custom models and
 * render scales, so the vanilla fallback is not suitable: it leaves the hat
 * unrendered rather than merely placing it a little inaccurately.  These
 * helpers mirror Hats' normal helper contract without reflection.</p>
 */
public final class HatsPetRenderCompat {
    /** RendererLivingEntity's model baseline before custom pre-render transforms. */
    private static final float MODEL_BASE_Y = 24.0F / 16.0F + 0.0078125F;
    private static final RenderOnEntityHelper APPA_HELPER = new AppaHelper();
    private static final RenderOnEntityHelper FERRET_HELPER = new FerretHelper();
    private static final RenderOnEntityHelper AXOLOTL_HELPER = new AxolotlHelper();
    private static final RenderOnEntityHelper BLACK_WIDOW_HELPER = new BlackWidowHelper();

    private HatsPetRenderCompat() {
    }

    /** Returns a helper only for RiftFlux entity classes; null preserves Hats' normal lookup. */
    public static RenderOnEntityHelper getHelper(Class<?> entityClass) {
        if (entityClass == null) {
            return null;
        }
        // Hats normally walks superclasses itself, but custom pet variants
        // can be registered under a generated/subclassed entity class.  Keep
        // the same helper for those variants so the hat never falls back to
        // the body-only generic path.
        if (EntityBison.class.isAssignableFrom(entityClass)) {
            return APPA_HELPER;
        }
        if (EntityFerret.class.isAssignableFrom(entityClass)) {
            return FERRET_HELPER;
        }
        if (EntityAxolotl.class.isAssignableFrom(entityClass)) {
            return AXOLOTL_HELPER;
        }
        if (EntityBlackWidow.class.isAssignableFrom(entityClass)) {
            // Hats would use its vanilla spider placement, which is 5 px higher than this model's head.
            return BLACK_WIDOW_HELPER;
        }
        return null;
    }

    private abstract static class PetHelper extends RenderOnEntityHelper {
        private final Class<? extends EntityLivingBase> entityClass;

        PetHelper(Class<? extends EntityLivingBase> entityClass) {
            this.entityClass = entityClass;
        }

        @Override
        public Class helperForClass() {
            return entityClass;
        }

        @Override
        public boolean canWearHat(EntityLivingBase entity) {
            return entity != null && entityClass.isInstance(entity);
        }
    }

    /** Appa's bison model is rendered at 2.25x and has a CEM head pivot. */
    private static final class AppaHelper extends PetHelper {
        private static final float RENDER_SCALE = 2.25F;
        private static final float PRE_RENDER_Y = 1.42F;
        private static final float HEAD_PIVOT_Y = 2.0F / 16.0F;
        private static final float HEAD_PIVOT_FORWARD = 13.0F / 16.0F;
        private static final float HEAD_CENTER_FORWARD = 6.5F / 16.0F;
        /* Hats' vertical offset is part of the model-space pivot transform;
         * keep it at the same three-unit attachment used by vanilla helpers. */
        private static final float HAT_PIVOT_OFFSET_VERT = 3.0F / 16.0F;

        private AppaHelper() {
            super(EntityBison.class);
        }

        @Override
        public float getRotatePointVert(EntityLivingBase entity) {
            // RenderBison's pre-render translation is applied after the vanilla
            // Y flip. Hats re-applies only its scale ratio, so express the same
            // model pivot in that scaled coordinate space. The normal Hats
            // vertical offset is then applied separately to place the hat above
            // the skull instead of cancelling it here.
            return MODEL_BASE_Y - PRE_RENDER_Y / RENDER_SCALE - HEAD_PIVOT_Y;
        }

        @Override
        public float getRotatePointHori(EntityLivingBase entity) {
            // After the CEM's +90-degree parent rotation, the head pivot is 13
            // model units toward the normal -Z-facing front of the bison.
            return HEAD_PIVOT_FORWARD;
        }

        @Override
        public float getPrevRotationYaw(EntityLivingBase entity) {
            EntityBison bison = (EntityBison) entity;
            return bison.prevRenderYawOffset
                    + (float) Math.toDegrees(ModelSkyBison.getPreviousHeadYawRadians(bison));
        }

        @Override
        public float getRotationYaw(EntityLivingBase entity) {
            EntityBison bison = (EntityBison) entity;
            return bison.renderYawOffset
                    + (float) Math.toDegrees(ModelSkyBison.getHeadYawRadians(bison));
        }

        @Override
        public float getPrevRotationPitch(EntityLivingBase entity) {
            // ModelSkyBison deliberately keeps Appa's head pitch level.
            return 0.0F;
        }

        @Override
        public float getRotationPitch(EntityLivingBase entity) {
            return 0.0F;
        }

        @Override
        public float getOffsetPointVert(EntityLivingBase entity) {
            return HAT_PIVOT_OFFSET_VERT;
        }

        @Override
        public float getOffsetPointHori(EntityLivingBase entity) {
            // The skull box is 13 units long and starts at the pivot; place the
            // hat over its centre rather than at the rear pivot.
            return HEAD_CENTER_FORWARD;
        }

        @Override
        public float getHatScale(EntityLivingBase entity) {
            // Scales the hat to the 13-wide Appa head while retaining RenderBison's
            // 2.25x renderer scale.
            return 1.65F;
        }
    }

    /** Ferret's renderer uses a 0.7x model scale and nested look-animated parts. */
    /**
     * ModelAxolotl: the head is a child of the body at (0, 0, -9), the body pivot sits at (0, y, 5) with y depending on
     * the pose, and the head turns with half the head yaw and a third of the pitch.
     */
    private static final class AxolotlHelper extends PetHelper {
        private static final float BODY_Y_STANDING = 20.0F;
        private static final float BODY_Y_SWIMMING = 20.35F;
        private static final float BODY_Y_LOAFING = 21.8F;
        /** Head joint: body pivot z 5 plus the head's -9. Hats' Hori axis points to the model front (-z). */
        private static final float HEAD_JOINT_FORWARD = 4.0F / 16.0F;
        /** The 8x5x5 head box: its top is 3 px above the joint and its centre 2.5 px in front. */
        private static final float HAT_PIVOT_OFFSET_VERT = 3.0F / 16.0F;
        private static final float HEAD_CENTER_FORWARD = 2.5F / 16.0F;
        private static final float HEAD_YAW_FACTOR = 0.5F;
        private static final float HEAD_PITCH_FACTOR = 0.35F;

        private AxolotlHelper() {
            super(EntityAxolotl.class);
        }

        @Override
        public float getRotatePointVert(EntityLivingBase entity) {
            EntityAxolotl axolotl = (EntityAxolotl) entity;
            float bodyY = axolotl.isInWater() ? BODY_Y_SWIMMING
                    : axolotl.isSitting() ? BODY_Y_LOAFING : BODY_Y_STANDING;
            return MODEL_BASE_Y - bodyY / 16.0F;
        }

        @Override
        public float getRotatePointHori(EntityLivingBase entity) {
            return HEAD_JOINT_FORWARD;
        }

        @Override
        public float getRotatePointSide(EntityLivingBase entity) {
            return 0.0F;
        }

        @Override
        public float getPrevRotationYaw(EntityLivingBase entity) {
            return entity.prevRenderYawOffset + MathHelper.wrapAngleTo180_float(
                    entity.prevRotationYawHead - entity.prevRenderYawOffset) * HEAD_YAW_FACTOR;
        }

        @Override
        public float getRotationYaw(EntityLivingBase entity) {
            return entity.renderYawOffset + MathHelper.wrapAngleTo180_float(
                    entity.rotationYawHead - entity.renderYawOffset) * HEAD_YAW_FACTOR;
        }

        @Override
        public float getPrevRotationPitch(EntityLivingBase entity) {
            return entity.prevRotationPitch * HEAD_PITCH_FACTOR;
        }

        @Override
        public float getRotationPitch(EntityLivingBase entity) {
            return entity.rotationPitch * HEAD_PITCH_FACTOR;
        }

        @Override
        public float getOffsetPointVert(EntityLivingBase entity) {
            return HAT_PIVOT_OFFSET_VERT;
        }

        @Override
        public float getOffsetPointHori(EntityLivingBase entity) {
            return HEAD_CENTER_FORWARD;
        }

        @Override
        public float getHatScale(EntityLivingBase entity) {
            // Eight wide like a player head, but only five tall.
            return 0.85F;
        }
    }

    /** ModelBlackWidow: head pivot (0, 20, -3), a 6x7x5 box, turning with the full head yaw and pitch. */
    private static final class BlackWidowHelper extends PetHelper {
        private static final float HEAD_PIVOT_Y = 20.0F;
        /** Hats' Hori axis points to the model front (-z); the head joint is at z -3. */
        private static final float HEAD_JOINT_FORWARD = 3.0F / 16.0F;
        /** The head box's top is 3.5 px above the joint and its centre 2.5 px in front of it. */
        private static final float HAT_PIVOT_OFFSET_VERT = 3.5F / 16.0F;
        private static final float HEAD_CENTER_FORWARD = 2.5F / 16.0F;

        private BlackWidowHelper() {
            super(EntityBlackWidow.class);
        }

        @Override
        public float getRotatePointVert(EntityLivingBase entity) {
            return MODEL_BASE_Y - HEAD_PIVOT_Y / 16.0F;
        }

        @Override
        public float getRotatePointHori(EntityLivingBase entity) {
            return HEAD_JOINT_FORWARD;
        }

        @Override
        public float getRotatePointSide(EntityLivingBase entity) {
            return 0.0F;
        }

        @Override
        public float getOffsetPointVert(EntityLivingBase entity) {
            return HAT_PIVOT_OFFSET_VERT;
        }

        @Override
        public float getOffsetPointHori(EntityLivingBase entity) {
            return HEAD_CENTER_FORWARD;
        }

        @Override
        public float getHatScale(EntityLivingBase entity) {
            // Six-wide head against a player's eight.
            return 0.75F;
        }
    }

    private static final class FerretHelper extends PetHelper {
        private static final float ROOT_STANDING_Y = 18.5F;
        private static final float ROOT_SITTING_Y = 20.5F;
        private static final float ROOT_Z = 8.0F;
        private static final float CHEST_HEAD_LENGTH = 8.0F;
        /* Hats expresses Hori as forward distance from the body, matching the
         * Appa helper and vanilla pet helpers.  The ferret's head is on -Z,
         * so both the head pivot and its centre offset use positive forward
         * distances in Hats space. */
        private static final float HEAD_FORWARD_OFFSET = 2.5F / 16.0F;
        // ModelFerret's main head box is 5 units tall, so its top is 2.5
        // units above the head pivot. This mirrors HelperWolf's 3-unit
        // top-of-head offset, adjusted for the ferret's 5-unit box.
        private static final float HAT_PIVOT_OFFSET_VERT = 2.5F / 16.0F;

        private FerretHelper() {
            super(EntityFerret.class);
        }

        @Override
        public float getRotatePointVert(EntityLivingBase entity) {
            EntityFerret ferret = (EntityFerret) entity;
            Anchor anchor = getAnchor(ferret, renderTick);
            // Anchor is the actual head joint. Hats adds its vertical offset
            // after this pivot, so keep the two transforms independent.
            return anchor.y;
        }

        @Override
        public float getRotatePointHori(EntityLivingBase entity) {
            // This is the head joint, not the head centre.  The forward
            // adjustment belongs in offsetPointHori so Hats applies it after
            // the head rotation; baking it into this world pivot makes the hat
            // stay over the chest whenever the ferret looks sideways.
            return getAnchor((EntityFerret) entity, renderTick).hori;
        }

        @Override
        public float getRotatePointSide(EntityLivingBase entity) {
            return getAnchor((EntityFerret) entity, renderTick).side;
        }

        @Override
        public float getPrevRotationYaw(EntityLivingBase entity) {
            return getEffectiveHeadAngle((EntityFerret) entity, 0.0F, 0);
        }

        @Override
        public float getRotationYaw(EntityLivingBase entity) {
            return getEffectiveHeadAngle((EntityFerret) entity, 1.0F, 0);
        }

        @Override
        public float getPrevRotationPitch(EntityLivingBase entity) {
            return getEffectiveHeadAngle((EntityFerret) entity, 0.0F, 1);
        }

        @Override
        public float getRotationPitch(EntityLivingBase entity) {
            return getEffectiveHeadAngle((EntityFerret) entity, 1.0F, 1);
        }

        @Override
        public float getPrevRotationRoll(EntityLivingBase entity) {
            return getEffectiveHeadAngle((EntityFerret) entity, 0.0F, 2);
        }

        @Override
        public float getRotationRoll(EntityLivingBase entity) {
            return getEffectiveHeadAngle((EntityFerret) entity, 1.0F, 2);
        }

        @Override
        public float getOffsetPointVert(EntityLivingBase entity) {
            return HAT_PIVOT_OFFSET_VERT;
        }

        @Override
        public float getOffsetPointHori(EntityLivingBase entity) {
            // Move from the chest/head joint to the centre of ModelFerret's
            // head box in head-local space.
            return HEAD_FORWARD_OFFSET;
        }

        @Override
        public float getHatScale(EntityLivingBase entity) {
            // Six-wide head at the ferret renderer's 0.7x scale.
            return 0.75F;
        }

        private static Anchor getAnchor(EntityFerret ferret, float partialTicks) {
            float partial = MathHelper.clamp_float(partialTicks, 0.0F, 1.0F);
            float lookYaw = ferret.getRenderLookYaw(partial);
            float bodyYaw = interpolateRotation(
                    ferret.prevRenderYawOffset,
                    ferret.renderYawOffset,
                    partial
            );
            float halfYaw = (float) Math.toRadians(
                    MathHelper.wrapAngleTo180_float(lookYaw - bodyYaw) * 0.5F
            );
            float halfPitch = (float) Math.toRadians(
                    ferret.getRenderLookPitch(partial) * 0.5F
            );

            float sinYaw = MathHelper.sin(halfYaw);
            float cosYaw = MathHelper.cos(halfYaw);
            float sinPitch = MathHelper.sin(halfPitch);
            float cosPitch = MathHelper.cos(halfPitch);

            // The chest origin is eight units in front of the body root and
            // the head origin is another eight-unit child translation. Only
            // the chest rotation moves that second translation; the first
            // translation is the unrotated body-to-chest joint. This mirrors
            // ModelFerret's actual child hierarchy instead of rotating the
            // whole sixteen-unit chain and letting the hat slide off while
            // the ferret looks around.
            // ModelRenderer applies Y rotation first, then X rotation.  Keep
            // the same order here: the chest's child head pivot moves in X
            // by both yaw and pitch, while its Y displacement is pitch-only.
            float x = -CHEST_HEAD_LENGTH * sinYaw * cosPitch;
            float y = CHEST_HEAD_LENGTH * sinPitch;
            float z = ROOT_Z - CHEST_HEAD_LENGTH - CHEST_HEAD_LENGTH * cosPitch * cosYaw;
            float rootY = ferret.isSitting() ? ROOT_SITTING_Y : ROOT_STANDING_Y;
            if (ferret.isSitting()) {
                float rootAngle = -0.02F;
                float rootSin = MathHelper.sin(rootAngle);
                float rootCos = MathHelper.cos(rootAngle);
                float rotatedY = y * rootCos - z * rootSin;
                float rotatedZ = y * rootSin + z * rootCos;
                y = rotatedY;
                z = rotatedZ;
            }
            return new Anchor(
                    MODEL_BASE_Y - (rootY + y) / 16.0F,
                    // Hats' Hori axis points toward the model front.  The
                    // actual ferret head joint is at negative model-Z.
                    -z / 16.0F,
                    // Hats translates the local point as -Side.  ModelRenderer
                    // rotates the chest's -Z child translation into x, so
                    // negate that model-space x once for Hats' side axis.
                    -x / 16.0F
            );
        }

        /**
         * ModelFerret applies the same half yaw/pitch rotation to chest and
         * head.  Two sequential Y-X rotations are not exactly one Y-X
         * rotation when both angles are non-zero: they contain a small roll.
         * Hats exposes that roll, so decompose the actual model matrix instead
         * of making the hat silently tilt against the head.
         */
        private static float getEffectiveHeadAngle(EntityFerret ferret, float partialTicks, int component) {
            float partial = MathHelper.clamp_float(partialTicks, 0.0F, 1.0F);
            float lookYaw = ferret.getRenderLookYaw(partial);
            float bodyYaw = interpolateRotation(
                    ferret.prevRenderYawOffset,
                    ferret.renderYawOffset,
                    partial
            );
            float halfYaw = (float) Math.toRadians(
                    MathHelper.wrapAngleTo180_float(lookYaw - bodyYaw) * 0.5F
            );
            float halfPitch = (float) Math.toRadians(
                    ferret.getRenderLookPitch(partial) * 0.5F
            );
            float sinYaw = MathHelper.sin(halfYaw);
            float cosYaw = MathHelper.cos(halfYaw);
            float sinPitch = MathHelper.sin(halfPitch);
            float cosPitch = MathHelper.cos(halfPitch);

            // A = (Ry(halfYaw) Rx(halfPitch))^2, matching ModelRenderer's
            // chest -> head child order. Extract Hats' Y-X-Z Euler angles.
            float matrix02 = sinYaw * (cosYaw * cosPitch * (1.0F + cosPitch)
                    - sinPitch * sinPitch);
            float matrix22 = -sinYaw * sinYaw * cosPitch
                    - cosYaw * sinPitch * sinPitch
                    + cosYaw * cosYaw * cosPitch * cosPitch;
            float matrix12 = -sinPitch * cosPitch * (1.0F + cosYaw);
            float matrix10 = sinPitch * sinYaw;
            float matrix11 = cosPitch * cosPitch - cosYaw * sinPitch * sinPitch;

            float pitchSin = MathHelper.clamp_float(-matrix12, -1.0F, 1.0F);
            if (component == 0) {
                return bodyYaw + (float) Math.toDegrees(Math.atan2(matrix02, matrix22));
            }
            if (component == 1) {
                return (float) Math.toDegrees(Math.asin(pitchSin));
            }
            return (float) Math.toDegrees(Math.atan2(matrix10, matrix11));
        }

        private static float interpolateRotation(float previous, float current, float partialTicks) {
            return previous + MathHelper.wrapAngleTo180_float(current - previous) * partialTicks;
        }

        private static final class Anchor {
            private final float y;
            private final float hori;
            private final float side;

            private Anchor(float y, float hori, float side) {
                this.y = y;
                this.hori = hori;
                this.side = side;
            }
        }

    }
}
