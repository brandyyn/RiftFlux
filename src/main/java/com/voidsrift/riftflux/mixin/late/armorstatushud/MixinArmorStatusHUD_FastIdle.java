package com.voidsrift.riftflux.mixin.late.armorstatushud;

import com.voidsrift.riftflux.client.ScaledResolutionCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Eliminates ArmorStatusHUD.onTickInGame's per-frame ScaledResolution allocation and glColor4f
 * calls when the player has no armor or displayable held item, and reuses ScaledResolutionCache
 * across frames when armor or held items are shown.
 */
@Pseudo
@Mixin(targets = "bspkrs.armorstatushud.ArmorStatusHUD", remap = false)
public abstract class MixinArmorStatusHUD_FastIdle {

    @Shadow(remap = false)
    public static boolean enabled;

    @Shadow(remap = false)
    public static boolean showInChat;

    @Shadow(remap = false)
    public static boolean showEquippedItem;

    @Shadow(remap = false)
    private static ScaledResolution scaledResolution;

    @Shadow(remap = false)
    private static void displayArmorStatus(Minecraft mc) {
        throw new AssertionError();
    }

    @Inject(
            method = "onTickInGame(Lnet/minecraft/client/Minecraft;)Z",
            at = @At("HEAD"),
            cancellable = true,
            remap = false,
            require = 1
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
        EntityPlayer player = mc.thePlayer;
        if (player == null || player.inventory == null) {
            cir.setReturnValue(Boolean.TRUE);
            return;
        }
        boolean hasAny = showEquippedItem && player.getCurrentEquippedItem() != null;
        if (!hasAny) {
            ItemStack[] armor = player.inventory.armorInventory;
            if (armor != null) {
                for (int i = 0; i < armor.length; i++) {
                    if (armor[i] != null) {
                        hasAny = true;
                        break;
                    }
                }
            }
        }
        if (!hasAny) {
            cir.setReturnValue(Boolean.TRUE);
            return;
        }

        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        scaledResolution = ScaledResolutionCache.get(mc);
        displayArmorStatus(mc);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        cir.setReturnValue(Boolean.TRUE);
    }
}
