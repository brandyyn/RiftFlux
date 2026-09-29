package com.voidsrift.riftflux.pigs.client;

import com.voidsrift.riftflux.pigs.PigHelmets;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelQuadruped;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.ForgeHooksClient;
import org.lwjgl.opengl.GL11;

/**
 * Draws a pig's helmet exactly as the player renderer draws a helmet: the same armour model (Forge custom models
 * included), rendered through the model's own render with only the head parts shown, then moved from the player
 * head onto the pig's head. The pig head is the same 8x8x8 box as a player head.
 */
@SideOnly(Side.CLIENT)
public final class PigHelmetRenderer {
    /** Helmet layer model, as RenderBiped uses for helmets and chestplates. */
    private static final ModelBiped DEFAULT_MODEL = new ModelBiped(1.0F);
    /** ModelPig draws a baby's head this far down and back, in model pixels. */
    private static final float CHILD_HEAD_Y = 4.0F;
    private static final float CHILD_HEAD_Z = 4.0F;
    /** Size factor that keeps the helmet from z-fighting with the body. */
    private static final float HELMET_GROWTH = 1.02F;

    private PigHelmetRenderer() {
    }

    public static void render(EntityPig pig, ModelQuadruped model, float scale) {
        ItemStack helmet = PigHelmets.getHelmet(pig);
        if (helmet == null || !(helmet.getItem() instanceof ItemArmor)) {
            return;
        }
        ModelBiped armorModel = ForgeHooksClient.getArmorModel(pig, helmet, 0, DEFAULT_MODEL);

        GL11.glPushMatrix();
        if (pig.isChild()) {
            GL11.glTranslatef(0.0F, CHILD_HEAD_Y * scale, CHILD_HEAD_Z * scale);
        }
        // Follow the pig head's pose (ModelRenderer order: pivot, then Z, Y, X).
        GL11.glTranslatef(model.head.rotationPointX * scale, model.head.rotationPointY * scale, model.head.rotationPointZ * scale);
        GL11.glRotatef(model.head.rotateAngleZ * (180F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
        GL11.glRotatef(model.head.rotateAngleY * (180F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(model.head.rotateAngleX * (180F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
        // The pig head box spans y -4..4 and z -8..0 around its pivot; a player head spans y -8..0 and z -4..4.
        GL11.glTranslatef(0.0F, 4.0F * scale, -4.0F * scale);
        // The helmet's back face lies flush with the front of the pig's body and z-fights with it; draw it a hair larger.
        GL11.glScalef(HELMET_GROWTH, HELMET_GROWTH, HELMET_GROWTH);

        prepareHelmetModel(armorModel);
        Minecraft.getMinecraft().getTextureManager().bindTexture(RenderBiped.getArmorResource(pig, helmet, 0, null));
        ItemArmor armor = (ItemArmor) helmet.getItem();
        int color = armor.getColor(helmet);
        if (color != -1) {
            GL11.glColor3f((color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F);
        }
        renderHelmet(armorModel, pig, scale);
        if (color != -1) {
            // Dyed leather also draws its undyed overlay layer.
            GL11.glColor3f(1.0F, 1.0F, 1.0F);
            Minecraft.getMinecraft().getTextureManager().bindTexture(RenderBiped.getArmorResource(pig, helmet, 0, "overlay"));
            renderHelmet(armorModel, pig, scale);
        }
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        restoreModel(armorModel);
        GL11.glPopMatrix();
    }

    /** Like RenderBiped for the helmet slot: head and headwear only, standing adult pose. */
    private static void prepareHelmetModel(ModelBiped model) {
        model.bipedHead.showModel = true;
        model.bipedHeadwear.showModel = true;
        model.bipedBody.showModel = false;
        model.bipedRightArm.showModel = false;
        model.bipedLeftArm.showModel = false;
        model.bipedRightLeg.showModel = false;
        model.bipedLeftLeg.showModel = false;
        model.isSneak = false;
        model.isRiding = false;
        model.isChild = false;
        model.aimedBow = false;
        model.heldItemLeft = 0;
        model.heldItemRight = 0;
    }

    /** Custom armour models are shared with the player renderer; leave every part visible again. */
    private static void restoreModel(ModelBiped model) {
        model.bipedBody.showModel = true;
        model.bipedRightArm.showModel = true;
        model.bipedLeftArm.showModel = true;
        model.bipedRightLeg.showModel = true;
        model.bipedLeftLeg.showModel = true;
    }

    /**
     * The model's full render, as for a player: custom models attach and pose their extra pieces there. Head yaw and
     * pitch are 0 because the pig head's pose is already applied.
     */
    private static void renderHelmet(ModelBiped model, EntityPig pig, float scale) {
        model.render(pig, 0.0F, 0.0F, pig.ticksExisted, 0.0F, 0.0F, scale);
    }
}
