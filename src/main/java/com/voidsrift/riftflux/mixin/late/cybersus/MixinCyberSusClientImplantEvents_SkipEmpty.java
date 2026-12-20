package com.voidsrift.riftflux.mixin.late.cybersus;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips CyberSus ClientImplantEvents.renderWorldLast's per-player glPushMatrix, SusVec3
 * allocation, glTranslated, capturing lambda allocation, and glPopMatrix when no loaded player has
 * any equipped implants.
 */
@Pseudo
@Mixin(targets = "com.suslovila.cybersus.client.clientProcess.ClientImplantEvents", remap = false)
public abstract class MixinCyberSusClientImplantEvents_SkipEmpty {

    @Unique
    private static final MethodHandle RIFTFLUX$GET_DATA;

    @Unique
    private static final MethodHandle RIFTFLUX$GET_STORAGE;

    @Unique
    private static final MethodHandle RIFTFLUX$GET_HOLDERS;

    @Unique
    private static final MethodHandle RIFTFLUX$GET_IMPLANTS;

    @Unique
    private static final boolean RIFTFLUX$READY;

    static {
        MethodHandle getData = null, getStorage = null, getHolders = null, getImplants = null;
        boolean ok = false;
        try {
            ClassLoader cl = MixinCyberSusClientImplantEvents_SkipEmpty.class.getClassLoader();
            Class<?> dataCls = Class.forName("com.suslovila.cybersus.extendedData.CybersusPlayerExtendedData", false, cl);
            Class<?> storageCls = Class.forName("com.suslovila.cybersus.api.implants.ImplantStorage", false, cl);
            Class<?> holderCls = Class.forName("com.suslovila.cybersus.api.implants.ImplantStorage$ImplantTypeHolder", false, cl);
            MethodHandles.Lookup lookup = MethodHandles.lookup();
            Method mGet = dataCls.getMethod("get", EntityPlayer.class);
            getData = lookup.unreflect(mGet).asType(MethodType.methodType(Object.class, EntityPlayer.class));
            Field fStorage = dataCls.getField("implantStorage");
            getStorage = lookup.unreflectGetter(fStorage).asType(MethodType.methodType(Object.class, Object.class));
            Field fHolders = storageCls.getDeclaredField("implantsByType");
            fHolders.setAccessible(true);
            getHolders = lookup.unreflectGetter(fHolders).asType(MethodType.methodType(Object[].class, Object.class));
            Field fImplants = holderCls.getDeclaredField("implants");
            fImplants.setAccessible(true);
            getImplants = lookup.unreflectGetter(fImplants).asType(MethodType.methodType(ItemStack[].class, Object.class));
            ok = true;
        } catch (Throwable ignored) {
            ok = false;
        }
        RIFTFLUX$GET_DATA = getData;
        RIFTFLUX$GET_STORAGE = getStorage;
        RIFTFLUX$GET_HOLDERS = getHolders;
        RIFTFLUX$GET_IMPLANTS = getImplants;
        RIFTFLUX$READY = ok;
    }

    @Unique
    private static boolean riftflux$hasAnyImplant(EntityPlayer player) throws Throwable {
        Object data = RIFTFLUX$GET_DATA.invokeExact(player);
        if (data == null) {
            return false;
        }
        Object storage = RIFTFLUX$GET_STORAGE.invokeExact(data);
        if (storage == null) {
            return false;
        }
        Object[] holders = (Object[]) RIFTFLUX$GET_HOLDERS.invokeExact(storage);
        if (holders == null) {
            return false;
        }
        for (int i = 0; i < holders.length; i++) {
            Object holder = holders[i];
            if (holder == null) {
                continue;
            }
            ItemStack[] stacks = (ItemStack[]) RIFTFLUX$GET_IMPLANTS.invokeExact(holder);
            if (stacks == null) {
                continue;
            }
            for (int j = 0; j < stacks.length; j++) {
                if (stacks[j] != null) {
                    return true;
                }
            }
        }
        return false;
    }

    @Inject(
            method = "renderWorldLast(Lnet/minecraftforge/client/event/RenderWorldLastEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private void riftflux$skipEmptyImplantsWorldLast(RenderWorldLastEvent event, CallbackInfo ci) {
        if (!RIFTFLUX$READY) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer self = mc == null ? null : mc.thePlayer;
        if (self == null || self.worldObj == null) {
            ci.cancel();
            return;
        }
        try {
            List<?> players = self.worldObj.playerEntities;
            for (int i = 0, n = players.size(); i < n; i++) {
                Object obj = players.get(i);
                if (obj instanceof EntityPlayer && riftflux$hasAnyImplant((EntityPlayer) obj)) {
                    return;
                }
            }
            if (riftflux$hasAnyImplant(self)) {
                return;
            }
            ci.cancel();
        } catch (Throwable ignored) {
        }
    }
}
