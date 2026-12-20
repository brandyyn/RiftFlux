package com.voidsrift.riftflux.mixin.late.statuseffecthud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Eliminates per-frame ScaledResolution allocation and redundant glColor4f calls in
 * StatusEffectHUD.onTickInGame when no potion effects are active, and caches ScaledResolution
 * across frames when effects are active.
 */
@Pseudo
@Mixin(targets = "bspkrs.statuseffecthud.StatusEffectHUD", remap = false)
public abstract class MixinStatusEffectHUD_FastIdle {

    @Shadow(remap = false)
    public static boolean enabled;

    @Shadow(remap = false)
    public static boolean showInChat;

    @Shadow(remap = false)
    private static ScaledResolution scaledResolution;

    @Shadow(remap = false)
    private static void displayStatusEffects(Minecraft mc) {
        throw new AssertionError();
    }

    @Unique
    private static ScaledResolution riftflux$cachedResolution;
    @Unique
    private static int riftflux$cachedWidth = -1;
    @Unique
    private static int riftflux$cachedHeight = -1;
    @Unique
    private static int riftflux$cachedGuiScale = -1;
    @Unique
    private static boolean riftflux$cachedUnicode;

    @Inject(
            method = "onTickInGame(Lnet/minecraft/client/Minecraft;)Z",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void riftflux$fastOnTickInGame(Minecraft mc, CallbackInfoReturnable<Boolean> cir) {
        if (!enabled || mc == null || mc.gameSettings == null || mc.gameSettings.showDebugInfo) {
            cir.setReturnValue(Boolean.TRUE);
            return;
        }
        if (!mc.inGameHasFocus && mc.currentScreen != null
                && (!(mc.currentScreen instanceof GuiChat) || !showInChat)) {
            cir.setReturnValue(Boolean.TRUE);
            return;
        }
        if (mc.thePlayer == null || mc.thePlayer.getActivePotionEffects().isEmpty()) {
            cir.setReturnValue(Boolean.TRUE);
            return;
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        int w = mc.displayWidth;
        int h = mc.displayHeight;
        int guiScale = mc.gameSettings.guiScale;
        boolean unicode = mc.gameSettings.forceUnicodeFont
                || (mc.fontRenderer != null && mc.fontRenderer.getUnicodeFlag());
        ScaledResolution sr = riftflux$cachedResolution;
        if (sr == null || w != riftflux$cachedWidth || h != riftflux$cachedHeight
                || guiScale != riftflux$cachedGuiScale || unicode != riftflux$cachedUnicode) {
            sr = new ScaledResolution(mc, w, h);
            riftflux$cachedResolution = sr;
            riftflux$cachedWidth = w;
            riftflux$cachedHeight = h;
            riftflux$cachedGuiScale = guiScale;
            riftflux$cachedUnicode = unicode;
        }
        scaledResolution = sr;
        displayStatusEffects(mc);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        cir.setReturnValue(Boolean.TRUE);
    }
}
