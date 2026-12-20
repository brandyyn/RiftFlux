package com.voidsrift.riftflux.mixin.late.pneumaticcraft;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Skips PneumaticCraft ClientSemiBlockManager's per-frame glPushMatrix, glTranslated, and
 * RenderHelper.enableStandardItemLighting() when the world has no semiblocks.
 */
@Pseudo
@Mixin(targets = "pneumaticCraft.client.semiblock.ClientSemiBlockManager", remap = false)
public abstract class MixinClientSemiBlockManager_SkipEmpty {

    @Unique
    private static final MethodHandle RIFTFLUX$GET_INSTANCE;

    @Unique
    private static final MethodHandle RIFTFLUX$GET_SEMIBLOCKS;

    @Unique
    private static final boolean RIFTFLUX$READY;

    static {
        MethodHandle getInst = null, getMap = null;
        boolean ok = false;
        try {
            ClassLoader cl = MixinClientSemiBlockManager_SkipEmpty.class.getClassLoader();
            Class<?> mgrCls = Class.forName("pneumaticCraft.common.semiblock.SemiBlockManager", false, cl);
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            Method mInst = mgrCls.getMethod("getInstance", World.class);
            getInst = lookup.unreflect(mInst).asType(MethodType.methodType(Object.class, World.class));
            Method mMap = mgrCls.getMethod("getSemiBlocks");
            getMap = lookup.unreflect(mMap).asType(MethodType.methodType(Map.class, Object.class));
            ok = true;
        } catch (Throwable ignored) {
            ok = false;
        }
        RIFTFLUX$GET_INSTANCE = getInst;
        RIFTFLUX$GET_SEMIBLOCKS = getMap;
        RIFTFLUX$READY = ok;
    }

    @Inject(
            method = "renderWorldLastEvent(Lnet/minecraftforge/client/event/RenderWorldLastEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
    )
    private void riftflux$skipEmptySemiBlocks(RenderWorldLastEvent event, CallbackInfo ci) {
        if (!RIFTFLUX$READY) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc == null ? null : mc.thePlayer;
        if (player == null || player.worldObj == null) {
            return;
        }
        try {
            Object mgr = RIFTFLUX$GET_INSTANCE.invokeExact(player.worldObj);
            if (mgr == null) {
                ci.cancel();
                return;
            }
            Map<?, ?> semiBlocks = (Map<?, ?>) RIFTFLUX$GET_SEMIBLOCKS.invokeExact(mgr);
            if (semiBlocks == null || semiBlocks.isEmpty()) {
                ci.cancel();
            }
        } catch (Throwable ignored) {
        }
    }
}
