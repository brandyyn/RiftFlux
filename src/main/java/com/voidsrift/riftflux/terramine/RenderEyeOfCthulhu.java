package com.voidsrift.riftflux.terramine;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraftforge.event.world.WorldEvent;

import java.util.List;

public class RenderEyeOfCthulhu extends RenderLiving {
    private static final ResourceLocation EYE_TEXTURE = new ResourceLocation("riftflux:textures/entities/eye_of_cthulhu.png");
    private static final String WDMLA_ENTITY_DRAWABLE = "com.gtnewhorizons.wdmla.impl.ui.drawable.EntityDrawable";
    private static final String WDMLA_GUI_DRAW = "com.gtnewhorizons.wdmla.overlay.GuiDraw";
    private static final String WAILA_GUI_DRAW = "mcp.mobius.waila.overlay.GuiDraw";
    // Rendering and the client tick both run on the client thread. Explicit world cleanup
    // gives us the same lifetime boundary as the old weak map without a monitor per lookup.
    private static final Reference2ObjectOpenHashMap<EntityLivingBase, YawSmoothingState> SMOOTH_YAWS =
            new Reference2ObjectOpenHashMap<EntityLivingBase, YawSmoothingState>();

    public RenderEyeOfCthulhu(ModelBase model, float shadowSize) {
        super(model, shadowSize);
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        if (entity instanceof IBossDisplayData) {
            BossStatus.setBossStatus((IBossDisplayData) entity, false);
        }
        if (!(entity instanceof EntityLivingBase)) {
            super.doRender(entity, x, y, z, yaw, partialTicks);
            return;
        }

        EntityLivingBase living = (EntityLivingBase) entity;
        boolean wdmlaContext = isWdmlaRenderContext();
        float targetYaw = resolveFacingYaw(living, yaw);
        float resolvedYaw = getSmoothedYaw(living, targetYaw, partialTicks);
        float appliedYaw = wdmlaContext ? resolvedYaw + 180.0F : resolvedYaw;
        float prevRenderYawOffset = living.prevRenderYawOffset;
        float renderYawOffset = living.renderYawOffset;
        float prevRotationYaw = living.prevRotationYaw;
        float rotationYaw = living.rotationYaw;
        float prevRotationYawHead = living.prevRotationYawHead;
        float rotationYawHead = living.rotationYawHead;

        try {
            living.prevRenderYawOffset = appliedYaw;
            living.renderYawOffset = appliedYaw;
            living.prevRotationYaw = appliedYaw;
            living.rotationYaw = appliedYaw;
            living.prevRotationYawHead = appliedYaw;
            living.rotationYawHead = appliedYaw;
            super.doRender(entity, x, y, z, appliedYaw, partialTicks);
        } finally {
            living.prevRenderYawOffset = prevRenderYawOffset;
            living.renderYawOffset = renderYawOffset;
            living.prevRotationYaw = prevRotationYaw;
            living.rotationYaw = rotationYaw;
            living.prevRotationYawHead = prevRotationYawHead;
            living.rotationYawHead = rotationYawHead;
            if (living.isDead) {
                SMOOTH_YAWS.remove(living);
            }
        }
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return EYE_TEXTURE;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || SMOOTH_YAWS.isEmpty()) {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null) {
            return;
        }

        // Only the eyes being smoothed; this used to scan every loaded entity on the client each tick.
        it.unimi.dsi.fastutil.objects.ObjectIterator<it.unimi.dsi.fastutil.objects.Reference2ObjectMap.Entry<EntityLivingBase, YawSmoothingState>>
                iterator = SMOOTH_YAWS.reference2ObjectEntrySet().fastIterator();
        while (iterator.hasNext()) {
            EntityLivingBase living = iterator.next().getKey();
            if (living.isDead || living.worldObj != mc.theWorld) {
                iterator.remove();
                continue;
            }
            updateYawForTick(living);
        }
    }

    @SubscribeEvent
    public void onWorldUnload(WorldEvent.Unload event) {
        if (event != null && event.world != null && event.world.isRemote) {
            SMOOTH_YAWS.clear();
        }
    }

    @SubscribeEvent
    public void onClientDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        SMOOTH_YAWS.clear();
    }

    private static float resolveFacingYaw(EntityLivingBase living, float fallbackYaw) {
        if (living == null) {
            return fallbackYaw;
        }
        Entity viewer = null;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc != null) {
            viewer = mc.thePlayer;
        }
        if (viewer == null) {
            return living.rotationYaw;
        }

        double dx = viewer.posX - living.posX;
        double dz = viewer.posZ - living.posZ;
        double lookLenSq = dx * dx + dz * dz;
        if (lookLenSq > 1.0E-6D) {
            return (float) (180.0D - Math.atan2(dx, dz) * 180.0D / Math.PI);
        }

        double motionX = living.motionX;
        double motionZ = living.motionZ;
        if (motionX * motionX + motionZ * motionZ > 1.0E-6D) {
            return (float) (180.0D - Math.atan2(motionX, motionZ) * 180.0D / Math.PI);
        }
        return living.rotationYaw;
    }

    private static void updateYawForTick(EntityLivingBase living) {
        YawSmoothingState state = SMOOTH_YAWS.get(living);
        if (state == null || living.isDead) {
            return;
        }

        long tick = living.ticksExisted;
        if (state.lastTick == tick) {
            return;
        }

        state.previousYaw = state.currentYaw;
        float target = resolveFacingYaw(living, living.rotationYaw);
        float delta = MathHelper.wrapAngleTo180_float(target - state.currentYaw);
        float step = delta * 0.32F;
        if (step > 14.0F) {
            step = 14.0F;
        } else if (step < -14.0F) {
            step = -14.0F;
        }
        state.currentYaw += step;
        state.lastTick = tick;
    }

    private static float getSmoothedYaw(EntityLivingBase living, float target, float partialTicks) {
        if (living == null) {
            return target;
        }

        YawSmoothingState state = SMOOTH_YAWS.get(living);
        long tick = living.ticksExisted;

        if (state == null) {
            state = new YawSmoothingState(tick, target, target);
            SMOOTH_YAWS.put(living, state);
        }

        float clampedPartial = partialTicks;
        if (clampedPartial < 0.0F) {
            clampedPartial = 0.0F;
        } else if (clampedPartial > 1.0F) {
            clampedPartial = 1.0F;
        }
        float frameDelta = MathHelper.wrapAngleTo180_float(state.currentYaw - state.previousYaw);
        return state.previousYaw + frameDelta * clampedPartial;
    }

    private static boolean isWdmlaRenderContext() {
        // HUD/GUI previews only draw outside the world pass; skip the per-draw stack capture inside it.
        if (com.voidsrift.riftflux.client.WorldRenderPass.isActive()) return false;
        StackTraceElement[] stack = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stack) {
            String className = element.getClassName();
            if (className == null) {
                continue;
            }
            if (WDMLA_ENTITY_DRAWABLE.equals(className)
                    || WDMLA_GUI_DRAW.equals(className)
                    || WAILA_GUI_DRAW.equals(className)
                    || className.startsWith("com.gtnewhorizons.wdmla.")
                    || className.startsWith("mcp.mobius.waila.")) {
                return true;
            }
        }
        return false;
    }

    private static final class YawSmoothingState {
        private long lastTick;
        private float previousYaw;
        private float currentYaw;

        private YawSmoothingState(long lastTick, float previousYaw, float currentYaw) {
            this.lastTick = lastTick;
            this.previousYaw = previousYaw;
            this.currentYaw = currentYaw;
        }
    }
}
