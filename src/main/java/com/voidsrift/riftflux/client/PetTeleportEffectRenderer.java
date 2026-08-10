package com.voidsrift.riftflux.client;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.opengl.GL11;

public final class PetTeleportEffectRenderer {
    private static final int RING_SEGMENTS = 40;
    private static final double[] RING_COS = new double[RING_SEGMENTS];
    private static final double[] RING_SIN = new double[RING_SEGMENTS];
    private static final PetTeleportEffectRenderer INSTANCE = new PetTeleportEffectRenderer();
    private static final Int2ObjectOpenHashMap<Effect> EFFECTS = new Int2ObjectOpenHashMap<Effect>();
    private static boolean bootstrapped;

    static {
        for (int segment = 0; segment < RING_SEGMENTS; ++segment) {
            double angle = Math.PI * 2.0D * segment / RING_SEGMENTS;
            RING_COS[segment] = Math.cos(angle);
            RING_SIN[segment] = Math.sin(angle);
        }
    }

    private PetTeleportEffectRenderer() {
    }

    public static void bootstrap() {
        if (bootstrapped) {
            return;
        }
        bootstrapped = true;
        MinecraftForge.EVENT_BUS.register(INSTANCE);
        FMLCommonHandler.instance().bus().register(INSTANCE);
    }

    public static void start(int entityId, int dimension, double x, double y, double z, float width, float height) {
        EFFECTS.put(entityId, new Effect(entityId, dimension, x, y, z, width, height));
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || Minecraft.getMinecraft().isGamePaused()) {
            return;
        }
        ObjectIterator<Effect> iterator = EFFECTS.values().iterator();
        while (iterator.hasNext()) {
            Effect effect = iterator.next();
            if (--effect.remainingTicks <= 0) {
                iterator.remove();
            }
        }
    }

    @SubscribeEvent
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.theWorld.provider == null || EFFECTS.isEmpty()) {
            return;
        }
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushMatrix();
        try {
            GL11.glTranslated(-RenderManager.renderPosX, -RenderManager.renderPosY, -RenderManager.renderPosZ);
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glDepthMask(false);
            GL11.glLineWidth(2.0F);
            for (Effect effect : EFFECTS.values()) {
                if (effect.dimension != mc.theWorld.provider.dimensionId) {
                    continue;
                }
                Entity entity = mc.theWorld.getEntityByID(effect.entityId);
                double x = entity == null ? effect.x : interpolate(entity.lastTickPosX, entity.posX, event.partialTicks);
                double y = entity == null ? effect.y : interpolate(entity.lastTickPosY, entity.posY, event.partialTicks);
                double z = entity == null ? effect.z : interpolate(entity.lastTickPosZ, entity.posZ, event.partialTicks);
                double width = entity == null ? effect.width : Math.max(0.4D, entity.width);
                double height = entity == null ? effect.height : Math.max(0.6D, entity.height);
                double baseRadius = Math.max(0.3D, width * 0.6D);
                int age = 36 - effect.remainingTicks;
                float alpha = Math.min(1.0F, effect.remainingTicks / 10.0F);
                for (int ring = 0; ring < 5; ++ring) {
                    double progress = (age / 20.0D + ring / 5.0D) % 1.0D;
                    drawRing(
                            x,
                            y + 0.05D + progress * height,
                            z,
                            baseRadius * (1.0D + progress * 0.15D),
                            alpha * (1.0F - (float) progress * 0.45F)
                    );
                }
            }
        } finally {
            GL11.glPopMatrix();
            GL11.glPopAttrib();
        }
    }

    private static void drawRing(double x, double y, double z, double radius, float alpha) {
        GL11.glColor4f(0.15F, 0.65F, 1.0F, alpha);
        GL11.glBegin(GL11.GL_LINE_LOOP);
        for (int segment = 0; segment < RING_SEGMENTS; ++segment) {
            GL11.glVertex3d(x + RING_COS[segment] * radius, y, z + RING_SIN[segment] * radius);
        }
        GL11.glEnd();
    }

    private static double interpolate(double previous, double current, float partialTicks) {
        return previous + (current - previous) * partialTicks;
    }

    private static final class Effect {
        private final int entityId;
        private final int dimension;
        private final double x;
        private final double y;
        private final double z;
        private final float width;
        private final float height;
        private int remainingTicks = 36;

        private Effect(int entityId, int dimension, double x, double y, double z, float width, float height) {
            this.entityId = entityId;
            this.dimension = dimension;
            this.x = x;
            this.y = y;
            this.z = z;
            this.width = Math.max(0.4F, width);
            this.height = Math.max(0.6F, height);
        }
    }
}
