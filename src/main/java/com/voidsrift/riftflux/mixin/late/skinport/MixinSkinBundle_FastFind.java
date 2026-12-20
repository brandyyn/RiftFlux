package com.voidsrift.riftflux.mixin.late.skinport;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Replaces SkinPort SkinBundle's per-call Java Stream pipeline (stream().filter().findFirst())
 * with an allocation-free loop over the underlying skin collection.
 */
@Pseudo
@Mixin(targets = "lain.mods.skins.api.SkinBundle", remap = false)
public abstract class MixinSkinBundle_FastFind {

    @Shadow(remap = false)
    protected AtomicReference<Collection<?>> ref;

    @Unique
    private static final MethodHandle RIFTFLUX$IS_READY;

    @Unique
    private static final MethodHandle RIFTFLUX$GET_SKIN_TYPE;

    @Unique
    private static final MethodHandle RIFTFLUX$GET_DATA;

    @Unique
    private static final Object RIFTFLUX$DUMMY;

    @Unique
    private static final boolean RIFTFLUX$READY;

    static {
        MethodHandle isReady = null, getType = null, getData = null;
        Object dummy = null;
        boolean ok = false;
        try {
            ClassLoader cl = MixinSkinBundle_FastFind.class.getClassLoader();
            Class<?> iSkinCls = Class.forName("lain.mods.skins.api.interfaces.ISkin", false, cl);
            Class<?> apiCls = Class.forName("lain.mods.skins.api.SkinProviderAPI", false, cl);
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            isReady = lookup.findVirtual(iSkinCls, "isDataReady", MethodType.methodType(boolean.class))
                    .asType(MethodType.methodType(boolean.class, Object.class));
            getType = lookup.findVirtual(iSkinCls, "getSkinType", MethodType.methodType(String.class))
                    .asType(MethodType.methodType(String.class, Object.class));
            getData = lookup.findVirtual(iSkinCls, "getData", MethodType.methodType(ByteBuffer.class))
                    .asType(MethodType.methodType(ByteBuffer.class, Object.class));
            Field fDummy = apiCls.getField("DUMMY");
            dummy = fDummy.get(null);
            ok = dummy != null;
        } catch (Throwable ignored) {
            ok = false;
        }
        RIFTFLUX$IS_READY = isReady;
        RIFTFLUX$GET_SKIN_TYPE = getType;
        RIFTFLUX$GET_DATA = getData;
        RIFTFLUX$DUMMY = dummy;
        RIFTFLUX$READY = ok;
    }

    @Unique
    private Object riftflux$findFirstReady() throws Throwable {
        Collection<?> skins = this.ref == null ? null : this.ref.get();
        if (skins == null || skins.isEmpty()) {
            return null;
        }
        if (skins instanceof List<?>) {
            List<?> list = (List<?>) skins;
            for (int i = 0, n = list.size(); i < n; i++) {
                Object skin = list.get(i);
                if (skin != null && (boolean) RIFTFLUX$IS_READY.invokeExact(skin)) {
                    return skin;
                }
            }
            return null;
        }
        for (Object skin : skins) {
            if (skin != null && (boolean) RIFTFLUX$IS_READY.invokeExact(skin)) {
                return skin;
            }
        }
        return null;
    }

    @Inject(method = "isDataReady()Z", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void riftflux$fastIsDataReady(CallbackInfoReturnable<Boolean> cir) {
        if (!RIFTFLUX$READY) {
            return;
        }
        try {
            Object found = this.riftflux$findFirstReady();
            cir.setReturnValue(found != null
                    ? Boolean.TRUE
                    : Boolean.valueOf((boolean) RIFTFLUX$IS_READY.invokeExact(RIFTFLUX$DUMMY)));
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "getSkinType()Ljava/lang/String;", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void riftflux$fastGetSkinType(CallbackInfoReturnable<String> cir) {
        if (!RIFTFLUX$READY) {
            return;
        }
        try {
            Object found = this.riftflux$findFirstReady();
            Object target = found != null ? found : RIFTFLUX$DUMMY;
            cir.setReturnValue((String) RIFTFLUX$GET_SKIN_TYPE.invokeExact(target));
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "getData()Ljava/nio/ByteBuffer;", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void riftflux$fastGetData(CallbackInfoReturnable<ByteBuffer> cir) {
        if (!RIFTFLUX$READY) {
            return;
        }
        try {
            Object found = this.riftflux$findFirstReady();
            Object target = found != null ? found : RIFTFLUX$DUMMY;
            cir.setReturnValue((ByteBuffer) RIFTFLUX$GET_DATA.invokeExact(target));
        } catch (Throwable ignored) {
        }
    }

    @Inject(method = "find()Ljava/util/Optional;", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void riftflux$fastFind(CallbackInfoReturnable<Optional<?>> cir) {
        if (!RIFTFLUX$READY) {
            return;
        }
        try {
            Object found = this.riftflux$findFirstReady();
            cir.setReturnValue(found != null ? Optional.of(found) : Optional.empty());
        } catch (Throwable ignored) {
        }
    }
}
