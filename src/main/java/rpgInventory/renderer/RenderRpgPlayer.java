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
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderPlayerEvent;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import com.voidsrift.riftflux.client.GlTextureStateCompat;
import com.voidsrift.riftflux.compat.BackhandCompat;
import rpgInventory.RpgInventoryMod;
import rpgInventory.gui.rpginv.PlayerRpgInventory;
import rpgInventory.item.armor.ItemRpgInvArmor;
import com.voidsrift.riftflux.vortex.hexxitgear.item.ItemHexxitCape;
import addonMasters.RpgMastersAddon;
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

    @SubscribeEvent
    public void playerPreRendering(RenderPlayerEvent.Pre evt) {
        PlayerRpgInventory inventory = PlayerRpgInventory.get(evt.entityPlayer);
        ItemStack cloak = inventory == null ? null : inventory.getCloak();
        if (ModConfig.rpgInventoryEnableInvisibilityCloak
                && cloak != null && cloak.getItem() == RpgInventoryMod.cloakI) {
            evt.setCanceled(true);
            return;
        }

        int brightness = evt.entityPlayer.getBrightnessForRender(evt.partialRenderTick);
        int lightX = brightness & 65535;
        int lightY = brightness >>> 16;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lightX, lightY);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(true);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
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
    public void PlayerRenderPreview(RenderPlayerEvent.Specials.Pre evt) {
        // Render inventory accessories before vanilla item layers can change
        // the card's lighting state. This is the same state used for the
        // player model itself.
        if (this.isInventoryPreview()) {
            this.renderAccessories(evt.entityPlayer, evt.renderer.modelBipedMain,
                    evt.partialRenderTick);
        }
    }

    @SubscribeEvent
    public void PlayerRender(RenderPlayerEvent.Specials.Post evt) {
        // Keep world rendering at its original post-specials position, but do
        // not render the inventory preview a second time.
        if (this.isInventoryPreview()) {
            return;
        }
        this.renderAccessories(evt.entityPlayer, evt.renderer.modelBipedMain,
                evt.partialRenderTick);
    }

    private void renderAccessories(EntityPlayer player, ModelBiped playerModel,
            float partialRenderTick) {
        PlayerRpgInventory inventory = PlayerRpgInventory.get(player);
        if (inventory == null) {
            return;
        }
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int previousClientActiveTexture = GlTextureStateCompat.clientActiveTexture();
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT
                | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_TEXTURE_BIT | GL11.GL_CURRENT_BIT);
        try {
            ItemStack gloves = inventory.getGloves();
            ItemStack necklace = inventory.getNecklace();
            ItemStack shield = inventory.getShield();
            if (gloves != null && gloves.getItem() instanceof ItemRpgInvArmor) {
                this.mc.renderEngine.bindTexture(((ItemRpgInvArmor)gloves.getItem()).getTexture());
                this.renderGloves(gloves, playerModel);
            }
            if (necklace != null && necklace.getItem() instanceof ItemRpgInvArmor) {
                this.mc.renderEngine.bindTexture(((ItemRpgInvArmor)necklace.getItem()).getTexture());
                this.renderNecklace(necklace, player, playerModel);
            }
            if (shield != null && shield.getItem() instanceof ItemRpgInvArmor) {
                this.mc.renderEngine.bindTexture(((ItemRpgInvArmor)shield.getItem()).getTexture());
                this.renderShield(shield, player, inventory, playerModel, partialRenderTick);
            }
        } finally {
            GL11.glPopAttrib();
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousDefaultTexture);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousActiveTextureBinding);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
        }
    }

    private void rendercape(EntityPlayer player, ItemStack cloak, float partialTick, ModelBiped playerModel) {
        if (cloak != null && cloak.getItem() != null) {
            int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
            int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
            int previousClientActiveTexture = GlTextureStateCompat.clientActiveTexture();
            int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
            int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
            GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPushMatrix();
            try {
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
            } finally {
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                GL11.glMatrixMode(GL11.GL_MODELVIEW);
                GL11.glPopMatrix();
                GL11.glPopAttrib();
                GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
                GlTextureStateCompat.restore(previousDefaultTexture);
                GlTextureStateCompat.activate(previousActiveTexture);
                GlTextureStateCompat.restore(previousActiveTextureBinding);
                GlTextureStateCompat.activateClient(previousClientActiveTexture);
                GL11.glMatrixMode(previousMatrixMode);
            }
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

    private void renderGloves(ItemStack stack, ModelBiped playerModel) {
        int color = ((ItemRpgInvArmor)stack.getItem()).getRenderColor();
        float red = (float)(color >> 16 & 255) / 255.0F;
        float green = (float)(color >> 8 & 255) / 255.0F;
        float blue = (float)(color & 255) / 255.0F;
        GL11.glPushMatrix();
        try {
            this.copyTransform(playerModel.bipedLeftArm, this.leftglove.parts);
            GL11.glColor4f(red, green, blue, 1.0f);
            this.leftglove.renderLeftGlove(0.0625f);
        } finally {
            GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
            GL11.glPopMatrix();
        }

        GL11.glPushMatrix();
        try {
            this.copyTransform(playerModel.bipedRightArm, this.rightglove.parts);
            GL11.glColor4f(red, green, blue, 1.0f);
            this.rightglove.renderRightGlove(0.0625f);
        } finally {
            GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
            GL11.glPopMatrix();
        }
    }

    private void renderMantle(EntityPlayer player, ResourceLocation texture, boolean isFirstPerson) {
        this.rotation += 1.0f;
        if (this.rotation == 360.0f) {
            this.rotation = 0.0f;
        }
        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int previousClientActiveTexture = GlTextureStateCompat.clientActiveTexture();
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glPushAttrib((int)1048575);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        try {
            this.mc.renderEngine.bindTexture(texture);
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
        } finally {
            GL11.glColor4f((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.restore(previousDefaultTexture);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.restore(previousActiveTextureBinding);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
            GL11.glMatrixMode(previousMatrixMode);
        }
    }

    private void renderNecklace(ItemStack stack, EntityPlayer player, ModelBiped playerModel) {
        ItemStack chest = player.inventory.armorItemInSlot(2);
        GL11.glPushMatrix();
        try {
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
        } finally {
            GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
            GL11.glPopMatrix();
        }
    }

    private void renderShield(ItemStack stack, EntityPlayer player, PlayerRpgInventory inv,
            ModelBiped playerModel, float partialRenderTick) {
        ItemRpgInvArmor armor = (ItemRpgInvArmor)stack.getItem();
        // Specials are rendered after several third-party layers.  Restore a
        // normal opaque depth pass so glove edges cannot leak through shields
        // when the arm moves, and never inherit another layer's polygon
        // offset.
        boolean inventoryPreview = isInventoryPreview();
        float previousBrightnessX = OpenGlHelper.lastBrightnessX;
        float previousBrightnessY = OpenGlHelper.lastBrightnessY;
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushMatrix();
        try {
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glDepthMask(true);
            GL11.glDepthFunc(GL11.GL_LEQUAL);
            GL11.glDisable(GL11.GL_POLYGON_OFFSET_FILL);
            if (inventoryPreview) {
                // Match the state used by the player model.  Specials.Post runs
                // after item layers, and those layers may leave lighting,
                // normalization, alpha, or lightmap state changed.
                GL11.glEnable(GL11.GL_LIGHTING);
                GL11.glEnable(GL11.GL_LIGHT0);
                GL11.glEnable(GL11.GL_LIGHT1);
                GL11.glEnable(GL11.GL_COLOR_MATERIAL);
                GL11.glColorMaterial(GL11.GL_FRONT_AND_BACK, GL11.GL_AMBIENT_AND_DIFFUSE);
                GL11.glEnable(GL12.GL_RESCALE_NORMAL);
                GL11.glDisable(GL11.GL_BLEND);
                GL11.glEnable(GL11.GL_ALPHA_TEST);
                GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
                GL11.glEnable(GL11.GL_TEXTURE_2D);
                // Texture env stays at the default MODULATE; setting it here is an uncaptured
                // state change that would keep Angelica from batching the player model.
                int brightness = player.getBrightnessForRender(partialRenderTick);
                OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit,
                        brightness & 65535, brightness >>> 16);
            }
            // The Rogue Dagger has a real item renderer (RenderDagger) for
            // the main hand.  Rendering its RPGInventory shield model here
            // bypasses those rotations, scale, and texture selection, which
            // makes the second-hand copy look unrelated.  When Backhand also
            // has a dagger, put this RPGInventory copy on the right arm so
            // the two daggers occupy the two physical hands instead of
            // stacking on the left arm.
            if (stack.getItem() == RpgMastersAddon.daggers) {
                GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
                ItemStack backhandStack = BackhandCompat.getOffhandItem(player);
                if (backhandStack != null
                        && backhandStack.getItem() == RpgMastersAddon.daggers) {
                    this.renderRogueDaggerMainhand(stack, player, playerModel);
                } else {
                    this.renderRogueDaggerOffhand(stack, player, playerModel);
                }
                return;
            }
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
        } finally {
            GL11.glColor4f((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            GL11.glMatrixMode(previousMatrixMode);
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            OpenGlHelper.setLightmapTextureCoords(
                    OpenGlHelper.lightmapTexUnit,
                    previousBrightnessX,
                    previousBrightnessY
            );
            GL11.glMatrixMode(previousMatrixMode);
        }
    }

    /** Render the shield-slot dagger using vanilla's third-person right-arm path. */
    private void renderRogueDaggerMainhand(ItemStack stack, EntityPlayer player,
            ModelBiped playerModel) {
        ModelRenderer rightArm = playerModel.bipedRightArm;
        int previousFrontFace = GL11.glGetInteger(GL11.GL_FRONT_FACE);
        GL11.glPushMatrix();
        try {
            rightArm.postRender(0.0625f);
            GL11.glTranslatef(-0.0625f, 0.4375f, 0.0625f);
            // RenderPlayer's non-full-3D item branch. RenderDagger uses this
            // same EQUIPPED path, so the shield-slot copy matches main hand.
            GL11.glTranslatef(0.25f, 0.1875f, -0.1875f);
            GL11.glScalef(0.375f, 0.375f, 0.375f);
            GL11.glRotatef(60.0f, 0.0f, 0.0f, 1.0f);
            GL11.glRotatef(-90.0f, 1.0f, 0.0f, 0.0f);
            GL11.glRotatef(20.0f, 0.0f, 0.0f, 1.0f);
            GL11.glFrontFace(GL11.GL_CCW);
            this.mc.entityRenderer.itemRenderer.renderItem(player, stack, 0);
        } finally {
            GL11.glFrontFace(previousFrontFace);
            GL11.glPopMatrix();
        }
    }

    /** Render a Rogue Dagger through the vanilla/Forge offhand item path. */
    private void renderRogueDaggerOffhand(ItemStack stack, EntityPlayer player,
            ModelBiped playerModel) {
        ModelRenderer leftArm = playerModel.bipedLeftArm;
        GL11.glPushMatrix();
        try {
            // This is BackhandRenderHelper's third-person offhand transform:
            // attach to the complete left-arm pose, mirror around its pivot,
            // then invoke ItemRenderer so RenderDagger receives EQUIPPED.
            leftArm.postRender(0.0625f);
            GL11.glTranslatef(
                    -leftArm.rotationPointX * 0.0625f,
                    -leftArm.rotationPointY * 0.0625f,
                    -leftArm.rotationPointZ * 0.0625f);
            GL11.glScalef(-1.0f, 1.0f, 1.0f);
            GL11.glTranslatef(
                    -leftArm.rotationPointX * 0.0625f,
                    leftArm.rotationPointY * 0.0625f,
                    -leftArm.rotationPointZ * 0.0625f);
            GL11.glTranslatef(-0.0625f, 0.4375f, 0.0625f);
            // Backhand applies the normal third-person item transform after
            // attaching the mirrored arm. Without it, RenderDagger receives
            // EQUIPPED with no vanilla item transform and cannot match the
            // main-hand appearance.
            GL11.glTranslatef(0.25f, 0.1875f, -0.1875f);
            GL11.glScalef(0.375f, 0.375f, 0.375f);
            GL11.glRotatef(60.0f, 0.0f, 0.0f, 1.0f);
            GL11.glRotatef(-90.0f, 1.0f, 0.0f, 0.0f);
            GL11.glRotatef(20.0f, 0.0f, 0.0f, 1.0f);
            GL11.glFrontFace(GL11.GL_CW);
            this.mc.entityRenderer.itemRenderer.renderItem(player, stack, 0);
        } finally {
            GL11.glFrontFace(GL11.GL_CCW);
            GL11.glPopMatrix();
        }
    }

    private boolean isInventoryPreview() {
        return this.mc.currentScreen != null
                && Math.abs(RenderManager.instance.playerViewY - 180.0F) < 0.01F;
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
