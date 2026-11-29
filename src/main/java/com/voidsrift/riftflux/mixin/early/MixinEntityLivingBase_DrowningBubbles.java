package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Drowning bubbles and sounds: any living entity whose head is underwater (players, pets, monsters) breathes out
 * bubble particles at its mouth once its air falls to {@code DrowningBubblesAirPercent}, and gurgles once the air bar
 * is empty. Client-only and only registered when
 * {@code DrowningBubbles} or {@code DrowningSounds} is enabled.
 *
 * <p>The air value is the vanilla air DataWatcher entry, which the server already syncs for every entity, so no
 * packets or extra state are needed. Mobs that breathe underwater (squid, water breathing, slimes with SlimesNoDrown)
 * never lose air and are rejected by the air check.
 */
@Mixin(EntityLivingBase.class)
public abstract class MixinEntityLivingBase_DrowningBubbles {
    /** Emit every 4 ticks, staggered per entity so a drowning crowd does not burst on the same tick. */
    @Unique
    private static final int RIFTFLUX$BUBBLE_INTERVAL_MASK = 3;
    @Unique
    private static final int RIFTFLUX$GURGLE_CHANCE = 4;
    @Unique
    private static final String RIFTFLUX$GURGLE_SOUND = "riftflux:drowning_gurgle";

    @Inject(method = "onEntityUpdate()V", at = @At("HEAD"))
    private void riftflux$drowningBubbles(CallbackInfo ci) {
        EntityLivingBase self = (EntityLivingBase) (Object) this;
        World world = self.worldObj;
        // Cheapest decisive checks first: side, stagger, cached body-in-water flag. The air read takes the
        // DataWatcher lock and the head check queries a block, so both run only for in-water entities on their tick.
        if (!world.isRemote
                || ((self.ticksExisted + self.getEntityId()) & RIFTFLUX$BUBBLE_INTERVAL_MASK) != 0
                || !self.isInWater()) {
            return;
        }
        int air = self.getAir();
        boolean bubbles = ModConfig.drowningBubbles && air <= ModConfig.drowningBubblesMaxAir;
        boolean gurgle = ModConfig.drowningSounds && air <= 0;
        if ((!bubbles && !gurgle)
                || !self.isEntityAlive()
                || self.isInvisible()
                || !self.isInsideOfMaterial(Material.water)) {
            return;
        }

        // Mouth position: just below eye height (vanilla eye height is 0.85 * height for mobs; 1.53 for players)
        // and half the body width forward along the head's facing.
        float yaw = self.rotationYawHead * ((float) Math.PI / 180.0F);
        double forward = self.width * 0.5D;
        double x = self.posX - MathHelper.sin(yaw) * forward;
        double y = self.boundingBox.minY + self.height * 0.85D;
        double z = self.posZ + MathHelper.cos(yaw) * forward;

        if (bubbles) {
            int count = 1 + world.rand.nextInt(2);
            for (int i = 0; i < count; i++) {
                world.spawnParticle("bubble",
                        x + (world.rand.nextDouble() - 0.5D) * 0.15D,
                        y + (world.rand.nextDouble() - 0.5D) * 0.15D,
                        z + (world.rand.nextDouble() - 0.5D) * 0.15D,
                        self.motionX, self.motionY + 0.05D, self.motionZ);
            }
        }
        // One gurgle per ~16 ticks on average (1 in 4 of the 4-tick checks), randomised so it does not pulse.
        if (gurgle && world.rand.nextInt(RIFTFLUX$GURGLE_CHANCE) == 0) {
            // Bigger bodies gurgle lower; pitched down from the bubble-blow samples for a muffled underwater tone.
            float pitch = 0.95F - Math.min(self.width, 2.0F) * 0.2F + world.rand.nextFloat() * 0.15F;
            // Client world: plays locally without a packet; distance falloff is vanilla's 16 blocks.
            world.playSound(x, y, z, RIFTFLUX$GURGLE_SOUND, 0.5F, pitch, false);
        }
    }
}
