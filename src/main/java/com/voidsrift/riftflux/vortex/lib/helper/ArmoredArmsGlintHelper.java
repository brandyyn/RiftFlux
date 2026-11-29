package com.voidsrift.riftflux.vortex.lib.helper;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;


public final class ArmoredArmsGlintHelper {
    private static boolean armorGlintPass;
    private static ItemStack currentArmorStack;

    private ArmoredArmsGlintHelper() {}

    /** Render-thread scratch for {@link EnchantHelper#fillGlintColor}. */
    private static final float[] CHANNEL_SCRATCH = new float[3];

    /**
     * One colour channel (0-2 RGB, 3 alpha) for a held-item glint, or {@code original} when the stack
     * has no visible custom glint. Per-channel so mixins can use allocation-free {@code @ModifyArg}
     * instead of {@code @ModifyArgs}, which boxes every argument on every draw.
     */
    public static float itemGlintChannel(ItemStack itemStack, int channel, float original) {
        return glintChannel(itemStack, channel, original, com.voidsrift.riftflux.ModConfig.translucentItemRuneGlint);
    }

    /** Chest-armour glint channel; this path always used the opaque rune colours. */
    public static float chestArmorGlintChannel(int channel, float original) {
        return glintChannel(getArmorStackForGlint(), channel, original, false);
    }

    private static float glintChannel(ItemStack itemStack, int channel, float original, boolean translucentRunes) {
        if (!EnchantHelper.hasCustomGlint(itemStack) || isNullGlint(itemStack)) {
            return original;
        }
        if (channel == 3) {
            return 1.0F;
        }
        int rune = itemStack.getTagCompound().getInteger(EnchantHelper.CUSTOM_GLINT_TAG);
        if (translucentRunes) {
            return com.voidsrift.riftflux.vortex.client.TranslucentItemGlint.colorComponent(rune, channel);
        }
        EnchantHelper.fillGlintColor(rune, CHANNEL_SCRATCH);
        return CHANNEL_SCRATCH[channel];
    }

    public static void applyArmorModelGlintColorIfActive() {
        if (armorGlintPass) {
            applyArmorModelGlintColor();
        }
    }

    public static boolean hasVisibleEffect(ItemStack itemStack, int pass) {
        return itemStack != null && !isNullGlint(itemStack) && itemStack.hasEffect(pass);
    }

    /** Called by the Armored Arms model-manager mixin with the armor stack it is about to render (null falls back to the live chestplate). */
    public static ItemStack setCurrentArmorStack(ItemStack armorStack) {
        currentArmorStack = armorStack != null ? armorStack : getChestArmor();
        return currentArmorStack;
    }


    public static void beginArmorGlintPass() {
        armorGlintPass = true;
    }

    public static void endArmorGlintPass() {
        armorGlintPass = false;
        currentArmorStack = null;
    }

    public static boolean hasVisibleCustomGlint(ItemStack itemStack) {
        return EnchantHelper.hasCustomGlint(itemStack)
                && itemStack.getTagCompound().getInteger(EnchantHelper.CUSTOM_GLINT_TAG) != 16;
    }

    public static boolean isNullGlint(ItemStack itemStack) {
        return EnchantHelper.hasCustomGlint(itemStack)
                && itemStack.getTagCompound().getInteger(EnchantHelper.CUSTOM_GLINT_TAG) == 16;
    }

    private static ItemStack getChestArmor() {
        Minecraft mc = Minecraft.getMinecraft();
        return mc.thePlayer == null ? null : mc.thePlayer.getCurrentArmor(2);
    }

    private static ItemStack getArmorStackForGlint() {
        ItemStack liveChest = getChestArmor();
        if (EnchantHelper.hasCustomGlint(liveChest)) {
            return liveChest;
        }
        return currentArmorStack != null ? currentArmorStack : liveChest;
    }

    public static void applyArmorModelGlintColor() {
        if (!armorGlintPass) {
            GL11.glColor3f(1.0F, 1.0F, 1.0F);
            return;
        }

        ItemStack armorStack = getArmorStackForGlint();
        if (!EnchantHelper.hasCustomGlint(armorStack) || isNullGlint(armorStack)) {
            GL11.glColor3f(1.0F, 1.0F, 1.0F);
            return;
        }

        // Runs per armour model part during glint passes: scratch array, no per-call objects.
        EnchantHelper.fillGlintColor(armorStack.getTagCompound().getInteger(EnchantHelper.CUSTOM_GLINT_TAG), CHANNEL_SCRATCH);
        GL11.glColor3f(CHANNEL_SCRATCH[0], CHANNEL_SCRATCH[1], CHANNEL_SCRATCH[2]);
    }

}
