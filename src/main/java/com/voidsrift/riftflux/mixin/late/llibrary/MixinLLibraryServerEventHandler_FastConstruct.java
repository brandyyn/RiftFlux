package com.voidsrift.riftflux.mixin.late.llibrary;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import net.minecraftforge.event.entity.EntityEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips LLibrary ServerEventHandler.onEntityConstructing's Java Stream + capturing lambda pipeline
 * when EntityPropertiesHandler's cache already records zero registered properties for the entity
 * class (e.g. EntityFX particles, items, arrows, and non-LLibrary mobs).
 */
@Pseudo
@Mixin(targets = "net.ilexiconn.llibrary.server.ServerEventHandler", remap = false)
public abstract class MixinLLibraryServerEventHandler_FastConstruct {

    @Unique
    private static final Map<?, ?> RIFTFLUX$PROPERTIES_CACHE = riftflux$resolveCache();

    @Unique
    private static Map<?, ?> riftflux$resolveCache() {
        try {
            ClassLoader cl = MixinLLibraryServerEventHandler_FastConstruct.class.getClassLoader();
            Class<?> handlerCls = Class.forName("net.ilexiconn.llibrary.server.entity.EntityPropertiesHandler", false, cl);
            Object instance = handlerCls.getField("INSTANCE").get(null);
            if (instance == null) {
                return null;
            }
            Field cacheField = handlerCls.getDeclaredField("entityPropertiesCache");
            cacheField.setAccessible(true);
            Object map = cacheField.get(instance);
            return map instanceof Map<?, ?> ? (Map<?, ?>) map : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Inject(
            method = "onEntityConstructing(Lnet/minecraftforge/event/entity/EntityEvent$EntityConstructing;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private void riftflux$skipEmptyCachedEntityProperties(EntityEvent.EntityConstructing event, CallbackInfo ci) {
        if (RIFTFLUX$PROPERTIES_CACHE == null || event == null || event.entity == null) {
            return;
        }
        Object cached = RIFTFLUX$PROPERTIES_CACHE.get(event.entity.getClass());
        if (cached instanceof List<?> && ((List<?>) cached).isEmpty()) {
            ci.cancel();
        }
    }
}
