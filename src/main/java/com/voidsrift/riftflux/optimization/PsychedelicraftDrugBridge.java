package com.voidsrift.riftflux.optimization;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.util.Collection;

/**
 * Typed MethodHandle bridge for Psychedelicraft's DrugProperties / Drug classes so
 * MixinPsychedelicraftDrugRenderer_FastSoberOverlay can inspect drug state once per tick without
 * compile-time dependency or per-frame reflection.
 */
public final class PsychedelicraftDrugBridge {
    private static final MethodHandle GET_HURT_OVERLAY_ENABLED;
    private static final MethodHandle GET_HAS_CHANGES;
    private static final MethodHandle GET_ALL_DRUGS;
    private static final MethodHandle DRUG_GET_ACTIVE_VALUE;
    private static final boolean AVAILABLE;

    static {
        MethodHandle hurtEnabled = null;
        MethodHandle hasChanges = null;
        MethodHandle getAllDrugs = null;
        MethodHandle getActiveValue = null;
        boolean ok = false;
        try {
            MethodHandles.Lookup lookup = MethodHandles.lookup();
            Class<?> propsCls = Class.forName("ivorius.psychedelicraft.entities.drugs.DrugProperties");
            Class<?> drugCls = Class.forName("ivorius.psychedelicraft.entities.drugs.Drug");

            Field hurtField = propsCls.getField("hurtOverlayEnabled");
            hurtEnabled = lookup.unreflectGetter(hurtField).asType(MethodType.methodType(boolean.class));

            Field changesField = propsCls.getField("hasChanges");
            hasChanges = lookup.unreflectGetter(changesField).asType(MethodType.methodType(boolean.class, Object.class));

            getAllDrugs = lookup.findVirtual(propsCls, "getAllDrugs", MethodType.methodType(Collection.class))
                    .asType(MethodType.methodType(Collection.class, Object.class));

            getActiveValue = lookup.findVirtual(drugCls, "getActiveValue", MethodType.methodType(double.class))
                    .asType(MethodType.methodType(double.class, Object.class));
            ok = true;
        } catch (Throwable ignored) {
            ok = false;
        }
        GET_HURT_OVERLAY_ENABLED = hurtEnabled;
        GET_HAS_CHANGES = hasChanges;
        GET_ALL_DRUGS = getAllDrugs;
        DRUG_GET_ACTIVE_VALUE = getActiveValue;
        AVAILABLE = ok;
    }

    private PsychedelicraftDrugBridge() {
    }

    public static boolean isAvailable() {
        return AVAILABLE;
    }

    public static boolean isHurtOverlayEnabled() {
        if (!AVAILABLE) {
            return true;
        }
        try {
            return (boolean) GET_HURT_OVERLAY_ENABLED.invokeExact();
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static boolean hasChanges(Object drugProperties) {
        if (!AVAILABLE || drugProperties == null) {
            return true;
        }
        try {
            return (boolean) GET_HAS_CHANGES.invokeExact(drugProperties);
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static boolean hasAnyActiveDrug(Object drugProperties) {
        if (!AVAILABLE || drugProperties == null) {
            return true;
        }
        try {
            Collection<?> drugs = (Collection<?>) GET_ALL_DRUGS.invokeExact(drugProperties);
            if (drugs == null || drugs.isEmpty()) {
                return false;
            }
            for (Object drug : drugs) {
                if (drug != null && (double) DRUG_GET_ACTIVE_VALUE.invokeExact(drug) > 0.0D) {
                    return true;
                }
            }
            return false;
        } catch (Throwable ignored) {
            return true;
        }
    }
}
