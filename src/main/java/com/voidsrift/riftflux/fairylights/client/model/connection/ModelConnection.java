package com.voidsrift.riftflux.fairylights.client.model.connection;

import com.voidsrift.riftflux.fairylights.client.renderer.ConnectionRenderer;
import com.voidsrift.riftflux.fairylights.connection.ConnectionLogic;
import com.voidsrift.riftflux.fairylights.tileentity.TileEntityConnectionFastener;
import com.voidsrift.riftflux.fairylights.tileentity.connection.Connection;
import com.voidsrift.riftflux.fairylights.util.Catenary;
import com.voidsrift.riftflux.fairylights.util.Segment;
import com.voidsrift.riftflux.fairylights.util.vectormath.Point3f;
import com.voidsrift.riftflux.fairylights.util.vectormath.Vector3f;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.TextureOffset;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.util.Random;

public abstract class ModelConnection<T extends ConnectionLogic> extends ModelBase {
    private final Vector3f scratchRot = new Vector3f();
    private final Point3f scratchVertex = new Point3f();

    public ModelConnection() {
        textureWidth = ConnectionRenderer.TEXTURE_WIDTH;
        textureHeight = ConnectionRenderer.TEXTURE_HEIGHT;
    }

    public void render(TileEntityConnectionFastener fastener, T logic, World world, int skylight, int moonlight, float delta) {
        renderCord(logic, world, skylight, moonlight, delta);
    }

    public void renderCord(T connectionLogic, World world, int sunlight, int moonlight, float delta) {
        Connection connection = connectionLogic.getConnection();
        Point3f to = connection.getTo();
        if (to == null) {
            return;
        }
        int toBlockBrightness = world.getLightBrightnessForSkyBlocks(
                MathHelper.floor_float(to.x),
                MathHelper.floor_float(to.y),
                MathHelper.floor_float(to.z),
                0);
        int toSunlight = toBlockBrightness & 0xFFFF;
        int toMoonlight = (toBlockBrightness >>> 16) & 0xFFFF;
        Segment[] segments = connection.getCatenary().getSegments();
        Catenary prevCatenary = connection.getPrevCatenary();
        Segment[] segmentsOld = prevCatenary != null ? prevCatenary.getSegments() : null;
        boolean interpolate = segmentsOld != null && segmentsOld != segments;
        float invDelta = 1F - delta;
        float invSegCount = 1F / segments.length;

        GL11.glColor3f(1, 1, 1);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        for (int i = 0; i < segments.length; i++) {
            float v = i * invSegCount;
            OpenGlHelper.setLightmapTextureCoords(
                    OpenGlHelper.lightmapTexUnit,
                    sunlight * (1F - v) + toSunlight * v,
                    moonlight * (1F - v) + toMoonlight * v);
            Segment segment = segments[i];
            Vector3f rotation = segment.getRotationRaw();
            float length = segment.getLength();
            Point3f vertex = segment.getVertexRaw();

            if (interpolate && i < segmentsOld.length) {
                Segment oldSeg = segmentsOld[i];
                scratchRot.x = rotation.x;
                scratchRot.y = rotation.y;
                scratchRot.z = rotation.z;
                scratchRot.interpolate(oldSeg.getRotationRaw(), invDelta, true);
                rotation = scratchRot;

                length = length * delta + oldSeg.getLength() * invDelta;

                scratchVertex.x = vertex.x;
                scratchVertex.y = vertex.y;
                scratchVertex.z = vertex.z;
                scratchVertex.interpolate(oldSeg.getVertexRaw(), invDelta);
                vertex = scratchVertex;
            }
            renderSegment(connectionLogic, i, rotation.y, rotation.x, length, vertex.x, vertex.y, vertex.z, delta);
        }
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
    }

    protected abstract void renderSegment(T connectionLogic, int index, float angleX, float angleY, float length, float x, float y, float z, float delta);

    @Override
    public final ModelRenderer getRandomModelBox(Random rand) {
        throw new UnsupportedOperationException();
    }

    @Override
    public final TextureOffset getTextureOffset(String partName) {
        throw new UnsupportedOperationException();
    }

    @Override
    public final void render(Entity entity, float speed, float swing, float entityAge, float yaw, float pitch, float scale) {
        throw new UnsupportedOperationException();
    }

    @Override
    public final void setLivingAnimations(EntityLivingBase entity, float yaw, float pitch, float delta) {
        throw new UnsupportedOperationException();
    }

    @Override
    public final void setRotationAngles(float speed, float swing, float entityAge, float yaw, float pitch, float scale, Entity entity) {
        throw new UnsupportedOperationException();
    }

    @Override
    protected final void setTextureOffset(String partName, int x, int y) {
        throw new UnsupportedOperationException();
    }
}
