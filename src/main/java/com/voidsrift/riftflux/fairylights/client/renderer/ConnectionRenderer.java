package com.voidsrift.riftflux.fairylights.client.renderer;

import com.voidsrift.riftflux.fairylights.FairyLights;
import com.voidsrift.riftflux.fairylights.block.BlockConnectionFastener;
import com.voidsrift.riftflux.fairylights.block.BlockConnectionFastenerFence;
import com.voidsrift.riftflux.fairylights.client.model.connection.ModelConnection;
import com.voidsrift.riftflux.fairylights.client.model.connection.ModelConnectionFairyLights;
import com.voidsrift.riftflux.fairylights.client.model.connection.ModelConnectionGarland;
import com.voidsrift.riftflux.fairylights.client.model.connection.ModelConnectionTinsel;
import com.voidsrift.riftflux.fairylights.connection.ConnectionLogicGarland;
import com.voidsrift.riftflux.fairylights.connection.ConnectionType;
import com.voidsrift.riftflux.fairylights.tileentity.TileEntityConnectionFastener;
import com.voidsrift.riftflux.fairylights.tileentity.connection.Connection;
import com.voidsrift.riftflux.fairylights.util.Catenary;
import com.voidsrift.riftflux.fairylights.util.MathUtils;
import com.voidsrift.riftflux.fairylights.util.mc.EnumFacing;
import com.voidsrift.riftflux.fairylights.util.mc.EnumFacing.Axis;
import com.voidsrift.riftflux.fairylights.util.mc.Vec3i;
import com.voidsrift.riftflux.fairylights.util.vectormath.Point3f;
import com.voidsrift.riftflux.fairylights.world.FastenerWorldIndex;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.util.ArrayList;
import java.util.Collection;

public class ConnectionRenderer {
    private static final ResourceLocation TEXTURE = new ResourceLocation(FairyLights.MODID, "textures/entity/fairy_lights.png");

    public static final int TEXTURE_WIDTH = 128;

    public static final int TEXTURE_HEIGHT = 128;

    private final ModelConnection[] connectionRenderers;

    private final ArrayList<Connection> visibleConnectionsScratch = new ArrayList<Connection>(8);

    private int bowDisplayList = -1;

    public ConnectionRenderer() {
        ConnectionType[] types = ConnectionType.all();
        connectionRenderers = new ModelConnection[types.length];
        for (int i = 0; i < types.length; i++) {
            connectionRenderers[i] = createRenderer(types[i]);
        }
    }

    private static ModelConnection createRenderer(ConnectionType type) {
        switch (type) {
            case FAIRY_LIGHTS:
                return new ModelConnectionFairyLights();
            case GARLAND:
                return new ModelConnectionGarland();
            case TINSEL:
                return new ModelConnectionTinsel();
            default:
                throw new IllegalArgumentException("Unknown ConnectionType: " + type);
        }
    }

    @SubscribeEvent
    public void render(RenderWorldLastEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        World world = mc.theWorld;
        ObjectOpenHashSet<TileEntityConnectionFastener> fasteners = FastenerWorldIndex.getFasteners(world);
        if (fasteners == null || fasteners.isEmpty()) {
            return;
        }
        ICamera camera = FairyLightsCameraCapture.getCurrentCamera();
        float delta = e.partialTicks;
        boolean stateInitialized = false;

        for (TileEntityConnectionFastener fastener : fasteners) {
            if (fastener.isInvalid()) {
                continue;
            }
            AxisAlignedBB bounds = fastener.getCachedBoundingBox();
            if (camera != null && !camera.isBoundingBoxInFrustum(bounds)) {
                continue;
            }
            if (!stateInitialized) {
                mc.getTextureManager().bindTexture(TEXTURE);
                mc.entityRenderer.enableLightmap(delta);
                RenderHelper.enableStandardItemLighting();
                GL11.glEnable(GL11.GL_FOG);
                stateInitialized = true;
            }
            int x = fastener.xCoord;
            int y = fastener.yCoord;
            int z = fastener.zCoord;
            int combinedLight = world.getLightBrightnessForSkyBlocks(x, y, z, 0);
            int skylight = combinedLight & 0xFFFF;
            int moonlight = (combinedLight >>> 16) & 0xFFFF;
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, skylight, moonlight);
            GL11.glColor3f(1, 1, 1);
            GL11.glPushMatrix();
            GL11.glTranslated(
                    x - TileEntityRendererDispatcher.staticPlayerX,
                    y - TileEntityRendererDispatcher.staticPlayerY,
                    z - TileEntityRendererDispatcher.staticPlayerZ);
            renderConnections(fastener, world, skylight, moonlight, delta);
            GL11.glPopMatrix();
            if (RenderManager.debugBoundingBox) {
                drawBoundingBox(bounds);
            }
        }
        if (stateInitialized) {
            GL11.glDisable(GL11.GL_FOG);
            RenderHelper.disableStandardItemLighting();
            mc.entityRenderer.disableLightmap(delta);
        }
    }

    private void drawBoundingBox(AxisAlignedBB bounds) {
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glPushMatrix();
        GL11.glTranslated(
                -TileEntityRendererDispatcher.staticPlayerX,
                -TileEntityRendererDispatcher.staticPlayerY,
                -TileEntityRendererDispatcher.staticPlayerZ);
        RenderGlobal.drawOutlinedBoundingBox(bounds, 0xFFFFFF);
        GL11.glPopMatrix();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_CULL_FACE);
        RenderHelper.enableStandardItemLighting();
    }

    @SuppressWarnings("unchecked")
    public void renderConnections(TileEntityConnectionFastener fastener, World world, int skylight, int moonlight, float delta) {
        if (world == null) {
            return;
        }
        Block block = world.getBlock(fastener.xCoord, fastener.yCoord, fastener.zCoord);
        if (!(block instanceof BlockConnectionFastener)) {
            return;
        }
        ArrayList<Connection> connections = visibleConnectionsScratch;
        connections.clear();
        collectVisibleConnections(fastener.getConnections(), connections);
        if (connections.isEmpty()) {
            return;
        }
        GL11.glPushMatrix();
        Point3f connectionPoint = fastener.getConnectionPoint();
        GL11.glTranslatef(
                connectionPoint.x - fastener.xCoord,
                connectionPoint.y - fastener.yCoord,
                connectionPoint.z - fastener.zCoord);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        boolean shouldRenderBow = true;
        for (int i = 0; i < connections.size(); i++) {
            Connection connection = connections.get(i);
            if (connection.isOrigin()) {
                ModelConnection renderer = connectionRenderers[connection.getType().ordinal()];
                renderer.render(fastener, connection.getLogic(), world, skylight, moonlight, delta);
            }
            if (shouldRenderBow && connection.getLogic() instanceof ConnectionLogicGarland) {
                renderBow(fastener);
                shouldRenderBow = false;
            }
        }
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glColor3f(1, 1, 1);
        GL11.glPopMatrix();
        connections.clear();
    }

    private void renderBow(TileEntityConnectionFastener fastener) {
        if (fastener.getBlockType() instanceof BlockConnectionFastenerFence) {
            return;
        }
        EnumFacing facing = BlockConnectionFastener.DATA_TO_FACING[fastener.getBlockMetadata() & 15];
        if (facing.getAxis() == Axis.Y) {
            return;
        }
        if (bowDisplayList == -1) {
            bowDisplayList = GLAllocation.generateDisplayLists(1);
            GL11.glNewList(bowDisplayList, GL11.GL_COMPILE);
            render3DTexture(18, 12, 0, 72);
            GL11.glEndList();
        }
        Vec3i dir = facing.getDirectionVec();
        float dirX = dir.getX();
        float dirZ = dir.getZ();
        float yaw = (float) -Math.atan2(dirZ, dirX) - MathUtils.HALF_PI;
        GL11.glPushMatrix();
        GL11.glTranslatef(dirX * 1.5F / 16F, 0, dirZ * 1.5F / 16F);
        GL11.glRotatef(yaw * MathUtils.RAD_TO_DEG, 0, 1, 0);
        GL11.glTranslatef(-9F / 16F, -6F / 16F, -0.5F / 16F);
        GL11.glScalef(1, 1, 2.5F);
        GL11.glCallList(bowDisplayList);
        GL11.glPopMatrix();
    }

    private static void collectVisibleConnections(Collection<Connection> connections, ArrayList<Connection> out) {
        for (Connection connection : connections) {
            Catenary catenary = connection.getCatenary();
            if (catenary == null || catenary.getSegments() == null) {
                continue;
            }
            if (connection.getTo() == null) {
                continue;
            }
            out.add(connection);
        }
    }

    public static void render3DTexture(int width, int height, int u, int v) {
        float u1 = u / (float) TEXTURE_WIDTH;
        float u2 = (u + width) / (float) TEXTURE_WIDTH;
        float v1 = v / (float) TEXTURE_HEIGHT;
        float v2 = (v + height) / (float) TEXTURE_HEIGHT;
        GL11.glPushMatrix();
        GL11.glScalef(width / 16F, height / 16F, 1);
        Tessellator tessellator = Tessellator.instance;
        float depth = 0.0625F;
        float widthStretch = 0.5F * (u1 - u2) / width;
        float heightStretch = 0.5F * (v2 - v1) / height;

        // Batched into a single draw call instead of 6 separate Tessellator draws.
        tessellator.startDrawingQuads();
        tessellator.setNormal(0, 0, 1);
        tessellator.addVertexWithUV(0, 0, 0, u1, v2);
        tessellator.addVertexWithUV(1, 0, 0, u2, v2);
        tessellator.addVertexWithUV(1, 1, 0, u2, v1);
        tessellator.addVertexWithUV(0, 1, 0, u1, v1);

        tessellator.setNormal(0, 0, -1);
        tessellator.addVertexWithUV(0, 1, -depth, u1, v1);
        tessellator.addVertexWithUV(1, 1, -depth, u2, v1);
        tessellator.addVertexWithUV(1, 0, -depth, u2, v2);
        tessellator.addVertexWithUV(0, 0, -depth, u1, v2);

        tessellator.setNormal(-1, 0, 0);
        for (int p = 0; p < width; p++) {
            float x = (float) p / width;
            float ui = u1 + (u2 - u1) * x - widthStretch;
            tessellator.addVertexWithUV(x, 0, -depth, ui, v2);
            tessellator.addVertexWithUV(x, 0, 0, ui, v2);
            tessellator.addVertexWithUV(x, 1, 0, ui, v1);
            tessellator.addVertexWithUV(x, 1, -depth, ui, v1);
        }

        tessellator.setNormal(1, 0, 0);
        for (int p = 0; p < width; p++) {
            float xi = (float) p / width;
            float ui = u1 + (u2 - u1) * xi - widthStretch;
            float x = xi + 1F / width;
            tessellator.addVertexWithUV(x, 1, -depth, ui, v1);
            tessellator.addVertexWithUV(x, 1, 0, ui, v1);
            tessellator.addVertexWithUV(x, 0, 0, ui, v2);
            tessellator.addVertexWithUV(x, 0, -depth, ui, v2);
        }

        tessellator.setNormal(0, 1, 0);
        for (int p = 0; p < height; p++) {
            float yi = (float) p / height;
            float vi = v2 + (v1 - v2) * yi - heightStretch;
            float y = yi + 1.0F / height;
            tessellator.addVertexWithUV(0, y, 0, u1, vi);
            tessellator.addVertexWithUV(1, y, 0, u2, vi);
            tessellator.addVertexWithUV(1, y, -depth, u2, vi);
            tessellator.addVertexWithUV(0, y, -depth, u1, vi);
        }

        tessellator.setNormal(0, -1, 0);
        for (int p = 0; p < height; p++) {
            float y = (float) p / height;
            float vi = v2 + (v1 - v2) * y - heightStretch;
            tessellator.addVertexWithUV(1, y, 0, u2, vi);
            tessellator.addVertexWithUV(0, y, 0, u1, vi);
            tessellator.addVertexWithUV(0, y, -depth, u1, vi);
            tessellator.addVertexWithUV(1, y, -depth, u2, vi);
        }
        tessellator.draw();
        GL11.glPopMatrix();
    }
}
