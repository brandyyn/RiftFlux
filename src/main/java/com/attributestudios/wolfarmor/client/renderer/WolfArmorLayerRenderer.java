package com.attributestudios.wolfarmor.client.renderer;

import com.attributestudios.wolfarmor.WolfArmorMod;
import com.voidsrift.riftflux.client.GlTextureStateCompat;
import com.attributestudios.wolfarmor.client.model.ModelWolfArmor;
import com.attributestudios.wolfarmor.client.model.ModelWolfBackpack;
import com.attributestudios.wolfarmor.client.model.ModelHolyDogArmor;
import com.attributestudios.wolfarmor.client.model.ModelQuetzalDogArmor;
import com.attributestudios.wolfarmor.client.model.ModelRaijinDogArmor;
import com.attributestudios.wolfarmor.entity.passive.WolfArmorCarrier;
import com.attributestudios.wolfarmor.item.ItemWolfArmor;
import com.attributestudios.wolfarmor.item.ItemWolfArmor.WolfArmorMaterial;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public final class WolfArmorLayerRenderer {
    private static final ModelWolfArmor[] ARMOR_MODELS = {
            new ModelWolfArmor(0.2F),
            new ModelWolfArmor(0.1F)
    };
    private static final ModelWolfBackpack BACKPACK_MODEL = new ModelWolfBackpack(0.0F);
    private static final ModelBase[] ARMORED_DOGGO_MODELS = {
            new ModelRaijinDogArmor(),
            new ModelHolyDogArmor(),
            new ModelQuetzalDogArmor()
    };
    private static final String[] ARMORED_DOGGO_NAMES = {
            "raijin_dog_armor",
            "holy_dog_armor",
            "quetzal_dog_armor"
    };
    private static final String[] CRACK_SUFFIXES = {"", "_low", "_medium", "_high"};
    private static final ResourceLocation[][] ARMORED_DOGGO_TEXTURES =
            createArmoredDoggoTextures(false);
    private static final ResourceLocation[][] ARMORED_DOGGO_OVERLAYS =
            createArmoredDoggoTextures(true);
    private static final ResourceLocation BACKPACK_TEXTURE =
            new ResourceLocation(WolfArmorMod.MOD_ID, "textures/models/wolf_pack.png");
    private static final ResourceLocation GLINT_TEXTURE =
            new ResourceLocation("textures/misc/enchanted_item_glint.png");
    private static final ResourceLocation[][][] ARMOR_TEXTURES = createLegacyArmorTextures();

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
        ItemStack armor = WolfArmorMod.getConfiguration().getIsWolfArmorRenderEnabled()
                ? carrier.wolfarmor$getArmor() : null;
        boolean backpack = WolfArmorMod.getConfiguration().getIsWolfChestRenderEnabled()
                && carrier.wolfarmor$hasChest();
        if (armor == null && !backpack) {
            return;
        }

        int previousActiveTexture = GlTextureStateCompat.activeTexture();
        int previousClientActiveTexture = GlTextureStateCompat.clientActiveTexture();
        int previousDefaultTexture = GlTextureStateCompat.bindingForUnit(OpenGlHelper.defaultTexUnit);
        // This hook runs inside RendererLivingEntity's model-view draw. Save only state owned by these layers;
        // querying GL_MATRIX_MODE is invalid on the core-profile path used by Angelica.
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT
                | GL11.GL_LIGHTING_BIT | GL11.GL_CURRENT_BIT);
        GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
        GlTextureStateCompat.activateClient(OpenGlHelper.defaultTexUnit);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        try {
            if (armor != null) {
                renderArmor(wolf, armor, carrier.wolfarmor$getArmorColor(), limbSwing, limbSwingAmount,
                        partialTicks, ageInTicks, netHeadYaw, headPitch, scale);
            }
            if (backpack) {
                renderBackpack(wolf, carrier, limbSwing, limbSwingAmount, partialTicks,
                        ageInTicks, netHeadYaw, headPitch, scale);
            }
        } finally {
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPopMatrix();
            GL11.glPopAttrib();
            GlTextureStateCompat.activate(OpenGlHelper.defaultTexUnit);
            GlTextureStateCompat.bind(previousDefaultTexture);
            GlTextureStateCompat.activate(previousActiveTexture);
            GlTextureStateCompat.activateClient(previousClientActiveTexture);
        }
    }

    private static void renderArmor(
            EntityWolf wolf,
            ItemStack stack,
            int color,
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
        if (item.getMaterial().hasArmoredDoggoModel()) {
            renderArmoredDoggo(wolf, stack, item, color, limbSwing, limbSwingAmount,
                    partialTicks, ageInTicks, netHeadYaw, headPitch, scale);
            return;
        }
        for (int layer = 0; layer < ARMOR_MODELS.length; ++layer) {
            ModelWolfArmor model = ARMOR_MODELS[layer];
            setupModel(wolf, model, partialTicks);
            model.setLivingAnimations(wolf, limbSwing, limbSwingAmount, partialTicks);

            bind(ARMOR_TEXTURES[item.getMaterial().ordinal()][layer][0]);
            setModelColor(wolf, color);
            renderModel(model, wolf, limbSwing, limbSwingAmount, ageInTicks,
                    netHeadYaw, headPitch, scale);

            if (item.getMaterial().getHasOverlay() || color != -1) {
                setModelColor(wolf, 0xFFFFFF);
                bind(ARMOR_TEXTURES[item.getMaterial().ordinal()][layer][1]);
                renderModel(model, wolf, limbSwing, limbSwingAmount, ageInTicks,
                        netHeadYaw, headPitch, scale);
            }
            if (stack.hasEffect(layer)) {
                renderGlint(wolf, model, limbSwing, limbSwingAmount, partialTicks,
                        ageInTicks, netHeadYaw, headPitch, scale);
            }
        }
    }

    private static void renderArmoredDoggo(
            EntityWolf wolf,
            ItemStack stack,
            ItemWolfArmor item,
            int color,
            float limbSwing,
            float limbSwingAmount,
            float partialTicks,
            float ageInTicks,
            float netHeadYaw,
            float headPitch,
            float scale
    ) {
        int modelIndex = item.getMaterial().getArmoredDoggoModelIndex();
        ModelBase model = ARMORED_DOGGO_MODELS[modelIndex];
        setupModel(wolf, model, partialTicks);
        model.setLivingAnimations(wolf, limbSwing, limbSwingAmount, partialTicks);

        int crack = getCrackLevel(stack);
        bind(ARMORED_DOGGO_TEXTURES[modelIndex][crack]);
        // The reference uses entityTranslucent for both layers, including the flat wings and feathers.
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        setModelColor(wolf, 0xFFFFFF);
        renderModel(model, wolf, limbSwing, limbSwingAmount, ageInTicks,
                netHeadYaw, headPitch, scale);

        bind(ARMORED_DOGGO_OVERLAYS[modelIndex][crack]);
        setModelColor(wolf, color);
        renderModel(model, wolf, limbSwing, limbSwingAmount, ageInTicks,
                netHeadYaw, headPitch, scale);

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

        if (stack.hasEffect(0)) {
            renderGlint(wolf, model, limbSwing, limbSwingAmount, partialTicks,
                    ageInTicks, netHeadYaw, headPitch, scale);
        }
    }

    private static int getCrackLevel(ItemStack stack) {
        if (!stack.isItemDamaged() || stack.getMaxDamage() <= 0) {
            return 0;
        }
        // Minecraft 1.21 Crackiness.WOLF_ARMOR thresholds; these differ from iron golem cracks.
        float remaining = (float) (stack.getMaxDamage() - stack.getItemDamage()) / (float) stack.getMaxDamage();
        if (remaining < 0.32F) {
            return 3;
        }
        if (remaining < 0.69F) {
            return 2;
        }
        return remaining < 0.95F ? 1 : 0;
    }

    private static ResourceLocation[][] createArmoredDoggoTextures(boolean overlay) {
        ResourceLocation[][] textures =
                new ResourceLocation[ARMORED_DOGGO_NAMES.length][CRACK_SUFFIXES.length];
        for (int model = 0; model < ARMORED_DOGGO_NAMES.length; ++model) {
            for (int crack = 0; crack < CRACK_SUFFIXES.length; ++crack) {
                textures[model][crack] = new ResourceLocation(
                        WolfArmorMod.MOD_ID,
                        "textures/models/armor/" + ARMORED_DOGGO_NAMES[model]
                                + CRACK_SUFFIXES[crack] + (overlay ? "_overlay" : "") + ".png"
                );
            }
        }
        return textures;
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
        BACKPACK_MODEL.setVisiblePouches(carrier.wolfarmor$hasPouch(0), carrier.wolfarmor$hasPouch(1));
        setupModel(wolf, BACKPACK_MODEL, partialTicks);
        BACKPACK_MODEL.setLivingAnimations(wolf, limbSwing, limbSwingAmount, partialTicks);
        bind(BACKPACK_TEXTURE);
        setModelColor(wolf, 0xFFFFFF);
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
        // The owning layer already selected its RGB and visibility alpha. Do not erase dye here.
        model.render(wolf, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
        GL11.glDepthMask(true);
        GL11.glDisable(GL11.GL_BLEND);
    }

    private static void setModelColor(EntityWolf wolf, int color) {
        GL11.glColor4f((color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F,
                (color & 255) / 255.0F, wolf.isInvisible() ? 0.15F : 1.0F);
    }

    private static ResourceLocation[][][] createLegacyArmorTextures() {
        WolfArmorMaterial[] materials = WolfArmorMaterial.values();
        ResourceLocation[][][] textures = new ResourceLocation[materials.length][2][2];
        for (WolfArmorMaterial material : materials) {
            if (material.hasArmoredDoggoModel()) continue;
            for (int layer = 0; layer < 2; ++layer) {
                for (int overlay = 0; overlay < 2; ++overlay) {
                    textures[material.ordinal()][layer][overlay] = new ResourceLocation(WolfArmorMod.MOD_ID,
                            "textures/models/armor/wolf_" + material.getName() + "_" + layer
                                    + (overlay == 0 ? "" : "_overlay") + ".png");
                }
            }
        }
        return textures;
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
        // Only the glint owns texture-matrix changes; ordinary armour must do no texture-stack work.
        GL11.glMatrixMode(GL11.GL_TEXTURE);
        GL11.glPushMatrix();
        try {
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
        } finally {
            GL11.glMatrixMode(GL11.GL_TEXTURE);
            GL11.glPopMatrix();
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glEnable(GL11.GL_LIGHTING);
            GL11.glDepthMask(true);
            GL11.glDepthFunc(GL11.GL_LEQUAL);
            GL11.glDisable(GL11.GL_BLEND);
        }
    }

    private static void bind(ResourceLocation texture) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
    }
}
