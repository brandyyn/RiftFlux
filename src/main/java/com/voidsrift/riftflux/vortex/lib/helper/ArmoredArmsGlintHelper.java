package com.voidsrift.riftflux.vortex.lib.helper;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;


public final class ArmoredArmsGlintHelper {
    private static boolean subtractiveBlend;
    private static boolean translucentItemPass;
    private static boolean armorGlintPass;
    private static ItemStack currentArmorStack;

    private ArmoredArmsGlintHelper() {}

    public static void applyHeldItemGlintArgs(Args args) {
        Minecraft mc = Minecraft.getMinecraft();
        ItemStack held = mc.thePlayer == null ? null : mc.thePlayer.getHeldItem();
        applyItemGlintArgs(held, args);
    }

    public static void applyItemGlintArgs(ItemStack itemStack, Args args) {
        if (com.voidsrift.riftflux.ModConfig.translucentItemRuneGlint
                && EnchantHelper.hasCustomGlint(itemStack) && !isNullGlint(itemStack)) {
            int rune = itemStack.getTagCompound().getInteger(EnchantHelper.CUSTOM_GLINT_TAG);
            if (!translucentItemPass) {
                GL11.glPushAttrib(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT
                        | GL11.GL_ENABLE_BIT | GL11.GL_DEPTH_BUFFER_BIT);
                translucentItemPass = true;
            }
            com.voidsrift.riftflux.vortex.client.TranslucentItemGlint.begin(rune);
            args.set(0, com.voidsrift.riftflux.vortex.client.TranslucentItemGlint.colorComponent(rune, 0));
            args.set(1, com.voidsrift.riftflux.vortex.client.TranslucentItemGlint.colorComponent(rune, 1));
            args.set(2, com.voidsrift.riftflux.vortex.client.TranslucentItemGlint.colorComponent(rune, 2));
            args.set(3, 1.0F);
            return;
        }
        applyGlintArgs(itemStack, args);
    }

    public static void applyChestArmorGlintArgs(Args args) {
        applyGlintArgs(getArmorStackForGlint(), args);
    }

    public static void applyArmorModelGlintArgs(Args args) {
        if (!armorGlintPass) {
            return;
        }
        applyGlint3fArgs(getArmorStackForGlint(), args);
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

    public static void resetBlendEquation() {
        if (translucentItemPass) {
            com.voidsrift.riftflux.vortex.client.TranslucentItemGlint.end();
            GL11.glPopAttrib();
            translucentItemPass = false;
        }
        if (subtractiveBlend) {
            GL14.glBlendEquation(GL14.GL_FUNC_ADD);
            subtractiveBlend = false;
        }
    }

    public static void beginArmorGlintPass() {
        armorGlintPass = true;
    }

    public static void endArmorGlintPass() {
        armorGlintPass = false;
        resetBlendEquation();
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

    private static void applyGlintArgs(ItemStack itemStack, Args args) {
        subtractiveBlend = false;
        if (!EnchantHelper.hasCustomGlint(itemStack) || isNullGlint(itemStack)) {
            return;
        }

        GlintColor color = resolveColor(itemStack.getTagCompound().getInteger(EnchantHelper.CUSTOM_GLINT_TAG));
        if (color.subtractive) {
            GL14.glBlendEquation(GL14.GL_FUNC_REVERSE_SUBTRACT);
            subtractiveBlend = true;
        }
        args.set(0, color.red);
        args.set(1, color.green);
        args.set(2, color.blue);
        args.set(3, 1.0F);
    }

    private static void applyGlint3fArgs(ItemStack itemStack, Args args) {
        subtractiveBlend = false;
        if (!EnchantHelper.hasCustomGlint(itemStack) || isNullGlint(itemStack)) {
            return;
        }

        GlintColor color = resolveColor(itemStack.getTagCompound().getInteger(EnchantHelper.CUSTOM_GLINT_TAG));
        if (color.subtractive) {
            GL14.glBlendEquation(GL14.GL_FUNC_REVERSE_SUBTRACT);
            subtractiveBlend = true;
        }
        args.set(0, color.red);
        args.set(1, color.green);
        args.set(2, color.blue);
    }

    public static void applyArmorModelGlintColor() {
        subtractiveBlend = false;
        if (!armorGlintPass) {
            GL11.glColor3f(1.0F, 1.0F, 1.0F);
            return;
        }

        ItemStack armorStack = getArmorStackForGlint();
        if (!EnchantHelper.hasCustomGlint(armorStack) || isNullGlint(armorStack)) {
            GL11.glColor3f(1.0F, 1.0F, 1.0F);
            return;
        }

        GlintColor color = resolveColor(armorStack.getTagCompound().getInteger(EnchantHelper.CUSTOM_GLINT_TAG));
        if (color.subtractive) {
            GL14.glBlendEquation(GL14.GL_FUNC_REVERSE_SUBTRACT);
            subtractiveBlend = true;
        }
        GL11.glColor3f(color.red, color.green, color.blue);
    }

    private static GlintColor resolveColor(int customGlint) {
        EnchantHelper.GlintColor resolved = EnchantHelper.resolveGlintColor(customGlint);
        return new GlintColor(resolved.red, resolved.green, resolved.blue, resolved.subtractive);
    }

    private static final class GlintColor {
        private final float red;
        private final float green;
        private final float blue;
        private final boolean subtractive;

        private GlintColor(float red, float green, float blue, boolean subtractive) {
            this.red = red;
            this.green = green;
            this.blue = blue;
            this.subtractive = subtractive;
        }
    }
}
