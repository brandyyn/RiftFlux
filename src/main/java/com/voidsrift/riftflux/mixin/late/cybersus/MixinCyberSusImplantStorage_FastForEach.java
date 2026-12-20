package com.voidsrift.riftflux.mixin.late.cybersus;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.function.BiConsumer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces CyberSus ImplantStorage.forEachImplant(BiConsumer)'s per-frame Java 8 Stream
 * pipeline (Arrays.stream + Spliterator + capturing lambda) with a zero-allocation loop.
 */
@Pseudo
@Mixin(targets = "com.suslovila.cybersus.api.implants.ImplantStorage", remap = false)
public abstract class MixinCyberSusImplantStorage_FastForEach {
    @Unique
    private static final MethodHandle RIFTFLUX$HOLDERS_GETTER;
    @Unique
    private static final MethodHandle RIFTFLUX$IMPLANTS_GETTER;
    @Unique
    private static final MethodHandle RIFTFLUX$TYPE_GETTER;
    @Unique
    private static final MethodHandle RIFTFLUX$FIRST_SLOT;
    @Unique
    private static final boolean RIFTFLUX$HANDLES_READY;

    static {
        MethodHandle holders = null, implants = null, type = null, firstSlot = null;
        boolean ok = false;
        try {
            ClassLoader cl = MixinCyberSusImplantStorage_FastForEach.class.getClassLoader();
            Class<?> storageCls = Class.forName("com.suslovila.cybersus.api.implants.ImplantStorage", false, cl);
            Class<?> holderCls = Class.forName("com.suslovila.cybersus.api.implants.ImplantStorage$ImplantTypeHolder", false, cl);
            Class<?> typeCls = Class.forName("com.suslovila.cybersus.api.implants.ImplantType", false, cl);
            MethodHandles.Lookup lookup = MethodHandles.lookup();
            Field fHolders = storageCls.getDeclaredField("implantsByType");
            fHolders.setAccessible(true);
            holders = lookup.unreflectGetter(fHolders).asType(MethodType.methodType(Object[].class, Object.class));
            Field fImplants = holderCls.getDeclaredField("implants");
            fImplants.setAccessible(true);
            implants = lookup.unreflectGetter(fImplants).asType(MethodType.methodType(ItemStack[].class, Object.class));
            Field fType = holderCls.getDeclaredField("implantType");
            fType.setAccessible(true);
            type = lookup.unreflectGetter(fType).asType(MethodType.methodType(Object.class, Object.class));
            Method mFirst = typeCls.getMethod("getFirstSlotIndexOf", typeCls);
            firstSlot = lookup.unreflect(mFirst).asType(MethodType.methodType(int.class, Object.class));
            ok = true;
        } catch (Throwable ignored) {
            ok = false;
        }
        RIFTFLUX$HOLDERS_GETTER = holders;
        RIFTFLUX$IMPLANTS_GETTER = implants;
        RIFTFLUX$TYPE_GETTER = type;
        RIFTFLUX$FIRST_SLOT = firstSlot;
        RIFTFLUX$HANDLES_READY = ok;
    }

    @Inject(
            method = "forEachImplant(Ljava/util/function/BiConsumer;)V",
            at = @At("HEAD"),
            cancellable = true,
            require = 1
    )
    private void riftflux$fastForEachImplant(BiConsumer<Integer, ItemStack> consumer, CallbackInfo ci) {
        if (!RIFTFLUX$HANDLES_READY || consumer == null) {
            return;
        }
        try {
            Object[] holders = (Object[]) RIFTFLUX$HOLDERS_GETTER.invokeExact((Object) this);
            if (holders != null) {
                for (int i = 0; i < holders.length; i++) {
                    Object holder = holders[i];
                    if (holder == null) {
                        continue;
                    }
                    ItemStack[] stacks = (ItemStack[]) RIFTFLUX$IMPLANTS_GETTER.invokeExact(holder);
                    if (stacks == null) {
                        continue;
                    }
                    int firstIdx = -1;
                    for (int j = 0; j < stacks.length; j++) {
                        ItemStack stack = stacks[j];
                        if (stack != null) {
                            if (firstIdx < 0) {
                                Object typeObj = RIFTFLUX$TYPE_GETTER.invokeExact(holder);
                                firstIdx = (int) RIFTFLUX$FIRST_SLOT.invokeExact(typeObj);
                            }
                            consumer.accept(firstIdx + j, stack);
                        }
                    }
                }
            }
            ci.cancel();
        } catch (Throwable ignored) {
            // Fall through to original stream implementation on any unexpected error
        }
    }
}
