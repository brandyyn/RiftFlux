package com.voidsrift.riftflux.mist;

import com.voidsrift.riftflux.client.sky.CelestialFogEventClientState;
import com.voidsrift.riftflux.client.sky.FogStateCompat;
import com.voidsrift.riftflux.mixin.accessor.MinecraftAccessor;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.event.world.WorldEvent;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL20;

/** Native 1.7.10 adaptation of Misty World's advanced fog renderer, without fog damage. */
public final class MistRenderer implements IResourceManagerReloadListener {
    private static final int PLANE_COUNT = 64;
    private static final float LAYER_RANGE = 4.0F / PLANE_COUNT;
    private static final float COLOR_RANGE = 0.65F / PLANE_COUNT;
    private static final float PLANE_ALPHA = Math.min(1.0F, 5.0F / PLANE_COUNT);
    private static final MistAppearance appearance = new MistAppearance();
    private final MistShader shader = new MistShader();
    private final MistLightTexture lightTexture = new MistLightTexture();

    private static boolean active(WorldClient world, EntityLivingBase view) {
        return world != null && view != null && CelestialFogEventClientState.isMistActive(world)
                && !com.voidsrift.riftflux.client.photomode.IsometricPhotoModeController.instance().isActive()
                && !view.isPotionActive(Potion.blindness) && !view.isInWater()
                && !view.isInsideOfMaterial(Material.lava);
    }

    public static float density(WorldClient world, EntityLivingBase view, float partialTicks) {
        if (!active(world, view)) return 0;
        appearance.update(world, view, renderPartialTicks(partialTicks));
        return appearance.density;
    }

    public static boolean applyFog(WorldClient world, EntityLivingBase view, float partialTicks) {
        partialTicks = renderPartialTicks(partialTicks);
        if (density(world, view, partialTicks) == 0) return false;
        FogStateCompat.fogi(GL11.GL_FOG_MODE, appearance.exponentialSquared ? GL11.GL_EXP2 : GL11.GL_EXP);
        FogStateCompat.fogf(GL11.GL_FOG_DENSITY, appearance.density);
        return true;
    }

    public static float[] color(WorldClient world, EntityLivingBase view, float partialTicks, float red, float green, float blue) {
        partialTicks = renderPartialTicks(partialTicks);
        if (density(world, view, partialTicks) == 0) return null;
        return new float[] {(float)appearance.fog.xCoord, (float)appearance.fog.yCoord, (float)appearance.fog.zCoord};
    }

    @SubscribeEvent
    public void render(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        WorldClient world = mc.theWorld;
        EntityLivingBase view = mc.renderViewEntity;
        if (!active(world, view)) return;
        float partialTicks = renderPartialTicks(event.partialTicks);
        appearance.update(world, view, partialTicks);
        // Misty World's advanced renderer only draws its layered planes from above the
        // mist ceiling. Below it, the exponential distance fog provides the transition;
        // drawing the planes there turns the ceiling into an opaque horizontal wall.
        if (appearance.depth >= 0.0F) return;
        double px = view.lastTickPosX + (view.posX-view.lastTickPosX)*partialTicks;
        double py = view.lastTickPosY + (view.posY-view.lastTickPosY)*partialTicks;
        double pz = view.lastTickPosZ + (view.posZ-view.lastTickPosZ)*partialTicks;
        int cx = MathHelper.floor_double(px/16), cz = MathHelper.floor_double(pz/16);
        int offset = mc.gameSettings.renderDistanceChunks+2;
        int sample = appearance.depth<4 ? MathHelper.floor_float(appearance.height-0.0025F)
                : MathHelper.ceiling_float_int(appearance.height-9+0.0025F);
        int radius = offset*16+8;
        double x = px-cx*16-8, z = pz-cz*16-8;
        int previousProgram = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        int previousTextureUnit = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        OpenGlHelper.setActiveTexture(OpenGlHelper.defaultTexUnit);
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT
                | GL11.GL_CURRENT_BIT | GL11.GL_TEXTURE_BIT);
        try {
            lightTexture.bind(world,cx,cz,offset,sample,appearance.depth<4 ? -1 : 1);
            shader.bind();
            shader.integer("fog_mode",appearance.exponentialSquared ? 1 : 0);
            shader.value("fog_density",appearance.density);
            shader.color("fog_color",appearance.fog);
            shader.color("main_color",appearance.layer);
            shader.pair("tex_size",lightTexture.size,lightTexture.size);
            shader.pair("center",(float)(x+radius)/(radius*2),(float)(z+radius)/(radius*2));
            shader.value("fog_smooth",1);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glAlphaFunc(GL11.GL_GREATER,0);
            // Original layers write depth. Leaving sky depth behind breaks depth-based post-processing.
            GL11.glDepthMask(true);
            GL14.glBlendFuncSeparate(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA,GL11.GL_ONE,GL11.GL_ZERO);
            for (int n=0;n<=PLANE_COUNT;n++) {
                float layerOffset=-0.0035F+n*LAYER_RANGE;
                shader.value("offset",0.65F-n*COLOR_RANGE);
                double y=appearance.height-4-py+layerOffset;
                if (y-view.getEyeHeight() < -0.1) {
                    shader.value("alpha",PLANE_ALPHA);
                    shader.value("deep",appearance.height-4+layerOffset-MathHelper.floor_float(appearance.height-0.0025F));
                    plane(radius,x,y,z);
                }
                y=appearance.height-4-py-layerOffset;
                if (y-view.getEyeHeight() > 0.1) {
                    shader.value("alpha",Math.min(1,PLANE_ALPHA+Math.max(0,(float)y/100)));
                    shader.value("deep",MathHelper.ceiling_float_int(appearance.height-8+0.0025F)-appearance.height+4+layerOffset);
                    plane(radius,x,y,z);
                }
            }
        } finally {
            GL20.glUseProgram(previousProgram);
            GL11.glPopAttrib();
            OpenGlHelper.setActiveTexture(previousTextureUnit);
        }
    }

    private static void plane(int radius,double x,double y,double z) {
        Tessellator t=Tessellator.instance;
        t.startDrawingQuads();
        t.addVertexWithUV(-radius-x,y,-radius-z,0,0);
        t.addVertexWithUV(-radius-x,y,radius-z,0,1);
        t.addVertexWithUV(radius-x,y,radius-z,1,1);
        t.addVertexWithUV(radius-x,y,-radius-z,1,0);
        t.draw();
    }

    private static float renderPartialTicks(float supplied) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null) return supplied;
        // Angelica's fog service supplies zero; every Mist hook must sample the same camera frame.
        net.minecraft.util.Timer timer = ((MinecraftAccessor) mc).riftflux$getTimer();
        return timer == null ? supplied : timer.renderPartialTicks;
    }

    @Override
    public void onResourceManagerReload(IResourceManager resources) { shader.release(); lightTexture.release(); }

    @SubscribeEvent
    public void unload(WorldEvent.Unload event) {
        if(event.world.isRemote) lightTexture.release();
    }
}
