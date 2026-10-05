package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import java.util.Collections;
import java.util.List;
import net.minecraft.tileentity.MobSpawnerBaseLogic;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.lib.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Cheaper mob spawner ticks.
 * <ul>
 * <li>Vanilla asks "is a player within 16 blocks?" every tick for every spawner, on client and server, by looping
 * over every player. The answer is now cached and refreshed every MobSpawnerActivationCheckInterval ticks, so a
 * spawner wakes or sleeps up to that much later.</li>
 * <li>The "max mobs of this type nearby" limit (vanilla 6, stored per spawner) can be overridden by
 * MobSpawnerMaxNearbyMobs; 0 removes the limit and also skips the nearby-entity search entirely.</li>
 * </ul>
 */
@Mixin(MobSpawnerBaseLogic.class)
public abstract class MixinMobSpawnerBaseLogic_Performance {
    @Shadow
    private int maxNearbyEntities;

    @Shadow
    public abstract int getSpawnerX();

    @Shadow
    public abstract int getSpawnerZ();

    @Unique
    private boolean riftflux$activated;
    /** Ticks until the next player check; starts at 0 so a spawner checks on its first tick. */
    @Unique
    private int riftflux$activationCountdown;

    @Redirect(method = "updateSpawner", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/tileentity/MobSpawnerBaseLogic;isActivated()Z"))
    private boolean riftflux$cachedActivation(MobSpawnerBaseLogic spawner) {
        int interval = ModConfig.mobSpawnerActivationCheckInterval;
        if (interval <= 1) {
            return spawner.isActivated();
        }
        if (--this.riftflux$activationCountdown <= 0) {
            this.riftflux$activated = spawner.isActivated();
            // Spread spawners across ticks by position so a room full of them does not check on the same tick.
            int stagger = (this.getSpawnerX() * 31 + this.getSpawnerZ()) & 0x7FFFFFFF;
            this.riftflux$activationCountdown = this.riftflux$activationCountdown < 0
                    ? 1 + stagger % interval
                    : interval;
        }
        return this.riftflux$activated;
    }

    @Redirect(method = "updateSpawner", at = @At(value = "FIELD",
            target = "Lnet/minecraft/tileentity/MobSpawnerBaseLogic;maxNearbyEntities:I", opcode = Opcodes.GETFIELD))
    private int riftflux$nearbyLimit(MobSpawnerBaseLogic spawner) {
        int configured = ModConfig.mobSpawnerMaxNearbyMobs;
        return configured < 0 ? this.maxNearbyEntities : configured == 0 ? Integer.MAX_VALUE : configured;
    }

    /** With no nearby limit the search result is never needed, so it is skipped. */
    @Redirect(method = "updateSpawner", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/World;getEntitiesWithinAABB(Ljava/lang/Class;Lnet/minecraft/util/AxisAlignedBB;)Ljava/util/List;"))
    private List riftflux$nearbyMobs(World world, Class entityClass, AxisAlignedBB box) {
        if (ModConfig.mobSpawnerMaxNearbyMobs == 0) {
            return Collections.emptyList();
        }
        return world.getEntitiesWithinAABB(entityClass, box);
    }
}
