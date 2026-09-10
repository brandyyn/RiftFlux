package com.voidsrift.riftflux.terramine;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelChest;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import terraWorld.terraArts.Common.Tile.TileEntityTAChest;

/** TerraMine's original single-chest transform, adapted to 1.7.10 names. */
@SideOnly(Side.CLIENT)
public final class RenderTerraMineChestTileEntity extends TileEntitySpecialRenderer {
    private final ResourceLocation texture;
    private final ModelChest model = new ModelChest();

    public RenderTerraMineChestTileEntity(ResourceLocation texture) {
        this.texture = texture;
    }

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTicks) {
        int metadata = tile == null ? 0 : tile.getBlockMetadata();
        int rotation = rotationForMetadata(metadata);
        TileEntityTAChest chest = tile instanceof TileEntityTAChest ? (TileEntityTAChest) tile : null;
        int lockTier = chest == null ? 0 : TerraMineChestLockColor.clampTier(chest.rarity);
        float lidAngle = chest == null ? 0.0F
                : chest.prevLidAngle + (chest.lidAngle - chest.prevLidAngle) * partialTicks;
        lidAngle = 1.0F - lidAngle;
        lidAngle = 1.0F - lidAngle * lidAngle * lidAngle;
        float lidRotation = -(lidAngle * (float) Math.PI / 2.0F);

        boolean rescaleNormal = GL11.glIsEnabled(GL12_RESCALE_NORMAL);
        GL11.glPushMatrix();
        GL11.glEnable(GL12_RESCALE_NORMAL);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        // ModelChest's bottom face is exactly on the supporting block plane.
        // Move the TESR one thousandth of a block up to remove that coplanar
        // depth overlap without changing its visible silhouette.
        GL11.glTranslatef((float) x, (float) y + 1.001F, (float) z + 1.0F);
        GL11.glScalef(1.0F, -1.0F, -1.0F);
        GL11.glTranslatef(0.5F, 0.5F, 0.5F);
        GL11.glRotatef(rotation, 0.0F, 1.0F, 0.0F);
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        bindTexture(this.texture);
        this.model.chestLid.rotateAngleX = lidRotation;
        this.model.chestKnob.rotateAngleX = lidRotation;

        // Render body first, then bias the overlapping lid toward the camera.
        // ModelChest intentionally overlaps these parts by one model unit;
        // without this bias TerraMine's textured seam can z-fight while closed.
        this.model.chestBelow.render(0.0625F);
        GL11.glPushAttrib(GL11.GL_POLYGON_BIT);
        try {
            GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
            GL11.glPolygonOffset(-1.0F, -1.0F);
            this.model.chestLid.render(0.0625F);
            TerraMineChestLockColor.apply(lockTier);
            this.model.chestKnob.render(0.0625F);
            TerraMineChestLockColor.reset();
        } finally {
            GL11.glPopAttrib();
        }
        if (!rescaleNormal) {
            GL11.glDisable(GL12_RESCALE_NORMAL);
        }
        GL11.glPopMatrix();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private static int rotationForMetadata(int metadata) {
        switch (metadata & 3) {
            case 0:
                return 90;
            case 1:
                return 270;
            case 2:
                return 180;
            default:
                return 0;
        }
    }

    private static final int GL12_RESCALE_NORMAL = 32826;
}
