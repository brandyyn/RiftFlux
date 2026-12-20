package com.voidsrift.riftflux.mixin.late.villagenames;

import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.event.entity.living.LivingEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Rejects unaffected entities in VillageNames' EntityMonitorHandler.onLivingUpdateEvent before
 * it allocates strings via entity.getClass().toString().substring(6) on every living entity tick.
 */
@Pseudo
@Mixin(targets = "astrotibs.villagenames.handler.EntityMonitorHandler", remap = false)
public abstract class MixinVillageNamesEntityMonitorHandler_FastFilter {
    @Unique
    private static final String WITCHERY_VILLAGE_GUARD = "com.emoniph.witchery.entity.EntityVillageGuard";

    @Unique
    private static final ClassValue<Boolean> RIFTFLUX_IS_HANDLED_CLASS = new ClassValue<Boolean>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            if (type == EntityVillager.class || WITCHERY_VILLAGE_GUARD.equals(type.getName())) {
                return Boolean.TRUE;
            }
            if (EntityPlayerMP.class.isAssignableFrom(type)) {
                return Boolean.TRUE;
            }
            if (EntityZombie.class.isAssignableFrom(type) && !EntityPigZombie.class.isAssignableFrom(type)) {
                return Boolean.TRUE;
            }
            return Boolean.FALSE;
        }
    };

    @Inject(method = "onLivingUpdateEvent", at = @At("HEAD"), cancellable = true, require = 1)
    private void riftflux$skipUnaffectedLivingEntities(LivingEvent.LivingUpdateEvent event, CallbackInfo ci) {
        Entity entity = event != null ? event.entity : null;
        if (entity == null || !RIFTFLUX_IS_HANDLED_CLASS.get(entity.getClass())) {
            ci.cancel();
        }
    }
}
