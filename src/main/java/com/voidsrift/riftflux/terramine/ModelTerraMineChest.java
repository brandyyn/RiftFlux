package com.voidsrift.riftflux.terramine;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelChest;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/** Client-only adapter for RiftFlux's common Terra model renderer. */
@SideOnly(Side.CLIENT)
public final class ModelTerraMineChest implements TerraModelRenderable {
    private final ModelChest model = new ModelChest();
    private final int defaultLockTier;
    private int lockTier;
    private int glintRuneTint = TerraMineChestColor.NO_TINT;
    private boolean heldRender;
    private ResourceLocation latchTexture;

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

    public void setGlintRuneTintFromStack(net.minecraft.item.ItemStack stack) {
        this.glintRuneTint = TerraMineChestColor.getStackTint(stack);
    }

    public int getGlintRuneTint() {
        return this.glintRuneTint;
    }

    public int getVisualTier() {
        return this.defaultLockTier;
    }

    public void setHeldRender(boolean heldRender) {
        this.heldRender = heldRender;
    }

    /**
     * Supplies the unmodified source texture for the separate latch model.
     * The renderer clears this after each draw so a shared item model cannot
     * retain another stack's texture state.
     */
    public void setLatchTexture(ResourceLocation latchTexture) {
        this.latchTexture = latchTexture;
    }

    @Override
    public void renderAll() {
        /* ModelChest is authored in the vanilla chest coordinate frame
         * (X/Z=.0625..9375, Y=.125..1).  RiftFlux's generic renderer centers
         * models at (.5, 1.5, .5) before inverting Y/Z, so restore TerraMine's
         * original block-local frame with this local-space translation. */
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef(-0.5F, 0.5F, -0.5F);
            this.model.chestBelow.render(0.0625F);

            // ModelChest's closed lid overlaps the upper body seam by one
            // model unit. Draw the lid last with a relative depth bias. The
            // old held-render path applied the same polygon offset to the
            // body and lid, which left their coplanar rim faces at the same
            // depth and therefore did not solve the z-fighting.
            GL11.glPushAttrib(GL11.GL_POLYGON_BIT);
            try {
                GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
                GL11.glPolygonOffset(-1.0F, this.heldRender ? -2.0F : -1.0F);
                this.model.chestKnob.rotateAngleX = this.model.chestLid.rotateAngleX;
                this.model.chestLid.render(0.0625F);
                if (this.latchTexture != null) {
                    Minecraft.getMinecraft().getTextureManager().bindTexture(this.latchTexture);
                }
                TerraMineChestLockColor.apply(this.lockTier);
                this.model.chestKnob.render(0.0625F);
                TerraMineChestLockColor.reset();
            } finally {
                GL11.glPopAttrib();
            }
        } finally {
            this.latchTexture = null;
            GL11.glPopMatrix();
        }
    }
}
