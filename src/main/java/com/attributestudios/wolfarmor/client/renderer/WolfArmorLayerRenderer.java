package com.attributestudios.wolfarmor.client.renderer;

import com.attributestudios.wolfarmor.WolfArmorMod;
import com.voidsrift.riftflux.client.GlTextureStateCompat;
import com.attributestudios.wolfarmor.client.model.ModelWolfArmor;
import com.attributestudios.wolfarmor.client.model.ModelWolfBackpack;
import com.attributestudios.wolfarmor.entity.passive.WolfArmorCarrier;
import com.attributestudios.wolfarmor.item.ItemWolfArmor;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

@SideOnly(Side.CLIENT)
public final class WolfArmorLayerRenderer {
    private static final ModelWolfArmor[] ARMOR_MODELS = {
            new ModelWolfArmor(0.2F),
            new ModelWolfArmor(0.1F)
    };
    private static final ModelWolfBackpack BACKPACK_MODEL = new ModelWolfBackpack(0.0F);
    private static final ResourceLocation BACKPACK_TEXTURE =
            new ResourceLocation(WolfArmorMod.MOD_ID, "textures/models/wolf_pack.png");
    private static final ResourceLocation GLINT_TEXTURE =
            new ResourceLocation("textures/misc/enchanted_item_glint.png");
    private static final Map<String, ResourceLocation> ARMOR_TEXTURES =
            new HashMap<String, ResourceLocation>();

    private WolfArmorLayerRenderer() {
    }

    public static void render(
            EntityWolf wolf,
            float limbSwing,
            float limbSwingAmount,
            float partialTicks,
            float ageInTicks,
            float netHeadYaw,
            float headPitch,
            float scale
    ) {
        if (!(wolf instanceof WolfArmorCarrier)) {
            return;
        }
        WolfArmorCarrier carrier = (WolfArmorCarrier) wolf;

        int previousActiveTexture = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        int previousClientActiveTexture = GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE);
        int previousActiveTextureBinding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int previousMatrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        int previousDefaultTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        GL11.glMatrixMode(GL11.GL_TEXTURE);
        GL11.glPushMatrix();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        try {
            if (WolfArmorMod.getConfiguration().getIsWolfArmorRenderEnabled()) {
                renderArmor(wolf, carrier.wolfarmor$getArmor(), limbSwing, limbSwingAmount,
                        partialTicks, ageInTicks, netHeadYaw, headPitch, scale);
            }
            if (WolfArmorMod.getConfiguration().getIsWolfChestRenderEnabled() && carrier.wolfarmor$hasChest()) {
                renderBackpack(wolf, carrier, limbSwing, limbSwingAmount, partialTicks,
                        ageInTicks, netHeadYaw, headPitch, scale);
            }
        } finally {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPopMatrix();
            GL11.glMatrixMode(GL11.GL_TEXTURE);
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

    private static void renderArmor(
            EntityWolf wolf,
            ItemStack stack,
            float limbSwing,
            float limbSwingAmount,
            float partialTicks,
            float ageInTicks,
            float netHeadYaw,
            float headPitch,
            float scale
    ) {
        if (stack == null || !(stack.getItem() instanceof ItemWolfArmor)) {
            return;
        }
        ItemWolfArmor item = (ItemWolfArmor) stack.getItem();
        for (int layer = 0; layer < ARMOR_MODELS.length; ++layer) {
            ModelWolfArmor model = ARMOR_MODELS[layer];
            setupModel(wolf, model, partialTicks);
            model.setLivingAnimations(wolf, limbSwing, limbSwingAmount, partialTicks);

            bind(getArmorTexture(item, layer, null));
            int color = item.getColor(stack);
            if (color == -1) {
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            } else {
                GL11.glColor4f(
                        (float) (color >> 16 & 255) / 255.0F,
                        (float) (color >> 8 & 255) / 255.0F,
                        (float) (color & 255) / 255.0F,
                        1.0F
                );
            }
            renderModel(model, wolf, limbSwing, limbSwingAmount, ageInTicks,
                    netHeadYaw, headPitch, scale);

            if (item.getHasOverlay(stack)) {
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                bind(getArmorTexture(item, layer, "overlay"));
                renderModel(model, wolf, limbSwing, limbSwingAmount, ageInTicks,
                        netHeadYaw, headPitch, scale);
            }
            if (stack.hasEffect(layer)) {
                renderGlint(wolf, model, limbSwing, limbSwingAmount, partialTicks,
                        ageInTicks, netHeadYaw, headPitch, scale);
            }
        }
    }

    private static void renderBackpack(
            EntityWolf wolf,
            WolfArmorCarrier carrier,
            float limbSwing,
            float limbSwingAmount,
            float partialTicks,
            float ageInTicks,
            float netHeadYaw,
            float headPitch,
            float scale
    ) {
        BACKPACK_MODEL.setVisiblePouches(
                com.voidsrift.riftflux.wolfarmor.WolfStorageItemMatcher.isAllowed(
                        carrier.wolfarmor$getInventory().getStackInSlot(1)
                ),
                com.voidsrift.riftflux.wolfarmor.WolfStorageItemMatcher.isAllowed(
                        carrier.wolfarmor$getInventory().getStackInSlot(2)
                )
        );
        setupModel(wolf, BACKPACK_MODEL, partialTicks);
        BACKPACK_MODEL.setLivingAnimations(wolf, limbSwing, limbSwingAmount, partialTicks);
        bind(BACKPACK_TEXTURE);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        renderModel(BACKPACK_MODEL, wolf, limbSwing, limbSwingAmount, ageInTicks,
                netHeadYaw, headPitch, scale);
    }

    private static void setupModel(EntityWolf wolf, ModelBase model, float partialTicks) {
        model.onGround = wolf.getSwingProgress(partialTicks);
        model.isRiding = wolf.isRiding();
        model.isChild = wolf.isChild();
    }

    private static void renderModel(
            ModelBase model,
            EntityWolf wolf,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch,
            float scale
    ) {
        if (!wolf.isInvisible()) {
            model.render(wolf, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
            return;
        }
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDepthMask(false);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.15F);
        model.render(wolf, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
        GL11.glDepthMask(true);
        GL11.glDisable(GL11.GL_BLEND);
    }

    private static ResourceLocation getArmorTexture(ItemWolfArmor armor, int layer, String type) {
        String material = armor.getMaterial().getName();
        String path = WolfArmorMod.MOD_ID + ":textures/models/armor/wolf_" + material + "_" + layer
                + (type == null ? "" : "_" + type) + ".png";
        ResourceLocation resource = ARMOR_TEXTURES.get(path);
        if (resource == null) {
            resource = new ResourceLocation(path);
            ARMOR_TEXTURES.put(path, resource);
        }
        return resource;
    }

    private static void renderGlint(
            Entity entity,
            ModelBase model,
            float limbSwing,
            float limbSwingAmount,
            float partialTicks,
            float ageInTicks,
            float netHeadYaw,
            float headPitch,
            float scale
    ) {
        bind(GLINT_TEXTURE);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDepthFunc(GL11.GL_EQUAL);
        GL11.glDepthMask(false);
        GL11.glDisable(GL11.GL_LIGHTING);
        float offset = (float) entity.ticksExisted + partialTicks;
        for (int pass = 0; pass < 2; ++pass) {
            GL11.glBlendFunc(GL11.GL_SRC_COLOR, GL11.GL_ONE);
            GL11.glColor4f(0.38F, 0.19F, 0.608F, 1.0F);
            GL11.glMatrixMode(GL11.GL_TEXTURE);
            GL11.glLoadIdentity();
            GL11.glScalef(1.0F / 3.0F, 1.0F / 3.0F, 1.0F / 3.0F);
            GL11.glRotatef(30.0F - (float) pass * 60.0F, 0.0F, 0.0F, 1.0F);
            GL11.glTranslatef(0.0F, offset * (0.001F + (float) pass * 0.003F) * 20.0F, 0.0F);
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            model.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
        }
        GL11.glMatrixMode(GL11.GL_TEXTURE);
        GL11.glLoadIdentity();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glDepthMask(true);
        GL11.glDepthFunc(GL11.GL_LEQUAL);
        GL11.glDisable(GL11.GL_BLEND);
    }

    private static void bind(ResourceLocation texture) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
    }
}
