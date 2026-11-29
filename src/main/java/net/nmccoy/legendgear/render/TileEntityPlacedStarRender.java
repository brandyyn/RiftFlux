package net.nmccoy.legendgear.render;

import com.voidsrift.riftflux.legendgear.client.DeferredFallingStarRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.nmccoy.legendgear.block.TileEntityPlacedStar;
import net.nmccoy.legendgear.entity.EntityFallingStar;
import org.lwjgl.opengl.GL11;

public class TileEntityPlacedStarRender extends TileEntitySpecialRenderer {
    private static final float STAR_SCALE = 0.336F;
    private static final float STAR_Y_OFFSET = 0.35F;

    private final RenderFallingStar starRenderer = new RenderFallingStar();
    private EntityFallingStar displayStar;
    private World displayStarWorld;

    public TileEntityPlacedStarRender() {
        this.starRenderer.setRenderManager(RenderManager.instance);
    }

    @Override
    public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float partialTicks) {
        EntityFallingStar star = this.getDisplayStar(tileEntity);
        if (star == null) {
            return;
        }
        this.starRenderer.tintRgb = tileEntity instanceof TileEntityPlacedStar
                ? ((TileEntityPlacedStar) tileEntity).getGlintRgb() : -1;
        try {
            if (DeferredFallingStarRenderer.deferBlockStar(this.starRenderer, star,
                    x + 0.5, y + STAR_Y_OFFSET, z + 0.5, STAR_SCALE)) {
                return;
            }
            GL11.glPushMatrix();
            GL11.glTranslatef((float) x + 0.5F, (float) y + STAR_Y_OFFSET, (float) z + 0.5F);
            GL11.glScalef(STAR_SCALE, STAR_SCALE, STAR_SCALE);
            this.starRenderer.renderNow(star, 0.0, 0.0, 0.0);
            GL11.glPopMatrix();
        } finally {
            this.starRenderer.tintRgb = -1;
        }
    }

    private EntityFallingStar getDisplayStar(TileEntity tileEntity) {
        World world = Minecraft.getMinecraft().theWorld;
        if (world == null && tileEntity != null) {
            world = tileEntity.getWorldObj();
        }
        if (world == null) {
            return null;
        }
        if (this.displayStar == null || this.displayStarWorld != world) {
            this.displayStarWorld = world;
            this.displayStar = new EntityFallingStar(world);
        }
        this.displayStar.impact = true;
        this.displayStar.dwindle_timer = Math.max(1, EntityFallingStar.DWINDLE_TIME / 3);
        return this.displayStar;
    }
}
