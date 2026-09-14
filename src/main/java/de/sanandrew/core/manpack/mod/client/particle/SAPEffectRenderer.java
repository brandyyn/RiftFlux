/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.base.Predicate
 *  com.google.common.collect.ArrayListMultimap
 *  com.google.common.collect.Collections2
 *  com.google.common.collect.Multimap
 *  cpw.mods.fml.common.eventhandler.Event
 *  javax.annotation.Nullable
 *  org.lwjgl.opengl.GL11
 */
package de.sanandrew.core.manpack.mod.client.particle;

import com.voidsrift.riftflux.client.GlTextureStateCompat;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import de.sanandrew.core.manpack.util.client.EntityParticle;
import de.sanandrew.core.manpack.util.client.event.SAPFxLayerRenderEvent;
import de.sanandrew.core.manpack.util.helpers.SAPUtils;
import de.sanandrew.core.manpack.util.javatuples.Pair;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Collection;
import java.util.Iterator;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

@SideOnly(value=Side.CLIENT)
public class SAPEffectRenderer {
    private static final ResourceLocation PARTICLE_TEXTURES = new ResourceLocation("textures/particle/particles.png");
    private int defaultFxLayer = 0;
    private final Int2ObjectOpenHashMap<Pair<ResourceLocation, Boolean>> fxLayers = new Int2ObjectOpenHashMap<Pair<ResourceLocation, Boolean>>();
    private Multimap<Integer, EntityParticle> particles = ArrayListMultimap.create();
    private TextureManager textureManager;
    private static boolean isInitialized = false;
    public static final SAPEffectRenderer INSTANCE = new SAPEffectRenderer();

    public int getDefaultFxLayer() {
        return this.defaultFxLayer;
    }

    public void addEffect(EntityParticle particle) {
        this.particles.put(particle.getFXLayer(), particle);
    }

    public int registerFxLayer(ResourceLocation resource, boolean hasAlpha) {
        Pair<ResourceLocation, Boolean> newEntry = Pair.with(resource, hasAlpha);
        int newIndex = this.fxLayers.size();
        this.fxLayers.put(newIndex, newEntry);
        return newIndex;
    }

    public void updateEffects() {
        Iterator particleIt = this.particles.values().iterator();
        while (particleIt.hasNext()) {
            EntityParticle particle = (EntityParticle)particleIt.next();
            try {
                if (particle != null) {
                    particle.onUpdate();
                }
            }
            catch (Throwable throwable) {
                throw new RuntimeException("Error in ticking particle!");
            }
            if (particle != null && !particle.isDead) continue;
            particleIt.remove();
        }
    }

    public void renderParticles(Entity viewingEntity, float partTicks, boolean alpha) {
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        try {
        float rotX = ActiveRenderInfo.rotationX;
        float rotZ = ActiveRenderInfo.rotationZ;
        float rotYZ = ActiveRenderInfo.rotationYZ;
        float rotXY = ActiveRenderInfo.rotationXY;
        float rotXZ = ActiveRenderInfo.rotationXZ;
        EntityFX.interpPosX = viewingEntity.lastTickPosX + (viewingEntity.posX - viewingEntity.lastTickPosX) * (double)partTicks;
        EntityFX.interpPosY = viewingEntity.lastTickPosY + (viewingEntity.posY - viewingEntity.lastTickPosY) * (double)partTicks;
        EntityFX.interpPosZ = viewingEntity.lastTickPosZ + (viewingEntity.posZ - viewingEntity.lastTickPosZ) * (double)partTicks;
        for (Int2ObjectMap.Entry<Pair<ResourceLocation, Boolean>> layer : this.fxLayers.int2ObjectEntrySet()) {
            Pair<ResourceLocation, Boolean> layerData = layer.getValue();
            if (layerData.getValue1() != alpha) continue;
            int layerId = layer.getIntKey();
            Collection<EntityParticle> particles = this.particles.get(layerId);
            if (particles.isEmpty()) continue;
            Tessellator tessellator = Tessellator.instance;
            tessellator.startDrawingQuads();
            for (EntityParticle particle : particles) {
                if (particle == null) continue;
                tessellator.setBrightness(particle.getBrightnessForRender(partTicks));
                try {
                    particle.renderParticle(tessellator, partTicks, rotX, rotXZ, rotZ, rotYZ, rotXY);
                }
                catch (Throwable throwable) {
                    throw new RuntimeException("Couldn't render particle!", throwable);
                }
            }
            this.textureManager.bindTexture(layerData.getValue0());
            GL11.glColor4f((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            if (layerData.getValue1()) {
                GL11.glEnable((int)3042);
                OpenGlHelper.glBlendFunc(770, 771, 1, 0);
            }
            SAPUtils.EVENT_BUS.post((Event)new SAPFxLayerRenderEvent.Pre(layerId, tessellator));
            tessellator.draw();
            SAPUtils.EVENT_BUS.post((Event)new SAPFxLayerRenderEvent.Post(layerId));
            if (!layerData.getValue1()) continue;
            GL11.glDisable((int)3042);
        }
        } finally {
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousTexture);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
            GL11.glMatrixMode(previousMatrixMode);
        }
    }

    public static void initialize(TextureManager texManager) {
        if (isInitialized) {
            return;
        }
        isInitialized = true;
        SAPEffectRenderer.INSTANCE.textureManager = texManager;
        SAPEffectRenderer.INSTANCE.defaultFxLayer = INSTANCE.registerFxLayer(PARTICLE_TEXTURES, false);
    }
}
