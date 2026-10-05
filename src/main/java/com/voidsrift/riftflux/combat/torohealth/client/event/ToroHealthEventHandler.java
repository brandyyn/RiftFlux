package com.voidsrift.riftflux.combat.torohealth.client.event;

import com.voidsrift.riftflux.combat.torohealth.client.particle.DamageParticles;
import com.voidsrift.riftflux.combat.torohealth.mixins.EntityLivingBaseExt;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

public class ToroHealthEventHandler {

    /**
     * A living entity's health changed on the client: a metadata update from the server (MixinDataWatcher_EntitySync)
     * or setHealth (the local player). Replaces a LivingUpdateEvent handler that compared every entity's health every
     * tick. Only reached for entities with the ToroHealth mixin, which is applied on the client when particles are on.
     */
    public static void onClientHealthChanged(EntityLivingBase entity) {
        if (entity.worldObj == null || !entity.worldObj.isRemote) {
            return;
        }

        final EntityLivingBaseExt ext = (EntityLivingBaseExt) entity;
        final int prevHp = MathHelper.floor_float(ext.riftflux$getToroHealthPrevHealth());
        final int hp = MathHelper.floor_float(entity.getHealth());

        // Avoid treating initial spawn sync as a giant heal.
        if (hp > prevHp + 2 && entity.ticksExisted < 5) {
            ext.riftflux$setToroHealthPrevHealth(hp);
            return;
        }

        if (hp == prevHp) {
            return;
        }

        // Damage popoffs are server-synced; healing can be derived client-side.
        if (hp > prevHp) {
            DamageParticles.spawnDamageParticle(entity, prevHp - hp);
        }

        ext.riftflux$setToroHealthPrevHealth(hp);
    }
}
