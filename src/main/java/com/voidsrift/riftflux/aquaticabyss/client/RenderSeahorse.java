package com.voidsrift.riftflux.aquaticabyss.client;

import com.voidsrift.riftflux.aquaticabyss.entity.EntitySeahorse;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.LayeredTexture;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/** Seahorse renderer: a tinted grayscale body with optional markings, then an untinted eye layer. */
@SideOnly(Side.CLIENT)
public class RenderSeahorse extends RenderAquaticCreature {
    private static final String GRAY_TEXTURE = "aquaticabyss:textures/entity/seahorse_grayscale.png";
    private static final ResourceLocation EYES_TEXTURE = new ResourceLocation("aquaticabyss", "textures/entity/seahorse_eyes.png");
    /** Index: mark (0 = none); built on first use. */
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[3];

    public RenderSeahorse() {
        super(new ModelSeahorse());
        setRenderPassModel(new ModelSeahorse(0.01F));
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        int mark = ((EntitySeahorse)entity).mark;
        ResourceLocation texture = TEXTURES[mark];
        if (texture == null) {
            if (mark == 0) {
                texture = new ResourceLocation(GRAY_TEXTURE);
            } else {
                texture = new ResourceLocation("aquaticabyss", "layered/seahorse_" + mark);
                Minecraft.getMinecraft().getTextureManager().loadTexture(texture, new LayeredTexture(
                        GRAY_TEXTURE, "aquaticabyss:textures/entity/seahorse_mark" + mark + ".png"));
            }
            TEXTURES[mark] = texture;
        }
        return texture;
    }

    @Override
    protected void renderModel(EntityLivingBase living, float limbSwing, float limbSwingAmount, float ageInTicks,
                               float headYaw, float headPitch, float scale) {
        EntitySeahorse seahorse = (EntitySeahorse)living;
        bindEntityTexture(living);
        if (!living.isInvisible()) {
            GL11.glColor3f(seahorse.red, seahorse.green, seahorse.blue);
            mainModel.render(living, limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale);
        } else if (!living.isInvisibleToPlayer(Minecraft.getMinecraft().thePlayer)) {
            GL11.glPushMatrix();
            GL11.glColor4f(seahorse.red, seahorse.green, seahorse.blue, 0.15F);
            GL11.glDepthMask(false);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
            GL11.glAlphaFunc(GL11.GL_GREATER, 0.003921569F);
            mainModel.render(living, limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale);
            GL11.glDisable(GL11.GL_BLEND);
            GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
            GL11.glPopMatrix();
            GL11.glDepthMask(true);
        } else {
            mainModel.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, headYaw, headPitch, scale, living);
        }
    }

    @Override
    protected int shouldRenderPass(EntityLivingBase living, int pass, float partialTick) {
        if (pass != 0) {
            return -1;
        }
        bindTexture(EYES_TEXTURE);
        GL11.glColor3f(1.0F, 1.0F, 1.0F);
        return 1;
    }
}
