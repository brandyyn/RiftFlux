package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.spawning.PlayerProximityZones;
import cpw.mods.fml.common.eventhandler.Event;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Cheaper natural despawning. Vanilla runs every mob's despawn check every tick and loops over every player in the
 * dimension to find the closest one. Here:
 * <ul>
 * <li>each mob checks every MobDespawnCheckInterval ticks (a power of two, keyed off its own age, so mobs are spread
 * across ticks and Forge's AllowDespawn event keeps its every-32-ticks timing);</li>
 * <li>the closest-player distance is replaced by one lookup in {@link PlayerProximityZones}: near (within ~2 chunks,
 * covers vanilla's 32 blocks) keeps the mob, mid (within ~8 chunks, covers 128 blocks) allows the random despawn,
 * far despawns it. Distances are by chunk and horizontal only, so the bands are slightly wider than vanilla's;</li>
 * <li>the random despawn chance is scaled by the interval, so mobs despawn at vanilla's average rate.</li>
 * </ul>
 * Same order and outcomes as vanilla's despawnEntity otherwise: persistent mobs never despawn, the Forge event can
 * force or block a despawn, and mobs whose canDespawn() is false are kept.
 */
@Mixin(EntityLiving.class)
public abstract class MixinEntityLiving_DespawnInterval extends EntityLivingBase {
    @Shadow
    private boolean persistenceRequired;

    private MixinEntityLiving_DespawnInterval(World world) {
        super(world);
    }

    @Shadow
    protected abstract boolean canDespawn();

    @Inject(method = "despawnEntity", at = @At("HEAD"), cancellable = true)
    private void riftflux$despawn(CallbackInfo ci) {
        ci.cancel();
        int interval = ModConfig.mobDespawnCheckInterval;
        int mask = interval - 1;
        if ((this.entityAge & mask) != mask) {
            return;
        }
        if (this.persistenceRequired) {
            this.entityAge = 0;
            return;
        }
        Event.Result result;
        if ((this.entityAge & 0x1F) == 0x1F
                && (result = ForgeEventFactory.canEntityDespawn((EntityLiving) (Object) this)) != Event.Result.DEFAULT) {
            if (result == Event.Result.DENY) {
                this.entityAge = 0;
            } else {
                this.setDead();
            }
            return;
        }
        int zone = PlayerProximityZones.zoneAt(this.worldObj,
                MathHelper.floor_double(this.posX) >> 4, MathHelper.floor_double(this.posZ) >> 4);
        if (zone == PlayerProximityZones.NO_PLAYERS) {
            return;
        }
        if (zone == PlayerProximityZones.NEAR) {
            this.entityAge = 0;
            return;
        }
        if (!this.canDespawn()) {
            return;
        }
        if (zone == PlayerProximityZones.FAR
                || this.entityAge > 600 && this.rand.nextInt(Math.max(1, 800 / interval)) == 0) {
            this.setDead();
        }
    }
}
