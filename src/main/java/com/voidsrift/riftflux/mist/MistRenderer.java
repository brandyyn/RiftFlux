package com.voidsrift.riftflux.mist;

import com.voidsrift.riftflux.client.sky.CelestialFogEventClientState;
import com.voidsrift.riftflux.client.sky.FogStateCompat;
import com.voidsrift.riftflux.mixin.accessor.MinecraftAccessor;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.nio.FloatBuffer;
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
import org.lwjgl.BufferUtils;

/** Native 1.7.10 adaptation of Misty World's advanced fog renderer, without fog damage. */
public final class MistRenderer implements IResourceManagerReloadListener {
    private static final int PLANE_COUNT = 64;
    private static final float LAYER_RANGE = 4.0F / PLANE_COUNT;
    private static final float COLOR_RANGE = 0.65F / PLANE_COUNT;
    private static final float PLANE_ALPHA = Math.min(1.0F, 5.0F / PLANE_COUNT);
    private static final FloatBuffer FOG_COLOR_BUFFER = BufferUtils.createFloatBuffer(4);
    private static final MistAppearance appearance = new MistAppearance();
    private final MistShader shader = new MistShader();
    private final MistLightTexture lightTexture = new MistLightTexture();

    private static boolean active(WorldClient world, EntityLivingBase view) {
        return world != null && view != null && CelestialFogEventClientState.isMistActive(world)
                && !com.voidsrift.riftflux.client.photomode.IsometricPhotoModeController.instance().isActive()
                && !view.isPotionActive(Potion.blindness)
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
        setFixedFogColor();
        FogStateCompat.fogi(GL11.GL_FOG_MODE, appearance.exponentialSquared ? GL11.GL_EXP2 : GL11.GL_EXP);
        FogStateCompat.fogf(GL11.GL_FOG_DENSITY, appearance.density);
        // Optimized renderers can leave fixed-function fog disabled between sky and terrain
        // passes. Misty World relies on this pass to hide geometry outside its horizontal layers.
        FogStateCompat.enableFog();
        return true;
    }

    private static void setFixedFogColor() {
        FOG_COLOR_BUFFER.clear();
        FOG_COLOR_BUFFER.put((float) appearance.fog.xCoord)
                .put((float) appearance.fog.yCoord)
                .put((float) appearance.fog.zCoord)
                .put(1.0F)
                .flip();
        FogStateCompat.fog(GL11.GL_FOG_COLOR, FOG_COLOR_BUFFER);
    }

    public static float[] color(WorldClient world, EntityLivingBase view, float partialTicks, float red, float green, float blue) {
        partialTicks = renderPartialTicks(partialTicks);
        if (density(world, view, partialTicks) == 0) return null;
        return new float[] {(float)appearance.fog.xCoord, (float)appearance.fog.yCoord, (float)appearance.fog.zCoord};
    }

    /** Draw the same solid, fixed-function fog wall used by Misty World's sky renderer. */
    public static void renderSkyFogWall(float suppliedPartialTicks) {
        renderFogWall(suppliedPartialTicks);
    }

    private static void renderFogWall(float suppliedPartialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc == null || mc.theWorld == null || !(mc.renderViewEntity instanceof EntityLivingBase)) {
            return;
        }
        WorldClient world = mc.theWorld;
        EntityLivingBase view = (EntityLivingBase) mc.renderViewEntity;
        if (!active(world, view)) {
            return;
        }

        float partialTicks = renderPartialTicks(suppliedPartialTicks);
        appearance.update(world, view, partialTicks);
        double eyeY = view.lastTickPosY + (view.posY - view.lastTickPosY) * partialTicks + view.getEyeHeight();
        // Match SkyRendererMist: side wall reaches from world floor toward the active mist ceiling.
        double wallHeight = (eyeY - appearance.height) * 1.1D;
        double wallDepth = eyeY;
        double distance = (mc.gameSettings.renderDistanceChunks + 2) * 8.0D;
        float red = (float) appearance.fog.xCoord;
        float green = (float) appearance.fog.yCoord;
        float blue = (float) appearance.fog.zCoord;

        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        int previousProgram = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        GL20.glUseProgram(0);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_FOG_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT
                | GL11.GL_CURRENT_BIT | GL11.GL_TEXTURE_BIT | GL11.GL_TRANSFORM_BIT);
        GL11.glPushMatrix();
        try {
            // Original SkyRendererMist draws this wall while fixed-function fog is off.
            // Vanilla RenderGlobal has fog enabled at this call site, so turn it off for
            // the wall; otherwise every panel is fogged a second time and becomes dark.
            FogStateCompat.disableFog();
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            // SkyRendererMist disables blending before drawing its wall. Keep its fixed
            // function state instead of compositing a custom overlay over the sky.
            GL11.glDisable(GL11.GL_BLEND);
            // RenderGlobal enters this hook with culling enabled. SkyRendererMist disables
            // culling for the wall so every inward-facing panel is rendered; leaving the
            // vanilla state here drops alternating panels and creates radial seams.
            GL11.glDisable(GL11.GL_CULL_FACE);
            // The wall is part of the sky pass. It must not write a depth shell around the
            // camera, otherwise the later terrain pass is clipped by the shell.
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(false);

            Tessellator tessellator = Tessellator.instance;
            int sides = 16;
            // The source renderer's panels share exact mathematical edges. Core-profile
            // rasterizers can leave a one-pixel crack at those shared edges; overlap the
            // tangential edge by half a block so the wall remains a continuous cover.
            double width = Math.sin(Math.toRadians(180.0D / sides)) * distance + 0.5D;
            double offset = Math.cos(Math.toRadians(180.0D / sides)) * distance;
            for (int side = 0; side < 360; side += 360 / sides) {
                GL11.glRotatef(360.0F / sides, 0.0F, 1.0F, 0.0F);
                tessellator.startDrawingQuads();
                tessellator.setColorRGBA_F(red, green, blue, 0.5F);
                tessellator.addVertex(-offset, -wallHeight / 2.0D, -width);
                tessellator.addVertex(-offset, -wallHeight / 2.0D, width);
                tessellator.addVertex(-offset, -wallDepth, width);
                tessellator.setColorRGBA_F(red, green, blue, 1.0F);
                tessellator.addVertex(-offset, -wallDepth, -width);
                tessellator.draw();
            }
        } finally {
            GL11.glPopMatrix();
            GL11.glMatrixMode(previousMatrixMode);
            GL11.glPopAttrib();
            // SkyRendererMist leaves fixed-function fog disabled after its wall. The
            // following lower-sky draw is un-fogged too, matching that renderer.
            FogStateCompat.disableFog();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL20.glUseProgram(previousProgram);
        }
    }

    @SubscribeEvent
    public void render(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        WorldClient world = mc.theWorld;
        EntityLivingBase view = mc.renderViewEntity;
        if (!active(world, view)) return;
        float partialTicks = renderPartialTicks(event.partialTicks);
        appearance.update(world, view, partialTicks);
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
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_FOG_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT
                | GL11.GL_CURRENT_BIT | GL11.GL_TEXTURE_BIT);
        try {
            // RenderWorldLast is entered after vanilla disables fixed-function fog. Keep
            // that original FogRenderer contract even when another renderer leaves it set.
            FogStateCompat.disableFog();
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
            GL11.glAlphaFunc(GL11.GL_GREATER,0);
            // Match Misty World's renderer: planes depth-test and write depth in their draw order.
            GL11.glDepthMask(true);
            GL14.glBlendFuncSeparate(GL11.GL_SRC_ALPHA,GL11.GL_ONE_MINUS_SRC_ALPHA,GL11.GL_ONE,GL11.GL_ZERO);
            for (int n=0;n<=PLANE_COUNT;n++) {
                float layerOffset=-0.0035F+n*LAYER_RANGE;
                shader.value("offset",0.65F-n*COLOR_RANGE);
                double y=appearance.height-4-py+layerOffset;
                if (y-view.getEyeHeight() < -0.1) {
                    shader.value("alpha",PLANE_ALPHA);
                    shader.value("deep",appearance.height-4+layerOffset-MathHelper.floor_float(appearance.height-0.0025F));
                    plane(radius,x,y,z,false);
                }
                // Misty World draws the mirrored set above the camera as the visible
                // ceiling. Keeping its reversed winding preserves the source's depth and
                // light-texture interpolation when the player is below the mist.
                y=appearance.height-4-py-layerOffset;
                if (y-view.getEyeHeight() > 0.1) {
                    shader.value("alpha",Math.min(1.0F,
                            PLANE_ALPHA + Math.max(0.0F,(float)y / 100.0F)));
                    shader.value("deep",MathHelper.ceiling_float_int(appearance.height-8+0.0025F)
                            -appearance.height+4+layerOffset);
                    plane(radius,x,y,z,true);
                }
            }
        } finally {
            // Match the original renderer's explicit cleanup. Attribute stacks alone do not
            // reliably restore GLSM-tracked color/alpha/fog state for later HUD rendering.
            GL20.glUseProgram(0);
            GL11.glPopAttrib();
            OpenGlHelper.setActiveTexture(previousTextureUnit);
            // Original FogRenderer releases shader, resets color/alpha, disables blend,
            // then explicitly disables fixed-function fog for later hand/HUD rendering.
            GL11.glColor4f(1.0F,1.0F,1.0F,1.0F);
            GL11.glAlphaFunc(GL11.GL_GREATER,0.1F);
            GL11.glDisable(GL11.GL_BLEND);
            FogStateCompat.disableFog();
            GL20.glUseProgram(previousProgram);
        }
    }

    private static void plane(int radius,double x,double y,double z,boolean reverseWinding) {
        Tessellator t=Tessellator.instance;
        t.startDrawingQuads();
        t.addVertexWithUV(-radius-x,y,-radius-z,0,0);
        if (reverseWinding) {
            t.addVertexWithUV(radius-x,y,-radius-z,1,0);
            t.addVertexWithUV(radius-x,y,radius-z,1,1);
            t.addVertexWithUV(-radius-x,y,radius-z,0,1);
        } else {
            t.addVertexWithUV(-radius-x,y,radius-z,0,1);
            t.addVertexWithUV(radius-x,y,radius-z,1,1);
            t.addVertexWithUV(radius-x,y,-radius-z,1,0);
        }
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
