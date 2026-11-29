package com.voidsrift.riftflux.campfire.client.particle;

import org.lwjgl.opengl.GL11;

import com.voidsrift.riftflux.campfire.client.ClientProxy;
import com.voidsrift.riftflux.campfire.common.compat.CampfireBackportCompat;
import com.voidsrift.riftflux.campfire.util.Reference;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/**
 * Campfire smoke. The standalone mod posted a constructing event per particle so other mods could restyle it; nothing
 * outside this package can reach that event after the port, so its one built-in use (space-dimension gravity and
 * atmosphere density) is applied here directly and the per-particle event, its array and its copies are gone.
 */
public class EntityBigSmokeFX extends EntityFX
{

    /** there are 12 smoke textures. */
    public static final int TEXTURE_COUNT = 12;
    public static final ResourceLocation[] TEXTURES = new ResourceLocation[TEXTURE_COUNT];
    static
    {
        for (int i = 0; i < TEXTURE_COUNT; i++)
            TEXTURES[i] = new ResourceLocation(Reference.MODID + ":" + "textures/particle/big_smoke_" + i + ".png");
    }

    protected final int texIndex;
    protected boolean alphaFading = false;
    protected float alphaFadePerTick = -0.015F;
    protected final boolean atmosphericCombustion;
    protected boolean localizedCombustion = true;
    protected final boolean isColored;
    /** Set before the lit layer renders: whether the batch must be drawn after this particle (see {@link BigSmokeBatch}). */
    public boolean batchFlushAfter = true;

    private static final float[] BATCH_VERTICES = new float[20];

    private static void put(float[] v, int offset, float x, float y, float z, float u, float tv)
    {
        v[offset] = x;
        v[offset + 1] = y;
        v[offset + 2] = z;
        v[offset + 3] = u;
        v[offset + 4] = tv;
    }

    /** Whether {@code next} can be drawn in the same batch run: same colour mode and, for coloured smoke, same colour. */
    public boolean sameBatch(EntityBigSmokeFX next)
    {
        return this.isColored == next.isColored && (!this.isColored
                || this.particleRed == next.particleRed && this.particleGreen == next.particleGreen && this.particleBlue == next.particleBlue);
    }

    /**
     * @param colored
     *            whether {@code red}, {@code green} and {@code blue} tint the smoke (coloured signal smoke); otherwise they
     *            are ignored and the smoke stays white
     */
    public EntityBigSmokeFX(World world, int x, int y, int z, boolean signalFire, boolean colored, float red, float green, float blue)
    {
        super(world, x, y, z);

        this.setPosition(x + 0.5 + (rand.nextDouble() / 3.0 * (rand.nextBoolean() ? 1 : -1)),
                y + rand.nextDouble() + rand.nextDouble(),
                z + 0.5 + (rand.nextDouble() / 3.0 * (rand.nextBoolean() ? 1 : -1)));

        this.particleScale = 6.0F * (rand.nextFloat() * 0.5F + 0.5F);
        this.setSize(0.25F, 0.25F);
        this.particleGravity = 0.000003F;
        this.motionY = 0.075 + this.rand.nextFloat() / 500.0F;
        this.noClip = false;

        if (signalFire)
        {
            this.particleMaxAge = rand.nextInt(50) + 280;
            this.particleAlpha = 0.95F;
        }
        else
        {
            this.particleMaxAge = rand.nextInt(50) + 80;
            this.particleAlpha = 0.9F;
        }

        if (colored)
            this.setRBGColorF(red, green, blue);

        this.atmosphericCombustion = CampfireBackportCompat.atmosphericCombustion(world);

        // Galacticraft / Advanced Rocketry: smoke falls and rises according to the dimension; 1 and 1 elsewhere.
        this.particleGravity *= CampfireBackportCompat.getGravityMultiplier(world);
        this.motionY *= 1 / MathHelper.clamp_float(CampfireBackportCompat.getAtmosphereDensity(world, MathHelper.floor_double(this.posY)), 0.25F, 8.0F);

        this.texIndex = rand.nextInt(TEXTURE_COUNT);
        this.isColored = this.particleRed != 1.0F || this.particleGreen != 1.0F || this.particleBlue != 1.0F;
    }

    @Override
    public void renderParticle(Tessellator tess, float partialTicks, float rotX, float rotXZ, float rotZ, float rotYZ, float rotXY)
    {
        // Skip rendering fully transparent smoke to avoid redundant GL work
        if (this.particleAlpha <= 0.0F)
        {
            this.setDead();
            return;
        }

        rotX = ActiveRenderInfo.rotationX;
        rotXZ = ActiveRenderInfo.rotationXZ;
        rotZ = ActiveRenderInfo.rotationZ;
        rotYZ = ActiveRenderInfo.rotationYZ;
        rotXY = ActiveRenderInfo.rotationXY;

        // EffectRenderer sets interpPos from the view entity once per frame; no per-particle recomputation.
        float partialPosX = (float) (prevPosX + (posX - prevPosX) * partialTicks - interpPosX);
        float partialPosY = (float) (prevPosY + (posY - prevPosY) * partialTicks - interpPosY);
        float partialPosZ = (float) (prevPosZ + (posZ - prevPosZ) * partialTicks - interpPosZ);

        float scale = 0.1F * particleScale;

        if (BigSmokeBatch.available())
        {
            float[] v = BATCH_VERTICES;
            put(v, 0, partialPosX - rotX * scale - rotYZ * scale, partialPosY - rotXZ * scale, partialPosZ - rotZ * scale - rotXY * scale, 1, 1);
            put(v, 5, partialPosX - rotX * scale + rotYZ * scale, partialPosY + rotXZ * scale, partialPosZ - rotZ * scale + rotXY * scale, 1, 0);
            put(v, 10, partialPosX + rotX * scale + rotYZ * scale, partialPosY + rotXZ * scale, partialPosZ + rotZ * scale + rotXY * scale, 0, 0);
            put(v, 15, partialPosX + rotX * scale - rotYZ * scale, partialPosY - rotXZ * scale, partialPosZ + rotZ * scale - rotXY * scale, 0, 1);
            BigSmokeBatch.add(this.texIndex, v, particleRed, particleGreen, particleBlue, particleAlpha, this.isColored);
            if (this.batchFlushAfter)
                BigSmokeBatch.flush();
            return;
        }
        BigSmokeBatch.flush();

        GL11.glEnable(GL11.GL_BLEND);
        OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GL11.glDepthMask(true);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.003921569F);

        Minecraft.getMinecraft().renderEngine.bindTexture(TEXTURES[this.texIndex]);

        tess.startDrawingQuads();

        tess.setColorRGBA_F(particleRed, particleGreen, particleBlue, particleAlpha);
        if (this.isColored)
        {
            // brightens colored campfire textures by 37/255 to make CampfireBackportConfig.colourfulSmoke a bit more vibrant
            ClientProxy.enableGLSecondaryColor(37F / 255F, particleRed, particleGreen, particleBlue);
        }

        tess.setBrightness(15 << 20 | 14 << 4); // slightly less than MiscUtil.MAX_LIGHT_BRIGHTNESS so that smoke doesn't glow super bright with shaders

        tess.addVertexWithUV(partialPosX - rotX * scale - rotYZ * scale, partialPosY - rotXZ * scale, partialPosZ - rotZ * scale - rotXY * scale, 1, 1);
        tess.addVertexWithUV(partialPosX - rotX * scale + rotYZ * scale, partialPosY + rotXZ * scale, partialPosZ - rotZ * scale + rotXY * scale, 1, 0);
        tess.addVertexWithUV(partialPosX + rotX * scale + rotYZ * scale, partialPosY + rotXZ * scale, partialPosZ + rotZ * scale + rotXY * scale, 0, 0);
        tess.addVertexWithUV(partialPosX + rotX * scale - rotYZ * scale, partialPosY - rotXZ * scale, partialPosZ + rotZ * scale - rotXY * scale, 0, 1);

        tess.draw();

        if (this.isColored)
            ClientProxy.disableGLSecondaryColor();
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glDepthMask(false);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
    }

    @Override
    public int getFXLayer()
    {
        return 3;
    }

    @Override
    public void onUpdate()
    {
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;

        // Cull distant campfire smoke to avoid ticking it forever outside of view range
        EntityLivingBase viewer = Minecraft.getMinecraft().renderViewEntity;
        if (viewer != null)
        {
            double dx = this.posX - viewer.posX;
            double dy = this.posY - viewer.posY;
            double dz = this.posZ - viewer.posZ;

            int renderChunks = Minecraft.getMinecraft().gameSettings.renderDistanceChunks;
            if (renderChunks > 0)
            {
                double maxRange = (double) (renderChunks * 16);
                if (dx * dx + dy * dy + dz * dz > maxRange * maxRange)
                {
                    this.setDead();
                    return;
                }
            }
        }

        // sadly, this doesn't work on the dedicated server. it appears that advanced rocketry doesn't tell the client about localized atmosphere information! galacticraft seems to work, though.
        if (!this.atmosphericCombustion && this.localizedCombustion && this.particleAge % 10 == 0 && !CampfireBackportCompat.localizedCombustion(this.worldObj,
                Blocks.air, MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ)))
        {
            this.localizedCombustion = false;
            this.alphaFading = true;
            this.alphaFadePerTick = -0.09F;
        }

        if (this.particleAge++ >= this.particleMaxAge - 60)
            this.alphaFading = true;

        if (this.particleAge < this.particleMaxAge && this.particleAlpha > 0.0F)
        {
            float motionScale = this.localizedCombustion ? 5000.0F : 10.0F;
            this.motionX += this.rand.nextFloat() / motionScale * (this.rand.nextBoolean() ? 1 : -1);
            this.motionZ += this.rand.nextFloat() / motionScale * (this.rand.nextBoolean() ? 1 : -1);

            this.motionY -= this.particleGravity;

            this.moveEntity(this.motionX, this.motionY, this.motionZ);

            if (this.alphaFading)
                this.particleAlpha = MathHelper.clamp_float(this.particleAlpha + this.alphaFadePerTick, 0.0F, 1.0F);
        }
        else
            this.setDead();
    }

}
