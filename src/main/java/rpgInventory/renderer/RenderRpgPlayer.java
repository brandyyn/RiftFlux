/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.eventhandler.SubscribeEvent
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.model.ModelBiped
 *  net.minecraft.client.model.ModelRenderer
 *  net.minecraft.client.renderer.entity.RenderPlayer
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.MathHelper
 *  net.minecraft.util.ResourceLocation
 *  net.minecraftforge.client.event.RenderHandEvent
 *  net.minecraftforge.client.event.RenderPlayerEvent$Post
 *  net.minecraftforge.client.event.RenderPlayerEvent$Pre
 *  net.minecraftforge.client.event.RenderPlayerEvent$SetArmorModel
 *  org.lwjgl.opengl.GL11
 */
package rpgInventory.renderer;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import org.lwjgl.opengl.GL11;
import rpgInventory.RpgInventoryMod;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import rpgInventory.item.armor.ItemRpgInvArmor;
import com.voidsrift.riftflux.vortex.hexxitgear.item.ItemHexxitCape;
import rpgInventory.models.GloveLeft;
import rpgInventory.models.GloveRight;
import rpgInventory.models.ModelNecklace;
import com.voidsrift.riftflux.ModConfig;

public class RenderRpgPlayer {
    private GloveRight rightglove = new GloveRight();
    private GloveLeft leftglove = new GloveLeft();
    private ModelNecklace necklace = new ModelNecklace();
    private final Minecraft mc = Minecraft.getMinecraft();
    float rotation = 0.0f;
    float i = 0.0f;
    public ModelBiped biped;
    public ModelRenderer replacement;
    public float progress;

    @SubscribeEvent
    public void PlayerFPRenderer(RenderHandEvent e) {
    }

    private void renderHand(ItemStack glove) {
    }

    @SubscribeEvent
    public void playerPreRendering(RenderPlayerEvent.Pre evt) {
        int brightness = evt.entityPlayer.getBrightnessForRender(evt.partialRenderTick);
        int lightX = brightness & 65535;
        int lightY = brightness >>> 16;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(true);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        PlayerRpgInventory inventory = PlayerRpgInventory.get(evt.entityPlayer);
        ItemStack cloak = inventory == null ? null : inventory.getCloak();
        if (ModConfig.rpgInventoryEnableInvisibilityCloak
                && cloak != null && cloak.getItem() == RpgInventoryMod.cloakI) {
            evt.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void renderRpgCape(RenderPlayerEvent.Specials.Pre evt) {
        PlayerRpgInventory inventory = PlayerRpgInventory.get(evt.entityPlayer);
        ItemStack cloak = inventory == null ? null : inventory.getCloak();
        if (cloak == null || !(cloak.getItem() instanceof ItemRpgInvArmor)) {
            return;
        }
        evt.renderCape = false;
        if (cloak.getItem() != RpgInventoryMod.cloakI || !ModConfig.rpgInventoryEnableInvisibilityCloak) {
            this.rendercape(evt.entityPlayer, cloak, evt.partialRenderTick, evt.renderer.modelBipedMain);
        }
    }

    @SubscribeEvent
    public void PlayerPostrenderer(RenderPlayerEvent.Post evt) {
        // RPGInventory shields no longer use sneak + right-click blocking.
        // Their protection and set effects are innate, so there is no raised
        // shield/mantle animation to render here.
    }

    @SubscribeEvent
    public void PlayerRender(RenderPlayerEvent.Specials.Post evt) {
        PlayerRpgInventory inventory = PlayerRpgInventory.get(evt.entityPlayer);
        if (inventory == null) {
            return;
        }
        ModelBiped playerModel = evt.renderer.modelBipedMain;
        ItemStack gloves = inventory.getGloves();
        ItemStack necklace = inventory.getNecklace();
        ItemStack shield = inventory.getShield();
        if (gloves != null && gloves.getItem() instanceof ItemRpgInvArmor) {
            this.mc.renderEngine.bindTexture(((ItemRpgInvArmor)gloves.getItem()).getTexture());
            this.renderGloves(gloves, playerModel);
        }
        if (necklace != null && necklace.getItem() instanceof ItemRpgInvArmor) {
            this.mc.renderEngine.bindTexture(((ItemRpgInvArmor)necklace.getItem()).getTexture());
            this.renderNecklace(necklace, evt.entityPlayer, playerModel);
        }
        if (shield != null && shield.getItem() instanceof ItemRpgInvArmor) {
            this.mc.renderEngine.bindTexture(((ItemRpgInvArmor)shield.getItem()).getTexture());
            this.renderShield(shield, evt.entityPlayer, inventory, playerModel);
        }
    }

    private void rendercape(EntityPlayer player, ItemStack cloak, float partialTick, ModelBiped playerModel) {
        if (cloak != null && cloak.getItem() != null) {
            GL11.glPushMatrix();
            this.mc.renderEngine.bindTexture(((ItemRpgInvArmor)cloak.getItem()).getTexture());
            GL11.glTranslatef((float)0.0f, (float)0.0f, (float)0.125f);
            double var22 = player.field_71091_bM + (player.field_71094_bP - player.field_71091_bM) * (double)partialTick - (player.prevPosX + (player.posX - player.prevPosX) * (double)partialTick);
            double var24 = player.field_71096_bN + (player.field_71095_bQ - player.field_71096_bN) * (double)partialTick - (player.prevPosY + (player.posY - player.prevPosY) * (double)partialTick);
            double var9 = player.field_71097_bO + (player.field_71085_bR - player.field_71097_bO) * (double)partialTick - (player.prevPosZ + (player.posZ - player.prevPosZ) * (double)partialTick);
            float var11 = player.prevRenderYawOffset + (player.renderYawOffset - player.prevRenderYawOffset) * partialTick;
            double var12 = MathHelper.sin((float)(var11 * (float)Math.PI / 180.0f));
            double var14 = -MathHelper.cos((float)(var11 * (float)Math.PI / 180.0f));
            float var16 = (float)var24 * 10.0f;
            if (var16 < -6.0f) {
                var16 = -6.0f;
            }
            if (var16 > 32.0f) {
                var16 = 32.0f;
            }
            float var17 = (float)(var22 * var12 + var9 * var14) * 100.0f;
            float var18 = (float)(var22 * var14 - var9 * var12) * 100.0f;
            if (var17 < 0.0f) {
                var17 = 0.0f;
            }
            float var19 = player.prevCameraYaw + (player.cameraYaw - player.prevCameraYaw) * partialTick;
            var16 += MathHelper.sin((float)((player.prevDistanceWalkedModified + (player.distanceWalkedModified - player.prevDistanceWalkedModified) * partialTick) * 6.0f)) * 32.0f * var19;
            if (player.isSneaking()) {
                var16 += 25.0f;
            }
            GL11.glRotatef((float)(6.0f + var17 / 2.0f + var16), (float)1.0f, (float)0.0f, (float)0.0f);
            GL11.glRotatef((float)(var18 / 2.0f), (float)0.0f, (float)0.0f, (float)1.0f);
            GL11.glRotatef((float)(-var18 / 2.0f), (float)0.0f, (float)1.0f, (float)0.0f);
            GL11.glRotatef((float)180.0f, (float)0.0f, (float)1.0f, (float)0.0f);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            if (cloak.getItem() instanceof ItemHexxitCape) {
                renderHexxitCape(0.0625f);
            } else if (cloak.getItem() == RpgInventoryMod.cloakI) {
                playerModel.renderCloak(0.0625f);
            } else {
                renderWoolCape(0.0625f);
            }
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glPopMatrix();
        }
    }

    /**
     * Renders Hexxit capes with the vanilla cape UV layout, but without the
     * bottom box face. That face samples the texture's edge strip and turns
     * the magician's tattered lower edge into a solid bar. The front, back,
     * side, and top faces stay identical to the vanilla/scale-cape geometry.
     */
    private static void renderHexxitCape(float scale) {
        float left = -5.0F * scale;
        float right = 5.0F * scale;
        float top = 0.0F;
        float bottom = 16.0F * scale;
        float front = -1.0F * scale;
        float back = 0.0F;
        double u0 = 0.0D / 64.0D;
        double u1 = 1.0D / 64.0D;
        double u11 = 11.0D / 64.0D;
        double u12 = 12.0D / 64.0D;
        double u22 = 22.0D / 64.0D;
        double v0 = 0.0D;
        double v1 = 1.0D / 32.0D;
        double v17 = 17.0D / 32.0D;
        Tessellator tessellator = Tessellator.instance;

        tessellator.startDrawingQuads();

        // Vanilla ModelBox quad 4: front face (texture x=1..11).
        tessellator.setNormal(0.0F, 0.0F, -1.0F);
        tessellator.addVertexWithUV(right, top, front, u11, v1);
        tessellator.addVertexWithUV(left, top, front, u1, v1);
        tessellator.addVertexWithUV(left, bottom, front, u1, v17);
        tessellator.addVertexWithUV(right, bottom, front, u11, v17);

        // Vanilla ModelBox quad 2: top edge (texture y=0..1). Keep this
        // surface so the silhouette matches the scale cape; omit only the
        // underside, whose UVs are a solid strip on the magician texture.
        tessellator.setNormal(0.0F, -1.0F, 0.0F);
        tessellator.addVertexWithUV(right, top, back, u11, v0);
        tessellator.addVertexWithUV(left, top, back, u1, v0);
        tessellator.addVertexWithUV(left, top, front, u1, v1);
        tessellator.addVertexWithUV(right, top, front, u11, v1);

        // Vanilla ModelBox quad 5: back face (texture x=12..22).
        tessellator.setNormal(0.0F, 0.0F, 1.0F);
        tessellator.addVertexWithUV(left, top, back, u22, v1);
        tessellator.addVertexWithUV(right, top, back, u12, v1);
        tessellator.addVertexWithUV(right, bottom, back, u12, v17);
        tessellator.addVertexWithUV(left, bottom, back, u22, v17);

        // Vanilla ModelBox quad 1: left edge (texture x=0..1).
        tessellator.setNormal(-1.0F, 0.0F, 0.0F);
        tessellator.addVertexWithUV(left, top, front, u1, v1);
        tessellator.addVertexWithUV(left, top, back, u0, v1);
        tessellator.addVertexWithUV(left, bottom, back, u0, v17);
        tessellator.addVertexWithUV(left, bottom, front, u1, v17);

        // Vanilla ModelBox quad 0: right edge (texture x=11..12).
        tessellator.setNormal(1.0F, 0.0F, 0.0F);
        tessellator.addVertexWithUV(right, top, back, u12, v1);
        tessellator.addVertexWithUV(right, top, front, u11, v1);
        tessellator.addVertexWithUV(right, bottom, front, u11, v17);
        tessellator.addVertexWithUV(right, bottom, back, u12, v17);

        tessellator.draw();
    }

    /** Renders legacy 16x16 RPG wool capes at their native pixel aspect. */
    private static void renderWoolCape(float scale) {
        float left = -5.0F * scale;
        float right = 5.0F * scale;
        float top = 0.0F;
        float bottom = 16.0F * scale;
        float front = -1.0F * scale;
        float back = 0.0F;
        double uLeft = 3.0D / 16.0D;
        double uRight = 13.0D / 16.0D;
        // Keep one-pixel texture strips for the four exposed edges. The old
        // mesh only emitted front/back quads, so capes vanished when viewed
        // edge-on.
        double uLeftEdge = 2.0D / 16.0D;
        double uRightEdge = 12.0D / 16.0D;
        double vTopEdge = 1.0D / 16.0D;
        double vBottomEdge = 15.0D / 16.0D;
        Tessellator tessellator = Tessellator.instance;

        tessellator.startDrawingQuads();
        tessellator.setNormal(0.0F, 0.0F, -1.0F);
        tessellator.addVertexWithUV(left, bottom, front, uLeft, 1.0D);
        tessellator.addVertexWithUV(right, bottom, front, uRight, 1.0D);
        tessellator.addVertexWithUV(right, top, front, uRight, 0.0D);
        tessellator.addVertexWithUV(left, top, front, uLeft, 0.0D);
        tessellator.setNormal(0.0F, 0.0F, 1.0F);
        tessellator.addVertexWithUV(right, bottom, back, uLeft, 1.0D);
        tessellator.addVertexWithUV(left, bottom, back, uRight, 1.0D);
        tessellator.addVertexWithUV(left, top, back, uRight, 0.0D);
        tessellator.addVertexWithUV(right, top, back, uLeft, 0.0D);

        // Left edge, facing outward on -X.
        tessellator.setNormal(-1.0F, 0.0F, 0.0F);
        tessellator.addVertexWithUV(left, bottom, back, uLeftEdge, 1.0D);
        tessellator.addVertexWithUV(left, bottom, front, uLeft, 1.0D);
        tessellator.addVertexWithUV(left, top, front, uLeft, 0.0D);
        tessellator.addVertexWithUV(left, top, back, uLeftEdge, 0.0D);

        // Right edge, facing outward on +X.
        tessellator.setNormal(1.0F, 0.0F, 0.0F);
        tessellator.addVertexWithUV(right, bottom, front, uRight, 1.0D);
        tessellator.addVertexWithUV(right, bottom, back, uRightEdge, 1.0D);
        tessellator.addVertexWithUV(right, top, back, uRightEdge, 0.0D);
        tessellator.addVertexWithUV(right, top, front, uRight, 0.0D);

        // Top and bottom edges use one-pixel horizontal texture strips.
        tessellator.setNormal(0.0F, -1.0F, 0.0F);
        tessellator.addVertexWithUV(left, top, front, uLeft, 0.0D);
        tessellator.addVertexWithUV(right, top, front, uRight, 0.0D);
        tessellator.addVertexWithUV(right, top, back, uRight, vTopEdge);
        tessellator.addVertexWithUV(left, top, back, uLeft, vTopEdge);

        tessellator.setNormal(0.0F, 1.0F, 0.0F);
        tessellator.addVertexWithUV(left, bottom, back, uLeft, vBottomEdge);
        tessellator.addVertexWithUV(right, bottom, back, uRight, vBottomEdge);
        tessellator.addVertexWithUV(right, bottom, front, uRight, 1.0D);
        tessellator.addVertexWithUV(left, bottom, front, uLeft, 1.0D);
        tessellator.draw();
    }

    private void renderFPShield(ItemStack stack, float par1) {
        ItemRpgInvArmor armor = (ItemRpgInvArmor)stack.copy().getItem();
        Object shieldModel = null;
        ItemRpgInvArmor itemRpgInvArmor = armor;
    }

    private void renderFPSGlove(GloveRight armor, float par1) {
    }

    private void renderGloves(ItemStack stack, ModelBiped playerModel) {
        int color = ((ItemRpgInvArmor)stack.getItem()).getRenderColor();
        float red = (float)(color >> 16 & 255) / 255.0F;
        float green = (float)(color >> 8 & 255) / 255.0F;
        float blue = (float)(color & 255) / 255.0F;
        // Keep transparent atlas pixels from becoming a solid quad when a
        // preceding Specials renderer leaves alpha testing disabled.
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
        GL11.glPushMatrix();
        // Shape4 is the closed side gem.  Keep its authored quarter-turn
        // while applying the moving arm transform; a plain copy overwrites
        // that local rotation and leaves the gem as a detached slab.
        this.copyTransform(playerModel.bipedLeftArm, this.leftglove.parts,
                -1.5707964f, 1.5707964f);
        GL11.glColor4f(red, green, blue, 1.0f);
        this.leftglove.renderLeftGlove(0.0625f);
        GL11.glPopMatrix();

        GL11.glPushMatrix();
        this.copyTransform(playerModel.bipedRightArm, this.rightglove.parts,
                1.5707964f, -1.5707964f);
        GL11.glColor4f(red, green, blue, 1.0f);
        this.rightglove.renderRightGlove(0.0625f);
        GL11.glPopMatrix();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        GL11.glPopAttrib();
    }

    private void renderMantle(EntityPlayer player, ResourceLocation texture, boolean isFirstPerson) {
        this.rotation += 1.0f;
        if (this.rotation == 360.0f) {
            this.rotation = 0.0f;
        }
        this.mc.renderEngine.bindTexture(texture);
        GL11.glPushAttrib((int)1048575);
        GL11.glPushMatrix();
        GL11.glScalef((float)3.0f, (float)3.0f, (float)3.0f);
        if (isFirstPerson) {
            GL11.glTranslatef((float)-0.5f, (float)-0.5f, (float)-0.3f);
        } else {
            GL11.glTranslatef((float)-0.5f, (float)-0.65f, (float)-0.5f);
        }
        if (player == Minecraft.getMinecraft().thePlayer) {
            if (!(Minecraft.getMinecraft().currentScreen instanceof GuiScreen)) {
                GL11.glEnable((int)3042);
                GL11.glDisable((int)2896);
                GL11.glEnable((int)3553);
                GL11.glEnable((int)3008);
                GL11.glBlendFunc((int)1, (int)771);
                GL11.glColor4f((float)1.0f, (float)1.0f, (float)1.0f, (float)0.5f);
                GL11.glRotatef((float)this.rotation, (float)1.0f, (float)1.0f, (float)1.0f);
                GL11.glCallList((int)RpgInventoryMod.proxy.getSphereID(isFirstPerson));
            }
        } else {
            GL11.glEnable((int)3042);
            GL11.glBlendFunc((int)1, (int)771);
            GL11.glColor4f((float)1.0f, (float)1.0f, (float)1.0f, (float)0.5f);
            GL11.glRotatef((float)this.rotation, (float)1.0f, (float)1.0f, (float)1.0f);
            GL11.glCallList((int)RpgInventoryMod.proxy.getSphereID(isFirstPerson));
        }
        GL11.glColor4f((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        GL11.glPopMatrix();
        GL11.glPopAttrib();
    }

    private void renderNecklace(ItemStack stack, EntityPlayer player, ModelBiped playerModel) {
        ItemStack chest = player.inventory.armorItemInSlot(2);
        GL11.glPushMatrix();
        this.copyTransform(playerModel.bipedBody, this.necklace.parts);
        if (chest != null) {
            GL11.glTranslatef((float)0.0f, (float)0.0f, (float)-0.06f);
        } else {
            GL11.glTranslatef((float)0.0f, (float)0.0f, (float)0.0f);
        }
        int color = ((ItemRpgInvArmor)stack.getItem()).getRenderColor();
        GL11.glColor4f((float)(color >> 16 & 255) / 255.0F,
                (float)(color >> 8 & 255) / 255.0F,
                (float)(color & 255) / 255.0F, 1.0F);
        this.necklace.renderNecklace(0.0625f);
        GL11.glPopMatrix();
        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
    }

    private void renderShield(ItemStack stack, EntityPlayer player, PlayerRpgInventory inv, ModelBiped playerModel) {
        ItemRpgInvArmor armor = (ItemRpgInvArmor)stack.getItem();
        // Specials are rendered after several third-party layers.  Restore a
        // normal opaque depth pass so glove edges cannot leak through shields
        // when the arm moves, and never inherit another layer's polygon
        // offset.
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_POLYGON_BIT);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(true);
        GL11.glDepthFunc(GL11.GL_LEQUAL);
        GL11.glDisable(GL11.GL_POLYGON_OFFSET_FILL);
        GL11.glPushMatrix();
        for (int i = 0; i < armor.getShieldModel().parts.size(); ++i) {
            ModelRenderer part = armor.getShieldModel().parts.get(i);
            part.rotateAngleX = playerModel.bipedLeftArm.rotateAngleX;
            part.rotateAngleY = playerModel.bipedLeftArm.rotateAngleY;
            part.rotateAngleZ = playerModel.bipedLeftArm.rotateAngleZ;
            part.rotationPointX = playerModel.bipedLeftArm.rotationPointX;
            part.rotationPointY = playerModel.bipedLeftArm.rotationPointY;
            part.rotationPointZ = playerModel.bipedLeftArm.rotationPointZ;
        }
        // VanillaShield's angled cube is Shape64 (index 63).  Its authored
        // Z rotation is a child/local rotation, not an angle that can safely
        // be added to the arm's Euler Z value.  Compose that local rotation
        // with the complete arm transform so bow aim and crouching cannot
        // pull the cube away from the shield.
        if (armor.shieldClass().contains("vanilla") && armor.getShieldModel().parts.size() > 63) {
            applyVanillaShieldDetailRotation(
                    armor.getShieldModel().parts.get(63), playerModel.bipedLeftArm, 0.3665191f);
        }
        GL11.glColor4f((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        armor.getShieldModel().renderShield(0.0625f);
        GL11.glPopMatrix();
        GL11.glPopAttrib();
    }

    /** Compose a local Z rotation with ModelRenderer's Z-Y-X Euler transform. */
    private static void applyVanillaShieldDetailRotation(
            ModelRenderer detail, ModelRenderer arm, float localZ) {
        double x = arm.rotateAngleX;
        double y = arm.rotateAngleY;
        double z = arm.rotateAngleZ;
        double sx = Math.sin(x);
        double cx = Math.cos(x);
        double sy = Math.sin(y);
        double cy = Math.cos(y);
        double sz = Math.sin(z);
        double cz = Math.cos(z);
        double sd = Math.sin(localZ);
        double cd = Math.cos(localZ);

        // R = Rz(armZ) * Ry(armY) * Rx(armX) * Rz(localZ).
        double p00 = cz * cy;
        double p01 = cz * sy * sx - sz * cx;
        double p02 = cz * sy * cx + sz * sx;
        double p10 = sz * cy;
        double p11 = sz * sy * sx + cz * cx;
        double p12 = sz * sy * cx - cz * sx;
        double p20 = -sy;
        double p21 = cy * sx;
        double p22 = cy * cx;

        double m00 = p00 * cd + p01 * sd;
        double m10 = p10 * cd + p11 * sd;
        double m20 = p20 * cd + p21 * sd;
        double m21 = -p20 * sd + p21 * cd;
        double m22 = p22;
        double m11 = -p10 * sd + p11 * cd;
        double m12 = p12;
        double combinedY = Math.asin(Math.max(-1.0D, Math.min(1.0D, -m20)));
        double cosY = Math.cos(combinedY);

        detail.rotateAngleY = (float)combinedY;
        if (Math.abs(cosY) > 1.0E-6D) {
            detail.rotateAngleX = (float)Math.atan2(m21, m22);
            detail.rotateAngleZ = (float)Math.atan2(m10, m00);
        } else {
            detail.rotateAngleX = (float)Math.atan2(-m12, m11);
            detail.rotateAngleZ = 0.0f;
        }
    }

    private void copyTransform(ModelRenderer source, java.util.List<ModelRenderer> parts) {
        for (ModelRenderer part : parts) {
            part.rotateAngleX = source.rotateAngleX;
            part.rotateAngleY = source.rotateAngleY;
            part.rotateAngleZ = source.rotateAngleZ;
            part.rotationPointX = source.rotationPointX;
            part.rotationPointY = source.rotationPointY;
            part.rotationPointZ = source.rotationPointZ;
        }
    }

    /**
     * Copies an arm transform while retaining the glove side panel's local
     * Y rotation.  ModelRenderer applies rotations in Z-Y-X order, so compose
     * the matrices instead of adding Euler angles (which shears the panel as
     * the arm swings or crouches).
     */
    private void copyTransform(ModelRenderer source, java.util.List<ModelRenderer> parts,
            float outerSideY, float innerSideY) {
        this.copyTransform(source, parts);
        // Shape2/4/8 are the outside bar, gem, and body panel.  Shape11/12/13
        // are the matching inside pieces.  Each keeps the same local quarter
        // turn as its authored copy of the front panel.
        this.applyLocalYRotation(parts.get(1), source, outerSideY);
        this.applyLocalYRotation(parts.get(3), source, outerSideY);
        this.applyLocalYRotation(parts.get(7), source, outerSideY);
        this.applyLocalYRotation(parts.get(10), source, innerSideY);
        this.applyLocalYRotation(parts.get(11), source, innerSideY);
        this.applyLocalYRotation(parts.get(12), source, innerSideY);
    }

    private void applyLocalYRotation(ModelRenderer side, ModelRenderer source, float sideLocalY) {
        double x = source.rotateAngleX;
        double y = source.rotateAngleY;
        double z = source.rotateAngleZ;
        double sx = Math.sin(x);
        double cx = Math.cos(x);
        double sy = Math.sin(y);
        double cy = Math.cos(y);
        double sz = Math.sin(z);
        double cz = Math.cos(z);
        double sl = Math.sin(sideLocalY);
        double cl = Math.cos(sideLocalY);

        // A = Rz(z) * Ry(y) * Rx(x), then A * Ry(sideLocalY).
        double p00 = cz * cy;
        double p01 = cz * sy * sx - sz * cx;
        double p02 = cz * sy * cx + sz * sx;
        double p10 = sz * cy;
        double p11 = sz * sy * sx + cz * cx;
        double p12 = sz * sy * cx - cz * sx;
        double p20 = -sy;
        double p21 = cy * sx;
        double p22 = cy * cx;
        double m00 = p00 * cl - p02 * sl;
        double m01 = p01;
        double m02 = p00 * sl + p02 * cl;
        double m10 = p10 * cl - p12 * sl;
        double m11 = p11;
        double m12 = p10 * sl + p12 * cl;
        double m20 = p20 * cl - p22 * sl;
        double m21 = p21;
        double m22 = p20 * sl + p22 * cl;
        double combinedY = Math.asin(Math.max(-1.0D, Math.min(1.0D, -m20)));
        double cosY = Math.cos(combinedY);

        side.rotateAngleY = (float)combinedY;
        if (Math.abs(cosY) > 1.0E-6D) {
            side.rotateAngleX = (float)Math.atan2(m21, m22);
            side.rotateAngleZ = (float)Math.atan2(m10, m00);
        } else {
            side.rotateAngleX = (float)Math.atan2(-m12, m11);
            side.rotateAngleZ = 0.0f;
        }
    }

    private void setupViewBobbing(float par1) {
        if (this.mc.renderViewEntity instanceof EntityPlayer) {
            EntityPlayer entityplayer = (EntityPlayer)this.mc.renderViewEntity;
            float f1 = entityplayer.distanceWalkedModified - entityplayer.prevDistanceWalkedModified;
            float f2 = -(entityplayer.distanceWalkedModified + f1 * par1);
            float f3 = entityplayer.prevCameraYaw + (entityplayer.cameraYaw - entityplayer.prevCameraYaw) * par1;
            GL11.glTranslatef((float)(-MathHelper.cos((float)(f2 * (float)Math.PI)) * f3 * 0.3f), (float)(-Math.abs(MathHelper.cos((float)(f2 * (float)Math.PI)) * f3)), (float)0.0f);
        }
    }

    private void hurtCameraEffect(float par1) {
        float f2;
        EntityLivingBase entitylivingbase = this.mc.renderViewEntity;
        float f1 = (float)entitylivingbase.hurtTime - par1;
        if (entitylivingbase.getHealth() <= 0.0f) {
            f2 = (float)entitylivingbase.deathTime + par1;
            GL11.glRotatef((float)(40.0f - 8000.0f / (f2 + 200.0f)), (float)0.0f, (float)0.0f, (float)1.0f);
        }
        if (f1 >= 0.0f) {
            f1 /= (float)entitylivingbase.maxHurtTime;
            f1 = MathHelper.sin((float)(f1 * f1 * f1 * f1 * (float)Math.PI));
            f2 = entitylivingbase.attackedAtYaw;
            GL11.glRotatef((float)(-f2), (float)0.0f, (float)1.0f, (float)0.0f);
            GL11.glRotatef((float)(-f1 * 14.0f), (float)0.0f, (float)0.0f, (float)1.0f);
            GL11.glRotatef((float)f2, (float)0.0f, (float)1.0f, (float)0.0f);
        }
    }
}
