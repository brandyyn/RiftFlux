package com.voidsrift.riftflux.terramine;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelChest;
import org.lwjgl.opengl.GL11;

/** Client-only adapter for RiftFlux's common Terra model renderer. */
@SideOnly(Side.CLIENT)
public final class ModelTerraMineChest implements TerraModelRenderable {
    private final ModelChest model = new ModelChest();
    private final int defaultLockTier;
    private int lockTier;
    private boolean heldRender;

    public ModelTerraMineChest() {
        this(0);
    }

    public ModelTerraMineChest(int defaultLockTier) {
        this.defaultLockTier = TerraMineChestLockColor.clampTier(defaultLockTier);
        this.lockTier = this.defaultLockTier;
    }

    /** Set latch tier from a placed chest item without retaining stale state. */
    public void setLockTierFromStack(net.minecraft.item.ItemStack stack) {
        int tier = this.defaultLockTier;
        if (stack != null && stack.hasTagCompound() && stack.getTagCompound().hasKey("rarity")) {
            tier = stack.getTagCompound().getInteger("rarity");
        }
        this.lockTier = TerraMineChestLockColor.clampTier(tier);
    }

    public void setHeldRender(boolean heldRender) {
        this.heldRender = heldRender;
    }

    @Override
    public void renderAll() {
        /* ModelChest is authored in the vanilla chest coordinate frame
         * (X/Z=.0625..9375, Y=.125..1).  RiftFlux's generic renderer centers
         * models at (.5, 1.5, .5) before inverting Y/Z, so restore TerraMine's
         * original block-local frame with this local-space translation. */
        GL11.glPushMatrix();
        if (this.heldRender) {
            // The first/third-person hand model can share depth with the
            // chest's coplanar vanilla ModelChest faces. Offset only held
            // renders; inventory/entity/world geometry stays unchanged.
            GL11.glPushAttrib(GL11.GL_POLYGON_BIT);
            GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
            GL11.glPolygonOffset(-1.0F, -1.0F);
        }
        try {
            GL11.glTranslatef(-0.5F, 0.5F, -0.5F);
            this.model.chestBelow.render(0.0625F);

            // ModelChest's closed lid overlaps the upper body seam by one
            // model unit. Draw lid last with a tiny depth bias so textured
            // TerraMine faces never compete at that shared edge.
            GL11.glPushAttrib(GL11.GL_POLYGON_BIT);
            try {
                GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
                GL11.glPolygonOffset(-1.0F, -1.0F);
                this.model.chestKnob.rotateAngleX = this.model.chestLid.rotateAngleX;
                this.model.chestLid.render(0.0625F);
                TerraMineChestLockColor.apply(this.lockTier);
                this.model.chestKnob.render(0.0625F);
                TerraMineChestLockColor.reset();
            } finally {
                GL11.glPopAttrib();
            }
        } finally {
            if (this.heldRender) {
                GL11.glPopAttrib();
            }
            GL11.glPopMatrix();
        }
    }
}
