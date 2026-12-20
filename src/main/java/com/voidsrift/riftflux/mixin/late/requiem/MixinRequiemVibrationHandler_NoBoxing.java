package com.voidsrift.riftflux.mixin.late.requiem;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces Requiem's WeakHashMap<Integer, Vec3> position tracker in VibrationHandler.onLivingUpdate
 * with a primitive Int2ObjectOpenHashMap reusing mutable double[4] position slots, eliminating
 * per-entity per-tick Integer boxing and Vec3 allocations.
 */
@Pseudo
@Mixin(targets = "com.frequency39.requiem.VibrationHandler", remap = false)
public abstract class MixinRequiemVibrationHandler_NoBoxing {

    @Unique
    private static final MethodHandle RIFTFLUX$SEND_VIBRATION = riftflux$resolveSendVibration();

    @Unique
    private static final Int2ObjectOpenHashMap<double[]> RIFTFLUX$LAST_POS = new Int2ObjectOpenHashMap<double[]>(256);

    @Unique
    private static long riftflux$lastPruneTick;

    @Unique
    private static MethodHandle riftflux$resolveSendVibration() {
        try {
            Class<?> req = Class.forName("com.frequency39.requiem.Requiem");
            return MethodHandles.publicLookup().findStatic(
                    req,
                    "sendVibration",
                    MethodType.methodType(void.class, World.class, double.class, double.class, double.class)
            );
        } catch (Throwable t) {
            return null;
        }
    }

    @Inject(
            method = "onLivingUpdate(Lnet/minecraftforge/event/entity/living/LivingEvent$LivingUpdateEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private void riftflux$noBoxingLivingUpdate(LivingEvent.LivingUpdateEvent event, CallbackInfo ci) {
        if (RIFTFLUX$SEND_VIBRATION == null) {
            return;
        }
        EntityLivingBase entity = event.entityLiving;
        if (entity == null || entity.worldObj == null || entity.worldObj.isRemote) {
            ci.cancel();
            return;
        }
        int id = entity.getEntityId();
        double x = entity.posX;
        double y = entity.posY;
        double z = entity.posZ;
        long now = entity.worldObj.getTotalWorldTime();

        double[] slot = RIFTFLUX$LAST_POS.get(id);
        if (slot == null) {
            if (RIFTFLUX$LAST_POS.size() > 1024 && now - riftflux$lastPruneTick >= 200L) {
                riftflux$lastPruneTick = now;
                double cutoff = (double) (now - 200L);
                ObjectIterator<double[]> it = RIFTFLUX$LAST_POS.values().iterator();
                while (it.hasNext()) {
                    if (it.next()[3] < cutoff) {
                        it.remove();
                    }
                }
            }
            RIFTFLUX$LAST_POS.put(id, new double[]{x, y, z, (double) now});
            ci.cancel();
            return;
        }

        double prevX = slot[0];
        double prevY = slot[1];
        double prevZ = slot[2];
        slot[0] = x;
        slot[1] = y;
        slot[2] = z;
        slot[3] = (double) now;

        double dx = x - prevX;
        double dz = z - prevZ;
        double horizSq = dx * dx + dz * dz;
        if (horizSq > 0.001D && entity.onGround) {
            if (!(entity instanceof EntityPlayer) || !entity.isSneaking()) {
                riftflux$invokeSendVibration(entity.worldObj, x, y, z);
            }
        }
        if (entity.isInWater()) {
            double dy = y - prevY;
            if (horizSq + dy * dy > 0.002D) {
                riftflux$invokeSendVibration(entity.worldObj, x, y, z);
            }
        }
        ci.cancel();
    }

    @Unique
    private static void riftflux$invokeSendVibration(World world, double x, double y, double z) {
        try {
            RIFTFLUX$SEND_VIBRATION.invokeExact(world, x, y, z);
        } catch (Throwable ignored) {
        }
    }
}
