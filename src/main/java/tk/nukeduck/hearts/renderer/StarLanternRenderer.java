package tk.nukeduck.hearts.renderer;

import com.voidsrift.riftflux.legendgear.client.DeferredFallingStarRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import tk.nukeduck.hearts.HeartColorData;
import tk.nukeduck.hearts.block.TileEntityHeartLantern;
import net.nmccoy.legendgear.entity.EntityFallingStar;
import net.nmccoy.legendgear.render.RenderFallingStar;
import org.lwjgl.opengl.GL11;

public class StarLanternRenderer
extends LanternRenderer {
    private static final ResourceLocation STAR_LANTERN_TEXTURE =
            new ResourceLocation("hearts", "textures/models/star_lantern.png");
    private static final float STAR_Y_OFFSET = -1.27f;
    private static final float STAR_SCALE = 0.336f;
    private EntityFallingStar displayStar;
    private World displayStarWorld;
    private final RenderFallingStar starRenderer = new RenderFallingStar();

    public StarLanternRenderer() {
        this.starRenderer.setRenderManager(RenderManager.instance);
    }

    @Override
    protected ResourceLocation getLanternTexture() {
        return STAR_LANTERN_TEXTURE;
    }

    @Override
    protected void renderLanternCore(TileEntity tileEntity, double x, double y, double z,
            float partialTicks, boolean preview) {
        EntityFallingStar star = this.getDisplayStar(tileEntity);
        if (star == null) {
            return;
        }
        int color = tileEntity instanceof TileEntityHeartLantern
                ? ((TileEntityHeartLantern) tileEntity).getHeartColor() : HeartColorData.NO_TINT;
        this.starRenderer.tintRgb = color == HeartColorData.NO_TINT ? -1 : color & 0xFFFFFF;
        try {
            // Keeps the star's fog toggle out of the TESR so the lantern model stays batched.
            // Matches LanternRenderer's (x + 0.5, y + 1.5, z + 0.5) base translate.
            if (!preview && DeferredFallingStarRenderer.deferBlockStar(this.starRenderer, star,
                    x + 0.5, y + 1.5 + STAR_Y_OFFSET, z + 0.5, STAR_SCALE)) {
                return;
            }
            GL11.glPushMatrix();
            GL11.glTranslatef((float)0.0f, (float)STAR_Y_OFFSET, (float)0.0f);
            GL11.glScalef((float)STAR_SCALE, (float)STAR_SCALE, (float)STAR_SCALE);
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
