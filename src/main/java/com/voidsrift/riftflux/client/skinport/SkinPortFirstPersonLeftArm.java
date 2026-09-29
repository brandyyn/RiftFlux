package com.voidsrift.riftflux.client.skinport;

import com.voidsrift.riftflux.mixin.accessor.ModelBoxAccessor;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.PositionTextureVertex;
import net.minecraft.client.model.TexturedQuad;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Builds a first-person-only left arm whose geometry exactly matches
 * SkinPort's model while its texture faces are turned 180 degrees around Y.
 * This keeps Battlegear's proven placement and does not mirror the skin.
 */
public final class SkinPortFirstPersonLeftArm {
    private static final Map<ModelRenderer, ModelRenderer> MODELS =
            new WeakHashMap<ModelRenderer, ModelRenderer>();

    private SkinPortFirstPersonLeftArm() {
    }

    public static ModelRenderer get(ModelBase model, ModelRenderer source) {
        ModelRenderer copy = MODELS.get(source);
        if (copy == null) {
            copy = copyTree(model, source);
            MODELS.put(source, copy);
        }
        syncTree(source, copy);
        return copy;
    }

    private static ModelRenderer copyTree(ModelBase model, ModelRenderer source) {
        ModelRenderer copy = new ModelRenderer(model);
        copy.setTextureSize((int) source.textureWidth, (int) source.textureHeight);

        for (Object value : source.cubeList) {
            if (value instanceof ModelBox) {
                copy.cubeList.add(copyBoxWithTurnedFaces(copy, (ModelBox) value));
            }
        }

        if (source.childModels != null) {
            for (Object value : source.childModels) {
                if (value instanceof ModelRenderer) {
                    copy.addChild(copyTree(model, (ModelRenderer) value));
                }
            }
        }
        return copy;
    }

    private static ModelBox copyBoxWithTurnedFaces(ModelRenderer owner, ModelBox source) {
        ModelBoxAccessor sourceAccess = (ModelBoxAccessor) source;
        PositionTextureVertex[] sourceVertices = sourceAccess.riftflux$getVertexPositions();
        TexturedQuad[] sourceQuads = sourceAccess.riftflux$getQuadList();

        float minX = Float.POSITIVE_INFINITY;
        float maxX = Float.NEGATIVE_INFINITY;
        float minZ = Float.POSITIVE_INFINITY;
        float maxZ = Float.NEGATIVE_INFINITY;
        for (PositionTextureVertex vertex : sourceVertices) {
            minX = Math.min(minX, (float) vertex.vector3D.xCoord);
            maxX = Math.max(maxX, (float) vertex.vector3D.xCoord);
            minZ = Math.min(minZ, (float) vertex.vector3D.zCoord);
            maxZ = Math.max(maxZ, (float) vertex.vector3D.zCoord);
        }

        TexturedQuad[] turnedQuads = new TexturedQuad[sourceQuads.length];
        for (int quadIndex = 0; quadIndex < sourceQuads.length; quadIndex++) {
            PositionTextureVertex[] vertices = sourceQuads[quadIndex].vertexPositions;
            float minU = Float.POSITIVE_INFINITY;
            float maxU = Float.NEGATIVE_INFINITY;
            float minV = Float.POSITIVE_INFINITY;
            float maxV = Float.NEGATIVE_INFINITY;
            for (PositionTextureVertex vertex : vertices) {
                minU = Math.min(minU, vertex.texturePositionX);
                maxU = Math.max(maxU, vertex.texturePositionX);
                minV = Math.min(minV, vertex.texturePositionY);
                maxV = Math.max(maxV, vertex.texturePositionY);
            }
            boolean endCap = quadIndex == 2 || quadIndex == 3;
            PositionTextureVertex[] turnedVertices = new PositionTextureVertex[vertices.length];
            for (int vertexIndex = 0; vertexIndex < vertices.length; vertexIndex++) {
                PositionTextureVertex vertex = vertices[vertexIndex];
                turnedVertices[vertexIndex] = new PositionTextureVertex(
                        minX + maxX - (float) vertex.vector3D.xCoord,
                        (float) vertex.vector3D.yCoord,
                        minZ + maxZ - (float) vertex.vector3D.zCoord,
                        minU + maxU - vertex.texturePositionX,
                        endCap ? minV + maxV - vertex.texturePositionY : vertex.texturePositionY);
            }
            turnedQuads[quadIndex] = new TexturedQuad(turnedVertices);
        }

        ModelBox copy = new ModelBox(owner, 0, 0, 0.0F, 0.0F, 0.0F, 0, 0, 0, 0.0F);
        ((ModelBoxAccessor) copy).riftflux$setQuadList(turnedQuads);
        return copy;
    }

    private static void syncTree(ModelRenderer source, ModelRenderer copy) {
        copy.rotationPointX = source.rotationPointX;
        copy.rotationPointY = source.rotationPointY;
        copy.rotationPointZ = source.rotationPointZ;
        copy.rotateAngleX = source.rotateAngleX;
        copy.rotateAngleY = source.rotateAngleY;
        copy.rotateAngleZ = source.rotateAngleZ;
        copy.offsetX = source.offsetX;
        copy.offsetY = source.offsetY;
        copy.offsetZ = source.offsetZ;
        copy.showModel = source.showModel;
        copy.isHidden = source.isHidden;

        if (source.childModels == null || copy.childModels == null) {
            return;
        }
        int childCount = Math.min(source.childModels.size(), copy.childModels.size());
        for (int index = 0; index < childCount; index++) {
            Object sourceChild = source.childModels.get(index);
            Object copyChild = copy.childModels.get(index);
            if (sourceChild instanceof ModelRenderer && copyChild instanceof ModelRenderer) {
                syncTree((ModelRenderer) sourceChild, (ModelRenderer) copyChild);
            }
        }
    }
}
