package com.voidsrift.riftflux.avatar.glider;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.campfire.common.blocks.CampfireBackportBlocks;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;
import net.minecraftforge.event.world.ExplosionEvent;

import java.util.List;

/**
 * Lift sources for active Avatar gliders: rising thermals above fire/lit campfires, and
 * upward launches from nearby explosions.
 */
public final class GliderThermals {

    private GliderThermals() {
    }

    /**
     * Applies the fire updraft to an airborne gliding player. Called from the glider tick
     * after the descent clamp so the thermal can overcome it. Scans only the column below
     * the player, stopping at the first solid block, so cost is bounded by the configured height.
     */
    static void applyFireUpdraft(EntityPlayer player) {
        // Player movement is client-authoritative: the server copy of motionY is never used
        // to move the player, so scanning there would be wasted work.
        if (!ModConfig.gliderFireUpdraft || !player.worldObj.isRemote || player.isSneaking()) {
            return;
        }
        double maxRise = ModConfig.gliderUpdraftMaxRise;
        if (player.motionY >= maxRise) {
            return;
        }
        World world = player.worldObj;
        int x = MathHelper.floor_double(player.posX);
        int z = MathHelper.floor_double(player.posZ);
        int feetY = MathHelper.floor_double(player.boundingBox.minY);
        int height = ModConfig.gliderUpdraftHeight;
        for (int depth = 0; depth <= height; depth++) {
            int y = feetY - depth;
            if (y < 0) {
                return;
            }
            Block block = world.getBlock(x, y, z);
            if (block == Blocks.fire || CampfireBackportBlocks.isLitCampfire(block)) {
                // Full strength right above the source, fading linearly towards the top.
                double strength = 1.0 - (double) depth / (double) (height + 1);
                player.motionY = Math.min(maxRise, player.motionY + ModConfig.gliderUpdraftAcceleration * strength);
                return;
            }
            Material material = block.getMaterial();
            if (material.blocksMovement() || material.isLiquid()) {
                return;
            }
        }
    }

    /** Registered only when {@link ModConfig#gliderExplosionBoost} is enabled. */
    public static final class ExplosionHandler {
        @SubscribeEvent
        public void onDetonate(ExplosionEvent.Detonate event) {
            if (event.world.isRemote || !GliderState.anyGliding()) {
                return;
            }
            Explosion explosion = event.explosion;
            double reach = explosion.explosionSize * 2.0;
            if (reach <= 0.0) {
                return;
            }
            List<Entity> entities = event.getAffectedEntities();
            for (int i = 0, n = entities.size(); i < n; i++) {
                Entity entity = entities.get(i);
                if (!(entity instanceof EntityPlayer)) {
                    continue;
                }
                EntityPlayer player = (EntityPlayer) entity;
                String name = player.getCommandSenderName();
                if (name == null || !GliderState.isPlayerGliding(name)) {
                    continue;
                }
                double distance = player.getDistance(explosion.explosionX, explosion.explosionY, explosion.explosionZ);
                double falloff = 1.0 - distance / reach;
                if (falloff <= 0.0) {
                    continue;
                }
                double boost = ModConfig.gliderExplosionBoostStrength * falloff;
                if (player.motionY < boost) {
                    player.motionY = boost;
                }
                player.fallDistance = 0.0f;
                // Player motion is client-authoritative; this sends the new velocity to the client.
                player.velocityChanged = true;
            }
        }
    }
}
